package com.example.appdemo.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;

import com.example.appdemo.database.DBHelper;
import com.example.appdemo.utils.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SmartNotificationReceiver extends BroadcastReceiver {

    public static final String ACTION_DAILY_SUMMARY  = "com.example.appdemo.DAILY_SUMMARY";
    public static final String ACTION_WEEKLY_DIGEST  = "com.example.appdemo.WEEKLY_DIGEST";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;

        SharedPreferences pref = context.getSharedPreferences("finance", Context.MODE_PRIVATE);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        DBHelper db = new DBHelper(context);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        switch (intent.getAction()) {
            case ACTION_DAILY_SUMMARY:
                handleDailySummary(context, db, userId, today);
                break;
            case ACTION_WEEKLY_DIGEST:
                handleWeeklyDigest(context, db, userId, today);
                break;
        }
    }

    private void handleDailySummary(Context context, DBHelper db, long userId, String today) {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year  = cal.get(Calendar.YEAR);

        // Lấy chi tiêu/thu nhập hôm nay
        long todayExpense = getTodayAmount(db, userId, "expense", today);
        long todayIncome  = getTodayAmount(db, userId, "income",  today);

        NotificationHelper.sendDailySummary(context, todayExpense, todayIncome);

        // Kiểm tra inactivity - nếu không ghi giao dịch 2+ ngày
        int daysSince = db.getDaysSinceLastTransaction(userId);
        if (daysSince >= 2) {
            NotificationHelper.sendInactivityReminder(context, daysSince);
        }
    }

    private void handleWeeklyDigest(Context context, DBHelper db, long userId, String today) {
        // Lấy 7 ngày qua
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        String endDate = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -7);
        String startDate = sdf.format(cal.getTime());

        long weekExpense = getRangeAmount(db, userId, "expense", startDate, endDate);
        long weekIncome  = getRangeAmount(db, userId, "income",  startDate, endDate);

        // Top category
        String topCat = ""; long topAmt = 0;
        Calendar now = Calendar.getInstance();
        Cursor catCursor = db.getTopExpenseCategories(userId,
                now.get(Calendar.MONTH) + 1, now.get(Calendar.YEAR), 1);
        if (catCursor != null && catCursor.moveToFirst()) {
            topCat = catCursor.getString(0);
            topAmt = catCursor.getLong(1);
            catCursor.close();
        }

        NotificationHelper.sendWeeklyDigest(context, weekExpense, weekIncome, topCat, topAmt);
    }

    private long getTodayAmount(DBHelper db, long userId, String type, String today) {
        android.database.Cursor c = db.getTransactionsByDateRange(userId, type, today, today);
        long total = 0;
        if (c != null) {
            while (c.moveToNext()) total += c.getLong(1);
            c.close();
        }
        return total;
    }

    private long getRangeAmount(DBHelper db, long userId, String type, String start, String end) {
        android.database.Cursor c = db.getTransactionsByDateRange(userId, type, start, end);
        long total = 0;
        if (c != null) {
            while (c.moveToNext()) total += c.getLong(1);
            c.close();
        }
        return total;
    }
}
