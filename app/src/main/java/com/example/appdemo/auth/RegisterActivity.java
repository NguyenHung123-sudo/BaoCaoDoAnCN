package com.example.appdemo.auth;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdemo.R;
import com.example.appdemo.database.DBHelper;

public class RegisterActivity extends AppCompatActivity {

    EditText etUser, etEmail, etPass;
    Button btnRegister;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUser = findViewById(R.id.etUser);
        etEmail = findViewById(R.id.etEmail);
        etPass = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        dbHelper = new DBHelper(this);

        btnRegister.setOnClickListener(v -> register());
    }

    void register(){

        String user = etUser.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if(user.isEmpty() || email.isEmpty() || pass.isEmpty()){
            Toast.makeText(this,"Nhập đầy đủ thông tin",Toast.LENGTH_SHORT).show();
            return;
        }

        if(!Validation.isValidEmail(email)){
            Toast.makeText(this,"Email không hợp lệ",Toast.LENGTH_SHORT).show();
            return;
        }

        if(!Validation.isStrongPassword(pass)){
            Toast.makeText(this,"Mật khẩu phải mạnh",Toast.LENGTH_SHORT).show();
            return;
        }

        long result = dbHelper.insertUser(user, email, pass);

        if(result == -1){
            Toast.makeText(this,"Username đã tồn tại",Toast.LENGTH_SHORT).show();
        }else{
            // TẠO DANH MỤC MẶC ĐỊNH CHO USER NÀY
            dbHelper.setupDefaultCategories(result);

            Toast.makeText(this,"Đăng ký thành công",Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}