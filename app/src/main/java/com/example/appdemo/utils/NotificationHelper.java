package com.example.appdemo.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.appdemo.R;
import com.example.appdemo.receiver.SmartNotificationReceiver;

public class NotificationHelper {

    public static final String CHANNEL_BUDGET     = "channel_budget";
    public static final String CHANNEL_BILL       = "channel_bill";
    public static final String CHANNEL_RECURRING  = "channel_recurring";
    public static final String CHANNEL_DAILY      = "channel_daily_summary";
    public static final String CHANNEL_WEEKLY     = "channel_weekly_digest";
    public static final String CHANNEL_INACTIVITY = "channel_inactivity";

    /** Tạo các notification channels. Gọi một lần trong MainActivity.onCreate(). */
    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_BUDGET,    "⚠️ Cảnh báo ngân sách",       NotificationManager.IMPORTANCE_HIGH));
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_BILL,      "🧾 Nhắc nhở hóa đơn",         NotificationManager.IMPORTANCE_HIGH));
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_RECURRING, "🔁 Giao dịch định kỳ",        NotificationManager.IMPORTANCE_DEFAULT));
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_DAILY,     "📊 Tóm tắt hàng ngày",        NotificationManager.IMPORTANCE_DEFAULT));
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_WEEKLY,    "📅 Tóm tắt tuần",             NotificationManager.IMPORTANCE_DEFAULT));
            nm.createNotificationChannel(new NotificationChannel(CHANNEL_INACTIVITY,"⏰ Nhắc nhở ghi giao dịch",   NotificationManager.IMPORTANCE_LOW));
        }
    }

    /** Cảnh báo ngân sách: gần ngưỡng (>= 80%) hoặc vượt (>= 100%) */
    public static void sendBudgetAlert(Context context, String categoryName, int usagePercent) {
        String title, message;
        int color;
        if (usagePercent >= 100) {
            title   = "🚨 Vượt ngân sách: " + categoryName;
            message = "Bạn đã chi vượt " + (usagePercent - 100) + "% ngân sách cho \"" + categoryName + "\" tháng này!";
            color   = 0xFFFF3B30;
        } else {
            title   = "⚠️ Gần ngưỡng: " + categoryName;
            message = "Bạn đã dùng " + usagePercent + "% ngân sách cho \"" + categoryName + "\". Hãy chi tiêu cẩn thận!";
            color   = 0xFFFF9500;
        }
        try {
            NotificationManagerCompat.from(context).notify(
                    (int)(System.currentTimeMillis() % 10000),
                    new NotificationCompat.Builder(context, CHANNEL_BUDGET)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle(title)
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(color).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Nhắc nhở hóa đơn sắp đến hạn */
    public static void sendBillReminder(Context context, String billTitle, long amount, int daysLeft) {
        String dueText = daysLeft <= 0 ? "⚡ Hôm nay đến hạn!" : "📅 Còn " + daysLeft + " ngày nữa";
        String message = "Hóa đơn \"" + billTitle + "\" " + dueText + "\nSố tiền: " + FormatUtils.formatMoney(amount);
        try {
            NotificationManagerCompat.from(context).notify(
                    (int)(System.currentTimeMillis() % 10000),
                    new NotificationCompat.Builder(context, CHANNEL_BILL)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("🧾 Nhắc nhở: " + billTitle)
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(daysLeft <= 0 ? 0xFFFF3B30 : 0xFFFFD93D)
                            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Xác nhận thanh toán hóa đơn thành công */
    public static void sendBillPaidConfirmation(Context context, String billTitle, long amount) {
        String message = "Đã thanh toán \"" + billTitle + "\" - " + FormatUtils.formatMoney(amount) + " thành công!";
        try {
            NotificationManagerCompat.from(context).notify(
                    (int)(System.currentTimeMillis() % 10000),
                    new NotificationCompat.Builder(context, CHANNEL_BILL)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("✅ Thanh toán thành công")
                            .setContentText(message).setColor(0xFF00FFC6)
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Thông báo giao dịch định kỳ vừa được xử lý */
    public static void sendRecurringProcessed(Context context, int count, long totalAmount) {
        if (count <= 0) return;
        String message = "Đã tự động thêm " + count + " giao dịch định kỳ.\nTổng: " + FormatUtils.formatMoney(totalAmount);
        try {
            NotificationManagerCompat.from(context).notify(
                    (int)(System.currentTimeMillis() % 10000),
                    new NotificationCompat.Builder(context, CHANNEL_RECURRING)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("🔁 Giao dịch định kỳ đã xử lý")
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(0xFF7F5AF0).setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Tóm tắt hàng ngày (9h tối) */
    public static void sendDailySummary(Context context, long todayExpense, long todayIncome) {
        String message = (todayExpense == 0 && todayIncome == 0)
                ? "Hôm nay chưa có giao dịch. Đừng quên ghi chép!"
                : "Chi tiêu hôm nay: " + FormatUtils.formatMoney(todayExpense)
                  + (todayIncome > 0 ? "\nThu nhập: " + FormatUtils.formatMoney(todayIncome) : "");
        try {
            NotificationManagerCompat.from(context).notify(9001,
                    new NotificationCompat.Builder(context, CHANNEL_DAILY)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("📊 Tóm tắt hôm nay")
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(0xFF7F5AF0).setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Tóm tắt tuần (thứ 2) */
    public static void sendWeeklyDigest(Context context, long weekExpense, long weekIncome,
                                         String topCategory, long topCatAmount) {
        String message = "Chi tiêu: " + FormatUtils.formatMoney(weekExpense) +
                "\nThu nhập: " + FormatUtils.formatMoney(weekIncome) +
                "\nTiết kiệm: " + FormatUtils.formatMoney(weekIncome - weekExpense);
        if (topCategory != null && !topCategory.isEmpty())
            message += "\n🏆 Nhiều nhất: " + topCategory + " (" + FormatUtils.formatMoney(topCatAmount) + ")";
        try {
            NotificationManagerCompat.from(context).notify(9002,
                    new NotificationCompat.Builder(context, CHANNEL_WEEKLY)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("📅 Tóm tắt tuần qua")
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(0xFF4A90E2).setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Nhắc nhở khi không dùng app > 2 ngày */
    public static void sendInactivityReminder(Context context, int daysSince) {
        String message = "Bạn chưa ghi giao dịch " + daysSince + " ngày rồi. Mở app để cập nhật chi tiêu nhé!";
        try {
            NotificationManagerCompat.from(context).notify(9003,
                    new NotificationCompat.Builder(context, CHANNEL_INACTIVITY)
                            .setSmallIcon(R.drawable.ic_receipt).setContentTitle("⏰ Nhắc nhở ghi giao dịch")
                            .setContentText(message).setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                            .setColor(0xFFFFB300).setPriority(NotificationCompat.PRIORITY_LOW).setAutoCancel(true).build());
        } catch (SecurityException ignored) {}
    }

    /** Lên lịch daily summary 21:00 hàng ngày */
    public static void scheduleDailySummary(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(context, SmartNotificationReceiver.class);
            intent.setAction(SmartNotificationReceiver.ACTION_DAILY_SUMMARY);
            PendingIntent pi = PendingIntent.getBroadcast(context, 9001, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 21);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            if (cal.getTimeInMillis() <= System.currentTimeMillis())
                cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
            am.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
        } catch (Exception ignored) {}
    }

    /** Lên lịch weekly digest thứ 2 lúc 9:00 */
    public static void scheduleWeeklyDigest(Context context) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(context, SmartNotificationReceiver.class);
            intent.setAction(SmartNotificationReceiver.ACTION_WEEKLY_DIGEST);
            PendingIntent pi = PendingIntent.getBroadcast(context, 9002, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 9);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            if (cal.getTimeInMillis() <= System.currentTimeMillis())
                cal.add(java.util.Calendar.WEEK_OF_YEAR, 1);
            am.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY * 7, pi);
        } catch (Exception ignored) {}
    }
}
