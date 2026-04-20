package com.example.appdemo;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.adapter.SavingsGoalAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.SavingsGoal;
import com.example.appdemo.utils.FormatUtils;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SavingsGoalActivity extends AppCompatActivity {

    ImageView btnBack;
    TextView btnAddGoal;
    RecyclerView rcvGoals;
    TextView txtSavingsSummary;

    DBHelper dbHelper;
    List<SavingsGoal> list = new ArrayList<>();
    SavingsGoalAdapter adapter;
    long userId;
    String todayDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savings);

        btnBack      = findViewById(R.id.btnBackSavings);
        btnAddGoal   = findViewById(R.id.btnAddGoal);
        rcvGoals     = findViewById(R.id.rcvGoals);
        txtSavingsSummary = findViewById(R.id.txtSavingsSummary);

        dbHelper = new DBHelper(this);
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        rcvGoals.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SavingsGoalAdapter(this, list, todayDate,
                goal -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Xóa mục tiêu")
                            .setMessage("Xóa mục tiêu \"" + goal.name + "\"?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                dbHelper.deleteSavingsGoal(goal.id);
                                loadGoals();
                                Toast.makeText(this, "Đã xóa mục tiêu", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Hủy", null).show();
                }
        );
        rcvGoals.setAdapter(adapter);
        loadGoals();

        btnBack.setOnClickListener(v -> finish());
        btnAddGoal.setOnClickListener(v -> showAddDialog());
    }

    private void loadGoals() {
        list.clear();
        if (userId == -1) return;

        Cursor cursor = dbHelper.getSavingsGoals(userId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id             = cursor.getInt(0);
                String name        = cursor.getString(1);
                long target        = cursor.getLong(2);
                String created     = cursor.getString(3);
                String deadline    = cursor.getString(4);
                long monthlyReq    = cursor.getLong(5);

                SavingsGoal g = new SavingsGoal(id, userId, name, target, created, deadline, monthlyReq);
                g.currentAmount = dbHelper.getSavingsAmount(userId, created);

                // Tính lại monthly required nếu có deadline
                if (g.hasDeadline() && g.monthlyRequired == 0) {
                    g.monthlyRequired = g.calcMonthlyRequired(todayDate);
                }
                list.add(g);
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();

        // Cập nhật summary
        if (txtSavingsSummary != null) {
            long totalTarget = list.stream().mapToLong(g -> g.targetAmount).sum();
            long totalCurrent = list.stream().mapToLong(g -> g.currentAmount).sum();
            txtSavingsSummary.setText("🎯 " + list.size() + " mục tiêu • Đang có: "
                    + FormatUtils.formatMoney(totalCurrent) + " / " + FormatUtils.formatMoney(totalTarget));
        }
    }

    private void showAddDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_savings, null);
        android.widget.EditText edtName     = v.findViewById(R.id.edtGoalName);
        android.widget.EditText edtTarget   = v.findViewById(R.id.edtGoalTarget);
        android.widget.EditText edtCurrent  = v.findViewById(R.id.edtGoalCurrent);
        TextView txtDeadlineValue     = v.findViewById(R.id.txtDeadlineDate);
        View btnPickDeadline          = v.findViewById(R.id.btnPickDeadline);
        TextView txtMonthlyCalc       = v.findViewById(R.id.txtMonthlyPreview);

        final String[] selectedDeadline = {""};

        if (btnPickDeadline != null) {
            btnPickDeadline.setOnClickListener(vv -> {
                Calendar cal = Calendar.getInstance();
                // Mặc định là 6 tháng sau
                cal.add(Calendar.MONTH, 6);
                new DatePickerDialog(this, (dp, year, month, day) -> {
                    selectedDeadline[0] = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
                    if (txtDeadlineValue != null) {
                        txtDeadlineValue.setText(selectedDeadline[0]);
                    }
                    // Tính monthly required
                    updateMonthlyCalc(edtTarget, selectedDeadline[0], txtMonthlyCalc);
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                        .show();
            });
        }

        if (edtTarget != null) {
            edtTarget.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(android.text.Editable s) {
                    updateMonthlyCalc(edtTarget, selectedDeadline[0], txtMonthlyCalc);
                }
            });
        }

        new AlertDialog.Builder(this)
                .setTitle("🎯 Thêm Mục Tiêu Tiết Kiệm")
                .setView(v)
                .setPositiveButton("Lưu", (d, w) -> {
                    String name   = edtName.getText() != null ? edtName.getText().toString().trim() : "";
                    String target = edtTarget.getText() != null ? edtTarget.getText().toString().trim() : "";
                    String current = (edtCurrent != null && edtCurrent.getText() != null) ? edtCurrent.getText().toString().trim() : "0";
                    if (name.isEmpty() || target.isEmpty()) {
                        Toast.makeText(this, "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    long targetVal;
                    long currentVal;
                    try {
                        targetVal = Long.parseLong(target);
                        currentVal = current.isEmpty() ? 0 : Long.parseLong(current);
                        if (targetVal <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    String deadline = selectedDeadline[0];

                    // Tính monthly required
                    long monthlyReq = 0;
                    if (!deadline.isEmpty()) {
                        SavingsGoal tmp = new SavingsGoal(0, userId, name, targetVal, today, deadline, 0);
                        monthlyReq = tmp.calcMonthlyRequired(today);
                    }

                    dbHelper.addSavingsGoal(userId, name, targetVal, today, deadline, monthlyReq);
                    loadGoals();
                    Toast.makeText(this, "✅ Đã thêm mục tiêu!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateMonthlyCalc(android.widget.EditText edtTarget, String deadline, TextView txtMonthlyCalc) {
        if (txtMonthlyCalc == null || deadline == null || deadline.isEmpty()) return;
        try {
            String targetStr = edtTarget.getText() != null ? edtTarget.getText().toString().trim() : "";
            if (targetStr.isEmpty()) return;
            long targetAmount = Long.parseLong(targetStr);
            SavingsGoal tmp = new SavingsGoal(0, userId, "", targetAmount, todayDate, deadline, 0);
            long needed = tmp.calcMonthlyRequired(todayDate);
            int months = tmp.getMonthsRemaining(todayDate);
            if (needed > 0) {
                txtMonthlyCalc.setVisibility(View.VISIBLE);
                txtMonthlyCalc.setText("💡 Cần tiết kiệm " + FormatUtils.formatMoney(needed) + "/tháng"
                        + " (còn " + months + " tháng)");
            }
        } catch (Exception ignored) {}
    }
}
