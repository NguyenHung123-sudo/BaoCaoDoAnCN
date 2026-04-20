package com.example.appdemo.utils;

import android.content.Context;

import com.example.appdemo.currency.CurrencyManager;

public class FormatUtils {

    /**
     * Format tiền dùng currency đang chọn (cần context).
     * Ví dụ: 1.000.000 ₫  /  $1,000,000  /  ¥1,000,000
     */
    public static String formatMoney(Context context, long amount) {
        return CurrencyManager.format(context, amount);
    }

    /**
     * Format không cần context - fallback đơn giản (dùng cho Adapter không có context dễ dàng)
     */
    public static String formatMoney(long amount) {
        if (amount == 0) return "0 đ";
        StringBuilder sb = new StringBuilder(Long.toString(Math.abs(amount)));
        int insertAt = sb.length() - 3;
        while (insertAt > 0) {
            sb.insert(insertAt, ',');
            insertAt -= 3;
        }
        return (amount < 0 ? "-" : "") + sb.toString() + " đ";
    }

    /**
     * Format với dấu +/- theo loại giao dịch
     */
    public static String formatMoneyWithSign(long amount, String type) {
        String formatted = formatMoney(amount);
        String sign = "expense".equals(type) ? "- " : "+ ";
        return sign + formatted;
    }

    /**
     * Format với dấu +/- theo loại giao dịch + context currency
     */
    public static String formatMoneyWithSign(Context context, long amount, String type) {
        String formatted = formatMoney(context, amount);
        String sign = "expense".equals(type) ? "- " : "+ ";
        return sign + formatted;
    }
}
