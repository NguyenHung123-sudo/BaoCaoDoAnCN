package com.example.appdemo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.appdemo.database.DBHelper;
import com.example.appdemo.fragment.ChartsContainerFragment;
import com.example.appdemo.fragment.HomeFragment;
import com.example.appdemo.fragment.ProfileFragment;
import com.example.appdemo.model.BillReminder;
import com.example.appdemo.utils.FormatUtils;
import com.example.appdemo.utils.NotificationHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    Button btnAdd;
    BottomNavigationView bottomNav;
    TextView txtTotal, txtPrivacyToggle;

    boolean isBalanceHidden = false;
    long cachedBalance = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo notification channels
        NotificationHelper.createChannels(this);

        // Lên lịch thông báo thông minh
        NotificationHelper.scheduleDailySummary(this);
        NotificationHelper.scheduleWeeklyDigest(this);

        btnAdd          = findViewById(R.id.btnAdd);
        bottomNav       = findViewById(R.id.bottomNav);
        txtTotal        = findViewById(R.id.txtTotal);
        txtPrivacyToggle= findViewById(R.id.txtPrivacyToggle);

        // Ẩn/hiện số dư bằng một chạm
        txtTotal.setOnClickListener(v -> toggleBalanceVisibility());
        if (txtPrivacyToggle != null) {
            txtPrivacyToggle.setOnClickListener(v -> toggleBalanceVisibility());
        }

        // Mặc định hiện HomeFragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // Tự động xử lý giao dịch định kỳ
        processRecurringIfNeeded();

        // Kiểm tra hóa đơn sắp đến hạn
        checkUpcomingBills();

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_charts) {
                fragment = new ChartsContainerFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                fragment = new HomeFragment();
            }
            loadFragment(fragment);
            return true;
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeaderBalance();
    }

    /** Chuyển đổi chế độ ẩn số dư (privacy mode) */
    private void toggleBalanceVisibility() {
        isBalanceHidden = !isBalanceHidden;
        if (isBalanceHidden) {
            txtTotal.setText("••••••");
            if (txtPrivacyToggle != null) txtPrivacyToggle.setText("👁");
        } else {
            txtTotal.setText(FormatUtils.formatMoney(cachedBalance));
            if (txtPrivacyToggle != null) txtPrivacyToggle.setText("🔒");
        }
    }

    /** Cập nhật số dư tổng ở header */
    public void updateHeaderBalance() {
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        DBHelper db = new DBHelper(this);
        cachedBalance = db.getTotalWalletBalance(userId);
        db.close();

        if (txtTotal == null) txtTotal = findViewById(R.id.txtTotal);
        if (txtTotal != null && !isBalanceHidden) {
            txtTotal.setText(FormatUtils.formatMoney(cachedBalance));
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.mainContainer, fragment)
                .commit();
    }

    public void switchToChartsTab() {
        bottomNav.setSelectedItemId(R.id.nav_charts);
    }

    /** Tự động insert giao dịch định kỳ đã đến ngày */
    private void processRecurringIfNeeded() {
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());

        DBHelper db = new DBHelper(this);
        int count = db.processRecurring(userId, today);
        if (count > 0) {
            long total = db.getRecurringMonthlyTotal(userId);
            NotificationHelper.sendRecurringProcessed(this, count, total);
            android.widget.Toast.makeText(this,
                    "✅ Đã tự động thêm " + count + " giao dịch định kỳ",
                    android.widget.Toast.LENGTH_SHORT).show();
            updateHeaderBalance();
        }
        db.close();
    }

    /** Kiểm tra hóa đơn sắp đến hạn và gửi notification */
    private void checkUpcomingBills() {
        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());

        // Chỉ check 1 lần/ngày
        String lastCheck = pref.getString("last_bill_check", "");
        if (today.equals(lastCheck)) return;
        pref.edit().putString("last_bill_check", today).apply();

        DBHelper db = new DBHelper(this);
        Cursor cursor = db.getUpcomingBills(userId, today);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String title   = cursor.getString(1);
                long amount    = cursor.getLong(2);
                int dueDay     = cursor.getInt(3);
                int remindDays = cursor.getInt(4);
                String nextDue = cursor.getString(5);

                BillReminder tmp = new BillReminder(0, userId, title, amount, dueDay, "", "",
                        false, "", remindDays, nextDue, true);
                int daysLeft = tmp.getDaysUntilDue(today);

                if (daysLeft >= 0 && daysLeft <= remindDays) {
                    NotificationHelper.sendBillReminder(this, title, amount, daysLeft);
                }
            }
            cursor.close();
        }
        db.close();
    }
}