package com.example.appdemo;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.adapter.BillReminderAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.BillReminder;
import com.example.appdemo.utils.FormatUtils;
import com.example.appdemo.utils.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillReminderActivity extends AppCompatActivity {

    ImageView btnBack;
    TextView btnAddBill;
    RecyclerView rcvBills;
    TextView txtBillTotal, txtBillPaid, txtBillUnpaid;
    LinearLayout txtBillAlertBanner;

    DBHelper dbHelper;
    List<BillReminder> list = new ArrayList<>();
    BillReminderAdapter adapter;
    long userId;
    String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_reminder);

        btnBack          = findViewById(R.id.btnBackBill);
        btnAddBill       = findViewById(R.id.btnAddBill);
        rcvBills         = findViewById(R.id.rcvBills);
        txtBillTotal     = findViewById(R.id.txtBillTotal);
        txtBillPaid      = findViewById(R.id.txtBillPaid);
        txtBillUnpaid    = findViewById(R.id.txtBillUnpaid);
        txtBillAlertBanner = findViewById(R.id.bannerUrgentBills);

        dbHelper = new DBHelper(this);
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        rcvBills.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BillReminderAdapter(this, list, todayDate,
                bill -> handlePayToggle(bill),
                bill -> handleDelete(bill)
        );
        rcvBills.setAdapter(adapter);
        loadBills();

        btnBack.setOnClickListener(v -> finish());
        btnAddBill.setOnClickListener(v -> showAddDialog());
    }

    private void loadBills() {
        list.clear();
        if (userId == -1) return;

        Cursor cursor = dbHelper.getBillReminders(userId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id          = cursor.getInt(0);
                long uid        = cursor.getLong(1);
                String title    = cursor.getString(2);
                long amount     = cursor.getLong(3);
                int dueDay      = cursor.getInt(4);
                String category = cursor.getString(5);
                String note     = cursor.getString(6);
                boolean isPaid  = cursor.getInt(7) == 1;
                String paidDate = cursor.isNull(8) ? "" : cursor.getString(8);
                int remindDays  = cursor.getInt(9);
                String nextDue  = cursor.getString(10);
                boolean isActive= cursor.getInt(11) == 1;

                list.add(new BillReminder(id, uid, title, amount, dueDay, category, note,
                        isPaid, paidDate, remindDays, nextDue, isActive));
            }
            cursor.close();
        }

        // Sắp xếp: quá hạn/sắp đến trước, đã trả sau
        list.sort((a, b) -> {
            int ua = a.getUrgencyLevel(todayDate);
            int ub = b.getUrgencyLevel(todayDate);
            if (a.isPaid != b.isPaid) return a.isPaid ? 1 : -1;
            return Integer.compare(ub, ua);
        });

        adapter.notifyDataSetChanged();
        updateStats();
        updateAlertBanner();

        // Empty state is handled by RecyclerView displaying empty view inherently
        if (list.isEmpty()) {
            rcvBills.setVisibility(View.GONE);
        } else {
            rcvBills.setVisibility(View.VISIBLE);
        }
    }

    private void updateStats() {
        Calendar cal = Calendar.getInstance();
        long[] stats = dbHelper.getBillStatsByMonth(userId, cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR));
        if (txtBillTotal != null) txtBillTotal.setText(FormatUtils.formatMoney(stats[0]));
        if (txtBillPaid != null)  txtBillPaid.setText(FormatUtils.formatMoney(stats[1]));
        if (txtBillUnpaid != null) txtBillUnpaid.setText(FormatUtils.formatMoney(stats[2]));
    }

    private void updateAlertBanner() {
        if (txtBillAlertBanner == null) return;
        TextView txtMsg = txtBillAlertBanner.findViewById(R.id.txtUrgentBillsMessage);

        long urgentCount = list.stream()
                .filter(b -> !b.isPaid && b.getUrgencyLevel(todayDate) >= 1)
                .count();
        long overdueCount = list.stream()
                .filter(b -> !b.isPaid && b.getUrgencyLevel(todayDate) == 2)
                .count();

        if (overdueCount > 0) {
            txtBillAlertBanner.setVisibility(View.VISIBLE);
            if (txtMsg != null) txtMsg.setText("🚨 Có " + overdueCount + " hóa đơn QUÁ HẠN! Hãy thanh toán ngay.");
        } else if (urgentCount > 0) {
            txtBillAlertBanner.setVisibility(View.VISIBLE);
            if (txtMsg != null) txtMsg.setText("⚠️ Có " + urgentCount + " hóa đơn sắp đến hạn.");
        } else {
            txtBillAlertBanner.setVisibility(View.GONE);
        }
    }

    private void handlePayToggle(BillReminder bill) {
        if (bill.isPaid) {
            // Hủy đánh dấu đã trả
            new AlertDialog.Builder(this)
                    .setTitle("Hủy trạng thái đã trả?")
                    .setMessage("Đánh dấu lại \"" + bill.title + "\" là chưa trả tháng này?")
                    .setPositiveButton("Xác nhận", (d, w) -> {
                        dbHelper.markBillUnpaid(bill.id);
                        loadBills();
                        Toast.makeText(this, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null).show();
        } else {
            // Đánh dấu đã trả & Trừ tiền ví
            Cursor wc = dbHelper.getWallets(userId);
            List<Integer> walletsIds = new ArrayList<>();
            List<String> walletNames = new ArrayList<>();
            int defaultPos = 0;
            if (wc != null) {
                int pos = 0;
                while (wc.moveToNext()) {
                    int wId = wc.getInt(0);
                    String name = wc.getString(2);
                    String icon = wc.getString(5);
                    int isDef = wc.getInt(7);
                    walletsIds.add(wId);
                    walletNames.add(icon + " " + name);
                    if (isDef == 1) defaultPos = pos;
                    pos++;
                }
                wc.close();
            }
            String[] arrNames = walletNames.toArray(new String[0]);
            final int[] selectedWalletIndex = {defaultPos};

            new AlertDialog.Builder(this)
                    .setTitle("Chọn ví thanh toán: " + bill.title)
                    .setSingleChoiceItems(arrNames, defaultPos, (dialog, which) -> {
                        selectedWalletIndex[0] = which;
                    })
                    .setPositiveButton("Thanh toán & Trừ ví", (d, w) -> {
                        int wId = walletsIds.isEmpty() ? 0 : walletsIds.get(selectedWalletIndex[0]);
                        String paidDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                        dbHelper.markBillPaid(bill.id, bill.dueDay, paidDate);
                        
                        // Tự động tạo giao dịch chi phí trừ vào ví nguồn
                        String note = "Thanh toán hóa đơn: " + bill.title;
                        String cat = (bill.category != null && !bill.category.isEmpty()) ? bill.category : "Khác";
                        dbHelper.addTransaction(userId, cat, bill.amount, paidDate, "expense", note, wId);
                        
                        loadBills();
                        Toast.makeText(this, "✅ Đã thanh toán & trừ tiền ví!", Toast.LENGTH_SHORT).show();
                        NotificationHelper.sendBillPaidConfirmation(this, bill.title, bill.amount);
                    })
                    .setNegativeButton("Hủy", null).show();
        }
    }

    private void handleDelete(BillReminder bill) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa hóa đơn?")
                .setMessage("Xóa nhắc nhở \"" + bill.title + "\"?")
                .setPositiveButton("Xóa", (d, w) -> {
                    dbHelper.deleteBillReminder(bill.id);
                    loadBills();
                    Toast.makeText(this, "Đã xóa hóa đơn", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null).show();
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_bill, null);
        android.widget.EditText edtTitle      = v.findViewById(R.id.edtBillTitle);
        android.widget.Spinner spinnerCat  = v.findViewById(R.id.spinnerBillCategory);
        android.widget.EditText edtAmount     = v.findViewById(R.id.edtBillAmount);
        android.widget.EditText edtDueDay     = v.findViewById(R.id.edtBillDueDay);
        android.widget.EditText edtRemindDays = v.findViewById(R.id.edtBillRemindDays);
        android.widget.EditText edtNote       = v.findViewById(R.id.edtBillNote);

        // Category dropdown
        String[] categories = {"Tiền điện", "Tiền nước", "Internet", "Tiền nhà", "Điện thoại",
                "Bảo hiểm", "Học phí", "Gym", "Streaming", "Khác"};
        if (spinnerCat != null) {
            spinnerCat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        }

        new AlertDialog.Builder(this)
                .setTitle("🧾 Thêm Hóa Đơn Nhắc Nhở")
                .setView(v)
                .setPositiveButton("Lưu", (d, w) -> {
                    String title    = edtTitle.getText() != null ? edtTitle.getText().toString().trim() : "";
                    String cat      = (spinnerCat != null && spinnerCat.getSelectedItem() != null)
                            ? spinnerCat.getSelectedItem().toString().trim() : "";
                    String amtStr   = edtAmount.getText() != null ? edtAmount.getText().toString().trim() : "";
                    String dayStr   = edtDueDay.getText() != null ? edtDueDay.getText().toString().trim() : "";
                    String rdStr    = edtRemindDays.getText() != null ? edtRemindDays.getText().toString().trim() : "3";
                    String note     = edtNote.getText() != null ? edtNote.getText().toString().trim() : "";

                    if (title.isEmpty() || amtStr.isEmpty() || dayStr.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập tên, số tiền và ngày đến hạn", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int dueDay, remindDays;
                    long amount;
                    try {
                        dueDay = Integer.parseInt(dayStr);
                        amount = Long.parseLong(amtStr);
                        remindDays = rdStr.isEmpty() ? 3 : Integer.parseInt(rdStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Ngày hoặc số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (dueDay < 1 || dueDay > 28) {
                        Toast.makeText(this, "Ngày đến hạn phải từ 1-28", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Tính next_due_date
                    Calendar cal = Calendar.getInstance();
                    cal.set(Calendar.DAY_OF_MONTH, dueDay);
                    if (cal.getTime().before(new Date())) {
                        cal.add(Calendar.MONTH, 1);
                    }
                    String nextDue = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

                    dbHelper.addBillReminder(userId, title, amount, dueDay, cat, note, remindDays, nextDue);
                    loadBills();
                    Toast.makeText(this, "✅ Đã thêm hóa đơn nhắc nhở!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
