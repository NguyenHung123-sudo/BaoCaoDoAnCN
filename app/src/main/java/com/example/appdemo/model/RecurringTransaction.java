package com.example.appdemo.model;

public class RecurringTransaction {
    public int id;
    public long userId;
    public String categoryName;
    public long amount;
    public String type;         // 'income' or 'expense'
    public String note;
    public int dayOfMonth;      // Ngày trong tháng (1-28)
    public String nextDate;     // yyyy-MM-dd
    public boolean isActive;
    public String frequency;    // 'monthly' / 'weekly' / 'yearly'

    public RecurringTransaction(int id, long userId, String categoryName, long amount,
                                String type, String note, int dayOfMonth, String nextDate,
                                boolean isActive, String frequency) {
        this.id = id;
        this.userId = userId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.type = type;
        this.note = note != null ? note : "";
        this.dayOfMonth = dayOfMonth;
        this.nextDate = nextDate;
        this.isActive = isActive;
        this.frequency = frequency != null ? frequency : "monthly";
    }

    /** Backward compat constructor */
    public RecurringTransaction(int id, long userId, String categoryName, long amount,
                                String type, String note, int dayOfMonth, String nextDate, boolean isActive) {
        this(id, userId, categoryName, amount, type, note, dayOfMonth, nextDate, isActive, "monthly");
    }

    /** Label hiển thị tần suất */
    public String getFrequencyLabel() {
        switch (frequency) {
            case "weekly":  return "Hàng tuần";
            case "yearly":  return "Hàng năm";
            default:        return "Hàng tháng";
        }
    }

    /**
     * Số ngày còn lại đến lần thực thi tiếp theo.
     */
    public int getDaysUntilNext(String todayDate) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date today = sdf.parse(todayDate);
            java.util.Date next  = sdf.parse(nextDate);
            if (today == null || next == null) return 0;
            long diff = next.getTime() - today.getTime();
            return (int)(diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) {
            return 0;
        }
    }
}
