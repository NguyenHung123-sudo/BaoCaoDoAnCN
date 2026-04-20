package com.example.appdemo.auth;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdemo.MainActivity;
import com.example.appdemo.R;
import com.example.appdemo.currency.CurrencyActivity;
import com.example.appdemo.database.DBHelper;

// Google Sign In Imports
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

public class LoginActivity extends AppCompatActivity {

    EditText etUser, etPass;
    Button btnLogin;
    TextView txtRegister, txtForgot;
    LinearLayout headerSection, formCard;
    View btnGoogleLogin;
    android.widget.CheckBox cbRemember;

    DBHelper dbHelper;
    GoogleSignInClient mGoogleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                    handleSignInResult(task);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        txtForgot = findViewById(R.id.txtForgot);
        headerSection = findViewById(R.id.headerSection);
        formCard = findViewById(R.id.formCard);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        cbRemember = findViewById(R.id.cbRemember);

        dbHelper = new DBHelper(this);

        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        boolean isRemember = pref.getBoolean("remember", false);
        if (isRemember) {
            etUser.setText(pref.getString("saved_user", ""));
            etPass.setText(pref.getString("saved_pass", ""));
            cbRemember.setChecked(true);
        }

        // ===== GOOGLE SIGN IN CONFIG =====
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        btnGoogleLogin.setOnClickListener(v -> {
            btnGoogleLogin.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                btnGoogleLogin.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                googleSignInLauncher.launch(signInIntent);
            }).start();
        });

        // ===== ANIMATIONS =====
        playEntranceAnimation();

        // ===== BUTTON TOUCH EFFECT =====
        btnLogin.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(100).start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    break;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> login());

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        txtForgot.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void playEntranceAnimation() {

        // Header: slide down + fade in
        headerSection.setAlpha(0f);
        headerSection.setTranslationY(-60f);

        // Form card: slide up + fade in
        formCard.setAlpha(0f);
        formCard.setTranslationY(80f);

        ObjectAnimator headerAlpha = ObjectAnimator.ofFloat(headerSection, View.ALPHA, 0f, 1f);
        ObjectAnimator headerTransY = ObjectAnimator.ofFloat(headerSection, View.TRANSLATION_Y, -60f, 0f);

        ObjectAnimator cardAlpha = ObjectAnimator.ofFloat(formCard, View.ALPHA, 0f, 1f);
        ObjectAnimator cardTransY = ObjectAnimator.ofFloat(formCard, View.TRANSLATION_Y, 80f, 0f);

        AnimatorSet headerSet = new AnimatorSet();
        headerSet.playTogether(headerAlpha, headerTransY);
        headerSet.setDuration(600);
        headerSet.setInterpolator(new DecelerateInterpolator());
        headerSet.setStartDelay(100);

        AnimatorSet cardSet = new AnimatorSet();
        cardSet.playTogether(cardAlpha, cardTransY);
        cardSet.setDuration(600);
        cardSet.setInterpolator(new DecelerateInterpolator());
        cardSet.setStartDelay(300);

        headerSet.start();
        cardSet.start();
    }

    private void login() {

        String user = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            shakeView(formCard);
            Toast.makeText(this, "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = dbHelper.checkLoginAndGetId(user, pass);

        if (userId != -1) {

            Toast.makeText(this, "Đăng nhập thành công ✓", Toast.LENGTH_SHORT).show();

            SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
            
            // LƯU SESSION MỚI LÀ USER ID VÀ GHI NHỚ ĐĂNG NHẬP
            SharedPreferences.Editor editor = pref.edit();
            editor.putLong("user_id", userId);
            
            if (cbRemember.isChecked()) {
                editor.putBoolean("remember", true);
                editor.putString("saved_user", user);
                editor.putString("saved_pass", pass);
            } else {
                editor.putBoolean("remember", false);
                editor.remove("saved_user");
                editor.remove("saved_pass");
            }
            
            editor.apply();

            boolean hasBalance = pref.getBoolean("has_balance", false);

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();

        } else {

            shakeView(formCard);
            Toast.makeText(this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if (account != null) {
                String email = account.getEmail();
                String displayName = account.getDisplayName();
                
                if (email == null) email = account.getId() + "@google.com";
                if (displayName == null) displayName = "Người dùng Google";
                
                long userId = dbHelper.loginOrRegisterWithGoogle(email, displayName);
                
                if (userId != -1) {
                    Toast.makeText(this, "Đăng nhập Google thành công ✓", Toast.LENGTH_SHORT).show();
                    SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putLong("user_id", userId);
                    editor.apply();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                } else {
                    Toast.makeText(this, "Lỗi tạo tài khoản Google", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (ApiException e) {
            String errorMsg;
            if (e.getStatusCode() == 12500) {
                errorMsg = "Lỗi 12500: Chưa cấu hình SHA-1 trên Firebase.\n\n" +
                           "Để sử dụng được đăng nhập Google, bạn cần lên Firebase Console tạo Project và dán SHA-1 của máy tính này vào mục Android App.\n\n" +
                           "Mã SHA-1 của bạn là: 18:85:79:DF:3A:6B:55:E3:30:B9:D2:45:4F:C9:8C:B0:D1:F9:2E:AC";
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Bật đăng nhập Google")
                        .setMessage(errorMsg)
                        .setPositiveButton("Đã hiểu", null)
                        .show();
            } else if (e.getStatusCode() == 12501) {
                // Người dùng bấm Hủy (Cancel)
                Toast.makeText(this, "Bạn đã hủy đăng nhập Google", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Đăng nhập Google thất bại: Code " + e.getStatusCode(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void shakeView(View view) {
        ObjectAnimator shake = ObjectAnimator.ofFloat(
                view, View.TRANSLATION_X,
                0f, -16f, 16f, -12f, 12f, -6f, 6f, 0f
        );
        shake.setDuration(500);
        shake.start();
    }
}