package com.example.appdemo.currency;

import android.content.Context;
import android.content.SharedPreferences;

public class CurrencyManager {

    private static final String PREF_NAME = "app_currency";
    private static final String KEY_CODE   = "currency_code";
    private static final String KEY_SYMBOL = "currency_symbol";
    private static final String KEY_POS    = "symbol_position"; // "before" or "after"

    public static void saveCurrency(Context context, CurrencyModel model) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
          .putString(KEY_CODE,   model.getCode())
          .putString(KEY_SYMBOL, model.getSymbol())
          .putString(KEY_POS,    model.getSymbolPosition())
          .apply();
    }

    public static String getCurrencyCode(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_CODE, "VND");
    }

    public static String getCurrencySymbol(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_SYMBOL, "đ");
    }

    public static String getSymbolPosition(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_POS, "after");
    }

    /** Format số tiền theo currency đang chọn */
    public static String format(Context context, long amount) {
        String symbol = getCurrencySymbol(context);
        String position = getSymbolPosition(context);
        String formatted = formatNumber(amount);
        if ("before".equals(position)) {
            return symbol + formatted;
        } else {
            return formatted + " " + symbol;
        }
    }

    private static String formatNumber(long amount) {
        if (amount == 0) return "0";
        StringBuilder sb = new StringBuilder(Long.toString(Math.abs(amount)));
        int insertAt = sb.length() - 3;
        while (insertAt > 0) {
            sb.insert(insertAt, ',');
            insertAt -= 3;
        }
        return (amount < 0 ? "-" : "") + sb.toString();
    }
}