package com.example.appdemo;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CreateCategoryActivity extends AppCompatActivity {

    EditText edtName, edtBudget;

    RadioButton rdExpense, rdIncome;

    Button btnAdd;

    ImageView icon1, icon2, icon3, icon4;

    View color1, color2, color3, color4, color5;

    int selectedIcon = 0;

    int selectedColor = Color.GRAY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_category);

        edtName = findViewById(R.id.edtCategoryName);
        edtBudget = findViewById(R.id.edtBudget);

        rdExpense = findViewById(R.id.rdExpense);
        rdIncome = findViewById(R.id.rdIncome);

        btnAdd = findViewById(R.id.btnAddCategory);

        icon1 = findViewById(R.id.icon1);
        icon2 = findViewById(R.id.icon2);
        icon3 = findViewById(R.id.icon3);
        icon4 = findViewById(R.id.icon4);

        color1 = findViewById(R.id.color1);
        color2 = findViewById(R.id.color2);
        color3 = findViewById(R.id.color3);
        color4 = findViewById(R.id.color4);
        color5 = findViewById(R.id.color5);

        icon1.setOnClickListener(v -> selectIcon(1));
        icon2.setOnClickListener(v -> selectIcon(2));
        icon3.setOnClickListener(v -> selectIcon(3));
        icon4.setOnClickListener(v -> selectIcon(4));

        color1.setOnClickListener(v -> selectColor(Color.parseColor("#E91E63")));
        color2.setOnClickListener(v -> selectColor(Color.parseColor("#F44336")));
        color3.setOnClickListener(v -> selectColor(Color.parseColor("#4CAF50")));
        color4.setOnClickListener(v -> selectColor(Color.parseColor("#2196F3")));
        color5.setOnClickListener(v -> selectColor(Color.parseColor("#FFC107")));

        btnAdd.setOnClickListener(v -> saveCategory());
    }

    void selectIcon(int icon) {

        selectedIcon = icon;

        icon1.setAlpha(0.5f);
        icon2.setAlpha(0.5f);
        icon3.setAlpha(0.5f);
        icon4.setAlpha(0.5f);

        if(icon == 1) icon1.setAlpha(1f);
        if(icon == 2) icon2.setAlpha(1f);
        if(icon == 3) icon3.setAlpha(1f);
        if(icon == 4) icon4.setAlpha(1f);
    }

    void selectColor(int color) {

        selectedColor = color;

        icon1.setColorFilter(color);
        icon2.setColorFilter(color);
        icon3.setColorFilter(color);
        icon4.setColorFilter(color);
    }

    void saveCategory(){

        String name = edtName.getText().toString().trim();

        String budgetStr = edtBudget.getText().toString().trim();

        if(name.isEmpty()){
            Toast.makeText(this,"Nhập tên danh mục",Toast.LENGTH_SHORT).show();
            return;
        }

        if(budgetStr.isEmpty()){
            Toast.makeText(this,"Nhập số tiền",Toast.LENGTH_SHORT).show();
            return;
        }

        int money = Integer.parseInt(budgetStr);
        String type = rdExpense.isChecked() ? "expense" : "income";

        // Convert int color to hex string
        String hexColor = String.format("#%06X", (0xFFFFFF & selectedColor));
        
        // Convert selected icon index to string name (temporary mock mapping)
        String iconName = "ic_default_" + selectedIcon;

        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Lỗi session User", Toast.LENGTH_SHORT).show();
            return;
        }

        com.example.appdemo.database.DBHelper dbHelper = new com.example.appdemo.database.DBHelper(this);

        // ===== LƯU VÀO DB CATEGORIES =====
        dbHelper.addCategory(userId, name, type, iconName, hexColor);

        // ===== NẾU CÓ MONEY, LƯU VÀO DB TRANSACTIONS =====
        if (money > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String date = sdf.format(new Date());
            dbHelper.addTransaction(userId, name, money, date, type);
        }

        Toast.makeText(this,"Đã tạo danh mục & giao dịch",Toast.LENGTH_SHORT).show();
        finish();
    }
}