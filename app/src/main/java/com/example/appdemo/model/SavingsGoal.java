package com.example.appdemo.model;

public class SavingsGoal {
    public int id;
    public long userId;
    public String name;
    public long targetAmount;
    public String createdDate;    // yyyy-MM-dd
    public String deadlineDate;   // yyyy-MM-dd - hạn chót (có thể rỗng)
    public long monthlyRequired;  // tiết kiệm/tháng cần đạt

    // Runtime field - tính từ DB
    public long currentAmount;

    public SavingsGoal(int id, long userId, String name, long targetAmount,
                       String createdDate, String deadlineDate, long monthlyRequired) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.targetAmount = targetAmount;
        this.createdDate = createdDate;
        this.deadlineDate = deadlineDate != null ? deadlineDate : "";
        this.monthlyRequired = monthlyRequired;
    }

    /** Backward compat */
    public SavingsGoal(int id, long userId, String name, long targetAmount, String createdDate) {
        this(id, userId, name, targetAmount, createdDate, "", 0);
    }

    public int getProgressPercent() {
        if (targetAmount == 0) return 0;
        int pct = (int)((currentAmount * 100) / targetAmount);
        return Math.min(pct, 100);
    }

    public long getRemainingAmount() {
        return Math.max(targetAmount - currentAmount, 0);
    }

    public boolean hasDeadline() {
        return deadlineDate != null && !deadlineDate.isEmpty();
    }

    /**
     * Số tháng còn lại đến deadline.
     * Trả về -1 nếu không có deadline hoặc đã quá hạn.
     */
    public int getMonthsRemaining(String todayDate) {
        if (!hasDeadline()) return -1;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.setTime(sdf.parse(todayDate));
            java.util.Calendar deadline = java.util.Calendar.getInstance();
            deadline.setTime(sdf.parse(deadlineDate));

            int months = (deadline.get(java.util.Calendar.YEAR) - today.get(java.util.Calendar.YEAR)) * 12
                    + (deadline.get(java.util.Calendar.MONTH) - today.get(java.util.Calendar.MONTH));
            return Math.max(months, 0);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Tính tiết kiệm/tháng cần đạt.
     * Dựa trên số tiền còn thiếu và số tháng đến deadline.
     */
    public long calcMonthlyRequired(String todayDate) {
        if (!hasDeadline()) return 0;
        int months = getMonthsRemaining(todayDate);
        if (months <= 0) return getRemainingAmount();
        return getRemainingAmount() / months;
    }

    /**
     * Mức độ cảnh báo pace:
     * 0 = đạt/vượt kế hoạch (hoặc không có deadline)
     * 1 = hơi chậm (đạt <80% tốc độ cần)
     * 2 = trễ nghiêm trọng (<50%)
     */
    public int getPaceWarning(String todayDate) {
        if (!hasDeadline() || monthlyRequired <= 0) return 0;
        long required = calcMonthlyRequired(todayDate);
        if (required <= 0) return 0;
        // Ước tính pace thực tế: currentAmount / số tháng đã qua
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Calendar created = java.util.Calendar.getInstance();
            created.setTime(sdf.parse(createdDate));
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.setTime(sdf.parse(todayDate));

            int monthsElapsed = (today.get(java.util.Calendar.YEAR) - created.get(java.util.Calendar.YEAR)) * 12
                    + (today.get(java.util.Calendar.MONTH) - created.get(java.util.Calendar.MONTH));
            if (monthsElapsed <= 0) return 0;

            long actualPacePerMonth = currentAmount / monthsElapsed;
            long neededPace = monthlyRequired;
            if (neededPace <= 0) return 0;

            int pacePercent = (int)((actualPacePerMonth * 100) / neededPace);
            if (pacePercent >= 80) return 0;
            if (pacePercent >= 50) return 1;
            return 2;
        } catch (Exception e) {
            return 0;
        }
    }
}
