package com.example.appdemo.model;

public class Budget {
    public int id;
    public long userId;
    public String categoryName;
    public long budgetAmount;
    public int month;
    public int year;

    // Dữ liệu runtime (không lưu DB)
    public long spentAmount;

    public Budget(int id, long userId, String categoryName, long budgetAmount, int month, int year) {
        this.id = id;
        this.userId = userId;
        this.categoryName = categoryName;
        this.budgetAmount = budgetAmount;
        this.month = month;
        this.year = year;
    }

    public int getProgressPercent() {
        if (budgetAmount == 0) return 0;
        int percent = (int) ((spentAmount * 100) / budgetAmount);
        return Math.min(percent, 100);
    }
}
