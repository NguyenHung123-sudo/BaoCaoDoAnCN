package com.example.appdemo.currency;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdemo.MainActivity;
import com.example.appdemo.R;

public class BalanceActivity extends AppCompatActivity {

    EditText edtBalance;
    TextView txtCurrency;
    Button btnNext;

    String currencyCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_balance);

        edtBalance = findViewById(R.id.edtBalance);
        txtCurrency = findViewById(R.id.txtCurrency);
        btnNext = findViewById(R.id.btnNext);

        currencyCode = getIntent().getStringExtra("currency");

        if(currencyCode == null){
            currencyCode = "VND";
        }

        txtCurrency.setText(currencyCode);

        btnNext.setOnClickListener(v -> {

            String balance = edtBalance.getText().toString().trim();

            if(balance.isEmpty()){
                Toast.makeText(this,"Hãy nhập số dư",Toast.LENGTH_SHORT).show();
                return;
            }

            int money = Integer.parseInt(balance);

            SharedPreferences pref = getSharedPreferences("finance",MODE_PRIVATE);

            SharedPreferences.Editor editor = pref.edit();

            editor.putInt("total", money);

            // đánh dấu đã nhập số dư
            editor.putBoolean("has_balance", true);

            editor.apply();

            Intent intent = new Intent(BalanceActivity.this, MainActivity.class);
            startActivity(intent);

            finish();
        });
    }
}