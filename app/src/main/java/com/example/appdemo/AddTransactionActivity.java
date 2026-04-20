package com.example.appdemo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.database.Cursor;

import com.example.appdemo.adapter.CategoryAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.Category;
import com.google.android.material.datepicker.MaterialDatePicker;

public class AddTransactionActivity extends AppCompatActivity {

    ImageView btnBack;
    EditText edtMoney, edtNote;
    Button btnAddTransaction;
    LinearLayout btnPickDate;
    android.widget.Switch switchRecurring;
    android.view.View rowRecurring;
    TextView txtSelectedDate, txtExpenseTab, txtIncomeTab, txtAddTitle;
    RecyclerView rcvCategories;
    TextView btnCreateCategory;
    Spinner spinnerWallet;

    CategoryAdapter categoryAdapter;
    List<Category> categoryList;
    List<Integer> walletIds;
    List<String> walletNames;
    DBHelper dbHelper;

    boolean isExpense = true;
    String selectedCategory = "";
    String selectedDate = "";

    // Edit mode
    boolean editMode = false;
    int editTransactionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        btnBack          = findViewById(R.id.btnBack);
        edtMoney         = findViewById(R.id.edtMoney);
        edtNote          = findViewById(R.id.edtNote);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);
        btnPickDate      = findViewById(R.id.btnPickDate);
        txtSelectedDate  = findViewById(R.id.txtSelectedDate);
        txtExpenseTab    = findViewById(R.id.txtExpenseTab);
        txtIncomeTab     = findViewById(R.id.txtIncomeTab);
        txtAddTitle      = findViewById(R.id.txtAddTitle);
        rcvCategories    = findViewById(R.id.rcvCategories);
        btnCreateCategory = findViewById(R.id.btnCreateCategory);
        switchRecurring  = findViewById(R.id.switchRecurring);
        rowRecurring     = findViewById(R.id.rowRecurring);
        spinnerWallet    = findViewById(R.id.spinnerWallet);

        dbHelper = new DBHelper(this);
        categoryList = new ArrayList<>();
        walletIds = new ArrayList<>();
        walletNames = new ArrayList<>();

        // Set ngày mặc định = hôm nay
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        txtSelectedDate.setText(selectedDate);

        // Check edit mode
        Intent intent = getIntent();
        editMode = intent.getBooleanExtra("edit_mode", false);
        if (editMode) {
            editTransactionId = intent.getIntExtra("transaction_id", -1);
            txtAddTitle.setText("Sửa giao dịch");
            btnAddTransaction.setText("CẬP NHẬT");
            // Ẩn recurring switch khi sửa
            if (rowRecurring != null) rowRecurring.setVisibility(android.view.View.GONE);

            String type = intent.getStringExtra("type");
            isExpense = !"income".equals(type);
            edtMoney.setText(String.valueOf(intent.getLongExtra("amount", 0)));
            edtNote.setText(intent.getStringExtra("note"));
            selectedDate = intent.getStringExtra("date");
            txtSelectedDate.setText(selectedDate);
            selectedCategory = intent.getStringExtra("category_name");
        }

        // Grid adapter
        rcvCategories.setLayoutManager(new GridLayoutManager(this, 3));
        categoryAdapter = new CategoryAdapter(this, categoryList, category -> {
            selectedCategory = category.name;
        });
        rcvCategories.setAdapter(categoryAdapter);

        btnBack.setOnClickListener(v -> finish());

        btnCreateCategory.setOnClickListener(v -> {
            startActivity(new Intent(AddTransactionActivity.this, CreateCategoryActivity.class));
        });

        btnPickDate.setOnClickListener(v -> openDatePicker());

        txtExpenseTab.setOnClickListener(v -> setExpenseMode(true));
        txtIncomeTab.setOnClickListener(v -> setExpenseMode(false));

        setExpenseMode(isExpense);

        loadWallets();

        btnAddTransaction.setOnClickListener(v -> saveTransaction());
    }

    private void loadWallets() {
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        walletIds.clear();
        walletNames.clear();

        Cursor c = dbHelper.getWallets(userId);
        int defaultPos = 0;
        int index = 0;
        if (c != null) {
            while (c.moveToNext()) {
                int wId = c.getInt(0);
                String name = c.getString(2);
                String icon = c.getString(5);
                int isDefault = c.getInt(7);
                
                walletIds.add(wId);
                walletNames.add(icon + " " + name);
                if (isDefault == 1) defaultPos = index;
                index++;
            }
            c.close();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, walletNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerWallet != null) {
            spinnerWallet.setAdapter(adapter);
            if (!walletNames.isEmpty()) {
                spinnerWallet.setSelection(defaultPos);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories(isExpense);
    }

    private void openDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày giao dịch")
                .build();
        picker.show(getSupportFragmentManager(), "datePicker");
        picker.addOnPositiveButtonClickListener(selection -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selection);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.getTime());
            txtSelectedDate.setText(selectedDate);
        });
    }

    private void setExpenseMode(boolean expense) {
        isExpense = expense;
        if (!editMode) selectedCategory = "";

        if (expense) {
            txtExpenseTab.setTextColor(Color.parseColor("#FF6B6B"));
            txtExpenseTab.setAlpha(1f);
            txtIncomeTab.setTextColor(Color.parseColor("#AAAAAA"));
            txtIncomeTab.setAlpha(0.6f);
        } else {
            txtIncomeTab.setTextColor(Color.parseColor("#00FFC6"));
            txtIncomeTab.setAlpha(1f);
            txtExpenseTab.setTextColor(Color.parseColor("#AAAAAA"));
            txtExpenseTab.setAlpha(0.6f);
        }
        loadCategories(expense);
    }

    private void loadCategories(boolean isExpenseObj) {
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        categoryList.clear();
        String typeStr = isExpenseObj ? "expense" : "income";
        Cursor cursor = dbHelper.getCategories(userId, typeStr);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name  = cursor.getString(2);
                String type  = cursor.getString(3);
                String icon  = cursor.getString(4);
                String color = cursor.getString(5);
                categoryList.add(new Category(id, userId, name, type, icon, color));
            }
            cursor.close();
        }

        final String preSelectCat = selectedCategory;
        rcvCategories.setAdapter(new CategoryAdapter(this, categoryList, cat -> {
            selectedCategory = cat.name;
        }));
    }

    private void saveTransaction() {
        String moneyStr = edtMoney.getText().toString().trim();
        String note     = edtNote.getText().toString().trim();

        int selectedWalletId = 0;
        if (spinnerWallet != null && spinnerWallet.getSelectedItemPosition() >= 0
                && spinnerWallet.getSelectedItemPosition() < walletIds.size()) {
            selectedWalletId = walletIds.get(spinnerWallet.getSelectedItemPosition());
        }

        if (moneyStr.isEmpty()) {
            Toast.makeText(this, "Nhập số tiền", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Chọn danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        long money = Long.parseLong(moneyStr);
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Lỗi session User", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = isExpense ? "expense" : "income";

        if (editMode && editTransactionId != -1) {
            dbHelper.updateTransaction(editTransactionId, selectedCategory, money, selectedDate, type, note, selectedWalletId);
            Toast.makeText(this, "✅ Đã cập nhật giao dịch", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.addTransaction(userId, selectedCategory, money, selectedDate, type, note, selectedWalletId);

            // Nếu bật lặp lại hàng tháng → thêm vào recurring
            if (switchRecurring != null && switchRecurring.isChecked()) {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                int dayOfMonth = cal.get(java.util.Calendar.DAY_OF_MONTH);
                // next_date = tháng sau cùng ngày
                cal.add(java.util.Calendar.MONTH, 1);
                int maxDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                cal.set(java.util.Calendar.DAY_OF_MONTH, Math.min(dayOfMonth, maxDay));
                String nextDate = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.getTime());
                dbHelper.addRecurring(userId, selectedCategory, money, type, note, dayOfMonth, nextDate);
                Toast.makeText(this, "🔁 Đã đặt lặp lại hàng tháng!", Toast.LENGTH_SHORT).show();
            }

            String msg = isExpense ? "Đã thêm chi tiêu 💸" : "Đã thêm thu nhập 💰";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}