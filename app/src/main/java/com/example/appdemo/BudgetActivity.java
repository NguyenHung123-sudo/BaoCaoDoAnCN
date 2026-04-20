package com.example.appdemo;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.adapter.BudgetAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.Budget;
import com.example.appdemo.utils.FormatUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class BudgetActivity extends AppCompatActivity {

    ImageView btnBackBudget;
    TextView txtBudgetMonth, btnPrevMonth, btnNextMonth, btnAddBudget;
    RecyclerView rcvBudgets;

    DBHelper dbHelper;
    List<Budget> budgetList = new ArrayList<>();
    BudgetAdapter budgetAdapter;

    Calendar calendar;
    long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        btnBackBudget  = findViewById(R.id.btnBackBudget);
        txtBudgetMonth = findViewById(R.id.txtBudgetMonth);
        btnPrevMonth   = findViewById(R.id.btnPrevMonth);
        btnNextMonth   = findViewById(R.id.btnNextMonth);
        btnAddBudget   = findViewById(R.id.btnAddBudget);
        rcvBudgets     = findViewById(R.id.rcvBudgets);

        dbHelper = new DBHelper(this);
        calendar = Calendar.getInstance();

        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);

        rcvBudgets.setLayoutManager(new LinearLayoutManager(this));
        budgetAdapter = new BudgetAdapter(this, budgetList, budget -> {
            // Xóa budget
            new AlertDialog.Builder(this)
                    .setTitle("Xóa ngân sách")
                    .setMessage("Xóa ngân sách cho \"" + budget.categoryName + "\"?")
                    .setPositiveButton("Xóa", (d, w) -> {
                        dbHelper.deleteBudget(budget.id);
                        loadBudgets();
                        Toast.makeText(this, "Đã xóa ngân sách", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
        rcvBudgets.setAdapter(budgetAdapter);

        updateMonthLabel();
        loadBudgets();

        btnBackBudget.setOnClickListener(v -> finish());

        btnPrevMonth.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1);
            updateMonthLabel();
            loadBudgets();
        });

        btnNextMonth.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1);
            updateMonthLabel();
            loadBudgets();
        });

        btnAddBudget.setOnClickListener(v -> showAddBudgetDialog());
    }

    private void updateMonthLabel() {
        int m = calendar.get(Calendar.MONTH) + 1;
        int y = calendar.get(Calendar.YEAR);
        txtBudgetMonth.setText("Tháng " + m + " - " + y);
    }

    private void loadBudgets() {
        if (userId == -1) return;
        int month = calendar.get(Calendar.MONTH) + 1;
        int year  = calendar.get(Calendar.YEAR);

        budgetList.clear();
        Cursor cursor = dbHelper.getBudgets(userId, month, year);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String catName = cursor.getString(1);
                long budgetAmt = cursor.getLong(2);
                long spent     = cursor.getLong(3);

                Budget b = new Budget(id, userId, catName, budgetAmt, month, year);
                b.spentAmount = spent;
                budgetList.add(b);
            }
            cursor.close();
        }
        budgetAdapter.notifyDataSetChanged();
    }

    private void showAddBudgetDialog() {
        if (userId == -1) return;

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_budget, null);
        AutoCompleteTextView spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        TextInputEditText edtBudgetAmount = dialogView.findViewById(R.id.edtBudgetAmount);

        // Load danh sách expense categories
        ArrayList<String> categories = dbHelper.getCategoryNames(userId, "expense");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(adapter);
        spinnerCategory.setThreshold(0);

        new AlertDialog.Builder(this)
                .setTitle("➕ Thêm Ngân Sách")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String catName = spinnerCategory.getText().toString().trim();
                    String amtStr = edtBudgetAmount.getText().toString().trim();

                    if (catName.isEmpty() || amtStr.isEmpty()) {
                        Toast.makeText(this, "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long budgetAmount = Long.parseLong(amtStr);
                    int month = calendar.get(Calendar.MONTH) + 1;
                    int year  = calendar.get(Calendar.YEAR);

                    dbHelper.setBudget(userId, catName, budgetAmount, month, year);
                    loadBudgets();
                    Toast.makeText(this, "✅ Đã lưu ngân sách!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
