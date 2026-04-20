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

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etUser, etNewPass;
    Button btnReset;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState){

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot);

        etUser = findViewById(R.id.etUser);
        etNewPass = findViewById(R.id.etPassword);
        btnReset = findViewById(R.id.btnReset);

        dbHelper = new DBHelper(this);

        btnReset.setOnClickListener(v -> resetPassword());
    }

    void resetPassword(){

        String user = etUser.getText().toString().trim();
        String pass = etNewPass.getText().toString().trim();

        if(user.isEmpty() || pass.isEmpty()){
            Toast.makeText(this,"Nhập đầy đủ thông tin",Toast.LENGTH_SHORT).show();
            return;
        }

        if(!Validation.isStrongPassword(pass)){
            Toast.makeText(this,"Mật khẩu yếu",Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("password",pass);

        int result = db.update("users",cv,"username=?",new String[]{user});

        if(result > 0){
            Toast.makeText(this,"Đổi mật khẩu thành công",Toast.LENGTH_SHORT).show();
            finish();
        }else{
            Toast.makeText(this,"Không tìm thấy user",Toast.LENGTH_SHORT).show();
        }
    }
}