package com.example.appdemo.model;

public class BillReminder {
    public int id;
    public long userId;
    public String title;
    public long amount;
    public int dueDay;             // Ngày đến hạn trong tháng (1-28)
    public String category;        // Điện, Nước, Internet, v.v.
    public String note;
    public boolean isPaid;         // Đã trả tháng này chưa
    public String paidDate;        // Ngày đã trả (yyyy-MM-dd)
    public int remindDaysBefore;   // Nhắc trước N ngày
    public String nextDueDate;     // Ngày đến hạn tiếp theo (yyyy-MM-dd)
    public boolean isActive;

    public BillReminder(int id, long userId, String title, long amount,
                        int dueDay, String category, String note,
                        boolean isPaid, String paidDate,
                        int remindDaysBefore, String nextDueDate, boolean isActive) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.amount = amount;
        this.dueDay = dueDay;
        this.category = category != null ? category : "";
        this.note = note != null ? note : "";
        this.isPaid = isPaid;
        this.paidDate = paidDate != null ? paidDate : "";
        this.remindDaysBefore = remindDaysBefore;
        this.nextDueDate = nextDueDate != null ? nextDueDate : "";
        this.isActive = isActive;
    }

    /**
     * Số ngày còn lại đến hạn thanh toán.
     * Âm = đã quá hạn, 0 = hôm nay, dương = còn X ngày
     */
    public int getDaysUntilDue(String todayDate) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date today = sdf.parse(todayDate);
            java.util.Date due   = sdf.parse(nextDueDate);
            if (today == null || due == null) return 999;
            long diff = due.getTime() - today.getTime();
            return (int)(diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) {
            return 999;
        }
    }

    /**
     * Mức độ khẩn cấp: 0=ok, 1=sắp đến (trong remindDaysBefore), 2=quá hạn
     */
    public int getUrgencyLevel(String todayDate) {
        if (isPaid) return 0;
        int days = getDaysUntilDue(todayDate);
        if (days < 0) return 2;                       // Quá hạn
        if (days <= remindDaysBefore) return 1;        // Sắp đến
        return 0;                                      // Bình thường
    }
}
