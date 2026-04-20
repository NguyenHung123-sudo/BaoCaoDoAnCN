package com.example.appdemo;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.adapter.RecurringAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.RecurringTransaction;
import com.example.appdemo.utils.FormatUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecurringActivity extends AppCompatActivity {

    ImageView btnBack;
    TextView btnAddRecurring;
    TextView txtTotalMonthly;
    TextView txtRecurringCount;
    RecyclerView rcvRecurring;

    DBHelper dbHelper;
    List<RecurringTransaction> list = new ArrayList<>();
    RecurringAdapter adapter;
    long userId;

    String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring);

        btnBack          = findViewById(R.id.btnBackRecurring);
        btnAddRecurring  = findViewById(R.id.btnAddRecurring);
        txtTotalMonthly  = findViewById(R.id.txtRecurringTotalMonthly);
        txtRecurringCount= findViewById(R.id.txtRecurringCount);
        rcvRecurring     = findViewById(R.id.rcvRecurring);

        dbHelper = new DBHelper(this);
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);

        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        rcvRecurring.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecurringAdapter(this, list, todayDate,
                recurring -> {
                    // Xóa
                    new AlertDialog.Builder(this)
                            .setTitle("Xóa giao dịch định kỳ")
                            .setMessage("Xóa \"" + recurring.categoryName + "\" khỏi định kỳ?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                dbHelper.deleteRecurring(recurring.id);
                                loadList();
                                Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Hủy", null).show();
                },
                (recurring, isActive) -> {
                    // Toggle active
                    dbHelper.toggleRecurringActive(recurring.id, isActive);
                    loadList();
                    Toast.makeText(this,
                            isActive ? "✅ Đã kích hoạt" : "⏸ Đã tạm dừng",
                            Toast.LENGTH_SHORT).show();
                }
        );
        rcvRecurring.setAdapter(adapter);
        loadList();

        btnBack.setOnClickListener(v -> finish());
        btnAddRecurring.setOnClickListener(v -> showAddDialog());
    }

    private void loadList() {
        list.clear();
        if (userId == -1) return;

        Cursor cursor = dbHelper.getRecurringList(userId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id         = cursor.getInt(0);
                String cat     = cursor.getString(2);
                long amount    = cursor.getLong(3);
                String type    = cursor.getString(4);
                String note    = cursor.isNull(5) ? "" : cursor.getString(5);
                int day        = cursor.getInt(6);
                String next    = cursor.getString(7);
                boolean active = cursor.getInt(8) == 1;
                String freq    = cursor.getString(9);
                list.add(new RecurringTransaction(id, userId, cat, amount, type, note, day, next, active, freq));
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();

        // Cập nhật summary header
        long totalMonthly = dbHelper.getRecurringMonthlyTotal(userId);
        int activeCount = (int) list.stream().filter(r -> r.isActive).count();
        int totalCount = list.size();

        if (txtTotalMonthly != null) {
            txtTotalMonthly.setText("💸 Chi cố định/tháng: " + FormatUtils.formatMoney(totalMonthly));
        }
        if (txtRecurringCount != null) {
            txtRecurringCount.setText(activeCount + "/" + totalCount + " đang hoạt động");
        }
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_recurring, null);
        Spinner spinnerCat    = v.findViewById(R.id.spinnerRecurringCategory);
        Spinner spinnerType   = v.findViewById(R.id.spinnerRecurringType);
        Spinner spinnerFreq   = v.findViewById(R.id.spinnerFrequency);
        android.widget.EditText edtAmount = v.findViewById(R.id.edtRecurringAmount);
        android.widget.EditText edtDay    = v.findViewById(R.id.edtRecurringDay);
        android.widget.EditText edtNote   = v.findViewById(R.id.edtRecurringNote);

        // Type dropdown
        String[] types = {"Chi tiêu", "Thu nhập"};
        spinnerType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        // Frequency dropdown
        String[] freqs = {"Hàng tháng", "Hàng tuần", "Hàng năm"};
        spinnerFreq.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, freqs));

        // Category dropdown
        ArrayList<String> expCats = dbHelper.getCategoryNames(userId, "expense");
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, expCats);
        spinnerCat.setAdapter(catAdapter);

        spinnerType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedType = position == 0 ? "expense" : "income";
                ArrayList<String> cats = dbHelper.getCategoryNames(userId, selectedType);
                spinnerCat.setAdapter(new ArrayAdapter<>(RecurringActivity.this, android.R.layout.simple_spinner_dropdown_item, cats));
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("➕ Thêm Giao Dịch Định Kỳ")
                .setView(v)
                .setPositiveButton("Lưu", (d, w) -> {
                    String cat    = spinnerCat.getSelectedItem() != null ? spinnerCat.getSelectedItem().toString() : "";
                    String typeStr = spinnerType.getSelectedItem() != null ? spinnerType.getSelectedItem().toString() : "Chi tiêu";
                    String amtStr = edtAmount.getText() != null ? edtAmount.getText().toString().trim() : "";
                    String dayStr = edtDay.getText() != null ? edtDay.getText().toString().trim() : "";
                    String note   = edtNote.getText() != null ? edtNote.getText().toString().trim() : "";
                    String freqStr = spinnerFreq.getSelectedItem() != null ? spinnerFreq.getSelectedItem().toString() : "Hàng tháng";

                    if (cat.isEmpty() || amtStr.isEmpty() || dayStr.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int dayVal;
                    long amountVal;
                    try {
                        dayVal = Integer.parseInt(dayStr);
                        amountVal = Long.parseLong(amtStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số tiền hoặc ngày không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Xác định frequency
                    String frequency;
                    if ("Hàng tuần".equals(freqStr)) frequency = "weekly";
                    else if ("Hàng năm".equals(freqStr)) frequency = "yearly";
                    else frequency = "monthly";

                    // Kiểm tra ngày hợp lệ (chỉ áp dụng cho monthly/yearly)
                    if (!"weekly".equals(frequency) && (dayVal < 1 || dayVal > 28)) {
                        Toast.makeText(this, "Ngày phải từ 1-28", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String type = "Thu nhập".equals(typeStr) ? "income" : "expense";

                    // Tính next date
                    Calendar cal = Calendar.getInstance();
                    if ("weekly".equals(frequency)) {
                        // Tuần tới cùng thứ
                        cal.add(Calendar.WEEK_OF_YEAR, 1);
                    } else if ("yearly".equals(frequency)) {
                        cal.set(Calendar.DAY_OF_MONTH, dayVal);
                        if (cal.getTime().before(new Date())) {
                            cal.add(Calendar.YEAR, 1);
                        }
                    } else {
                        // monthly
                        cal.set(Calendar.DAY_OF_MONTH, dayVal);
                        if (cal.getTime().before(new Date())) {
                            cal.add(Calendar.MONTH, 1);
                        }
                    }
                    String nextDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

                    dbHelper.addRecurring(userId, cat, amountVal, type, note, dayVal, nextDate, frequency);
                    loadList();
                    Toast.makeText(this, "✅ Đã thêm giao dịch định kỳ!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
