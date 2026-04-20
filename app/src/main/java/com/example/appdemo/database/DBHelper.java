package com.example.appdemo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "finance_app.db";
    private static final int DB_VERSION = 7;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. BẢNG USERS
        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE," +
                        "email TEXT," +
                        "password TEXT)"
        );

        // 2. BẢNG CATEGORIES
        db.execSQL(
                "CREATE TABLE categories (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "name TEXT," +
                        "type TEXT," +
                        "icon TEXT," +
                        "color TEXT)"
        );

        // 3. BẢNG TRANSACTIONS
        db.execSQL(
                "CREATE TABLE transactions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "category_name TEXT," +
                        "amount INTEGER," +
                        "date TEXT," +
                        "type TEXT," +
                        "note TEXT," +
                        "wallet_id INTEGER DEFAULT 0)"
        );

        // 4. BẢNG BUDGETS
        db.execSQL(
                "CREATE TABLE budgets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "category_name TEXT," +
                        "budget_amount INTEGER," +
                        "month INTEGER," +
                        "year INTEGER)"
        );

        // 5. BẢNG RECURRING - v5: thêm frequency
        db.execSQL(
                "CREATE TABLE recurring (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "category_name TEXT," +
                        "amount INTEGER," +
                        "type TEXT," +
                        "note TEXT," +
                        "day_of_month INTEGER," +
                        "next_date TEXT," +
                        "is_active INTEGER DEFAULT 1," +
                        "frequency TEXT DEFAULT 'monthly')"  // monthly / weekly / yearly
        );

        // 6. BẢNG SAVINGS GOALS - v5: thêm deadline_date, monthly_required
        db.execSQL(
                "CREATE TABLE savings_goals (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "name TEXT," +
                        "target_amount INTEGER," +
                        "created_date TEXT," +
                        "deadline_date TEXT," +       // hạn chót (có thể null)
                        "monthly_required INTEGER DEFAULT 0)"  // tiết kiệm/tháng cần
        );

        // 7. BẢNG BILL REMINDERS - v5: MỚI
        db.execSQL(
                "CREATE TABLE bill_reminders (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "title TEXT," +
                        "amount INTEGER," +
                        "due_day INTEGER," +             // ngày trong tháng (1-28)
                        "category TEXT," +
                        "note TEXT," +
                        "is_paid INTEGER DEFAULT 0," +   // 0=chưa trả, 1=đã trả tháng này
                        "paid_date TEXT," +
                        "remind_days_before INTEGER DEFAULT 3," +
                        "next_due_date TEXT," +
                        "is_active INTEGER DEFAULT 1)"
        );

        // 8. BẢNG WALLETS - v6: Quản lý nhiều ví
        db.execSQL(createWalletsSQL());
    }

    private String createWalletsSQL() {
        return "CREATE TABLE wallets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "name TEXT," +
                "type TEXT," +        // cash / bank / ewallet
                "balance INTEGER DEFAULT 0," +
                "icon TEXT," +
                "color TEXT," +
                "is_default INTEGER DEFAULT 0)";
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            try { db.execSQL("ALTER TABLE transactions ADD COLUMN note TEXT"); } catch (Exception ignored) {}
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS budgets (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "user_id INTEGER," +
                            "category_name TEXT," +
                            "budget_amount INTEGER," +
                            "month INTEGER," +
                            "year INTEGER)"
            );
        }

        if (oldVersion < 4) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS recurring (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "user_id INTEGER," +
                            "category_name TEXT," +
                            "amount INTEGER," +
                            "type TEXT," +
                            "note TEXT," +
                            "day_of_month INTEGER," +
                            "next_date TEXT," +
                            "is_active INTEGER DEFAULT 1)"
            );
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS savings_goals (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "user_id INTEGER," +
                            "name TEXT," +
                            "target_amount INTEGER," +
                            "created_date TEXT)"
            );
        }

        if (oldVersion < 5) {
            // Thêm frequency cho recurring
            try { db.execSQL("ALTER TABLE recurring ADD COLUMN frequency TEXT DEFAULT 'monthly'"); } catch (Exception ignored) {}
            // Thêm deadline/monthly_required cho savings_goals
            try { db.execSQL("ALTER TABLE savings_goals ADD COLUMN deadline_date TEXT"); } catch (Exception ignored) {}
            try { db.execSQL("ALTER TABLE savings_goals ADD COLUMN monthly_required INTEGER DEFAULT 0"); } catch (Exception ignored) {}
            // Tạo bảng bill_reminders
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS bill_reminders (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "user_id INTEGER," +
                            "title TEXT," +
                            "amount INTEGER," +
                            "due_day INTEGER," +
                            "category TEXT," +
                            "note TEXT," +
                            "is_paid INTEGER DEFAULT 0," +
                            "paid_date TEXT," +
                            "remind_days_before INTEGER DEFAULT 3," +
                            "next_due_date TEXT," +
                            "is_active INTEGER DEFAULT 1)"
            );
        }

        if (oldVersion < 6) {
            // Tạo bảng wallets
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS " + createWalletsSQL().substring("CREATE TABLE wallets".length() + 1 > 0 ? 0 : 0).replace("CREATE TABLE wallets", "wallets"));
            } catch (Exception ignored) {}
            db.execSQL("CREATE TABLE IF NOT EXISTS wallets (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER," +
                    "name TEXT," +
                    "type TEXT," +
                    "balance INTEGER DEFAULT 0," +
                    "icon TEXT," +
                    "color TEXT," +
                    "is_default INTEGER DEFAULT 0)");
        }
        if (oldVersion < 7) {
            try { db.execSQL("ALTER TABLE transactions ADD COLUMN wallet_id INTEGER DEFAULT 0"); } catch (Exception ignored) {}
        }
    }

    // ==========================================
    // =               AUTH QUERIES             =
    // ==========================================

    public long insertUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("email", email);
        cv.put("password", password);
        long id = db.insert("users", null, cv);
        db.close();
        return id;
    }

    public long checkLoginAndGetId(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username=? AND password=?",
                new String[]{username, password});

        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        db.close();
        return userId;
    }

    public long loginOrRegisterWithGoogle(String email, String displayName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email=?", new String[]{email});
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        db.close();

        if (userId == -1) {
            // New user from Google
            String usernameToUse = email.split("@")[0];
            if (checkUsernameExists(usernameToUse)) {
                usernameToUse = usernameToUse + "_" + System.currentTimeMillis();
            }
            userId = insertUser(usernameToUse, email, "google_login_no_password");
            if (userId != -1) {
                setupDefaultCategories(userId);
                // Tạo 1 ví mặc định cơ bản
                addWallet(userId, "Ví mặc định", "cash", 0, "💵", "#00FFC6", true);
            }
        }
        return userId;
    }

    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE username=?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public Cursor getUserInfo(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT username, email FROM users WHERE id=?",
                new String[]{String.valueOf(userId)}
        );
    }

    public boolean updatePassword(long userId, String oldPassword, String newPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE id=? AND password=?",
                new String[]{String.valueOf(userId), oldPassword});
        boolean match = cursor.getCount() > 0;
        cursor.close();
        db.close();

        if (!match) return false;

        SQLiteDatabase dbW = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);
        dbW.update("users", cv, "id=?", new String[]{String.valueOf(userId)});
        dbW.close();
        return true;
    }

    // ==========================================
    // =           CATEGORIES QUERIES           =
    // ==========================================

    public void addCategory(long userId, String name, String type, String icon, String color) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("type", type);
        cv.put("icon", icon);
        cv.put("color", color);
        db.insert("categories", null, cv);
        db.close();
    }

    public Cursor getCategories(long userId, String type) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM categories WHERE user_id=? AND type=?",
                new String[]{String.valueOf(userId), type}
        );
    }

    public ArrayList<String> getCategoryNames(long userId, String type) {
        ArrayList<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT name FROM categories WHERE user_id=? AND type=?",
                new String[]{String.valueOf(userId), type}
        );
        while (cursor.moveToNext()) {
            names.add(cursor.getString(0));
        }
        cursor.close();
        db.close();
        return names;
    }

    public void setupDefaultCategories(long userId) {
        addCategory(userId, "Sức khỏe", "expense", "ic_heart", "#FF3B30");
        addCategory(userId, "Giải trí", "expense", "ic_game", "#4DB6AC");
        addCategory(userId, "Trang chủ", "expense", "ic_home", "#FF9500");
        addCategory(userId, "Cafe", "expense", "ic_coffee", "#AF8FE5");
        addCategory(userId, "Giáo dục", "expense", "ic_book", "#4A90E2");
        addCategory(userId, "Ăn uống", "expense", "ic_food", "#FF6B6B");
        addCategory(userId, "Di chuyển", "expense", "ic_car", "#FFA726");

        addCategory(userId, "Lương", "income", "ic_money", "#00FFC6");
        addCategory(userId, "Thưởng", "income", "ic_gift", "#00FFC6");
        addCategory(userId, "Đầu tư", "income", "ic_chart", "#7F5AF0");
    }

    // ==========================================
    // =          TRANSACTIONS QUERIES          =
    // ==========================================

    private void updateWalletBalanceWithOpenDB(SQLiteDatabase db, int walletId, long amount, String type, boolean isAdd) {
        Cursor c = db.rawQuery("SELECT balance FROM wallets WHERE id=?", new String[]{String.valueOf(walletId)});
        if (c.moveToFirst()) {
            long currentBalance = c.getLong(0);
            long change = type.equals("income") ? amount : -amount;
            if (!isAdd) change = -change;
            ContentValues cv = new ContentValues();
            cv.put("balance", currentBalance + change);
            db.update("wallets", cv, "id=?", new String[]{String.valueOf(walletId)});
        }
        c.close();
    }

    public void addTransaction(long userId, String categoryName, long amount, String date, String type, String note, int walletId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("category_name", categoryName);
        cv.put("amount", amount);
        cv.put("date", date);
        cv.put("type", type);
        cv.put("note", note);
        cv.put("wallet_id", walletId);
        db.insert("transactions", null, cv);
        
        if (walletId > 0) {
            updateWalletBalanceWithOpenDB(db, walletId, amount, type, true);
        }
        db.close();
    }

    public void addTransaction(long userId, String categoryName, int amount, String date, String type) {
        addTransaction(userId, categoryName, (long) amount, date, type, "", 0);
    }

    public void updateTransaction(int transId, String categoryName, long amount, String date, String type, String note, int walletId) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Hoàn lại tiền cho ví cũ
        Cursor c = db.rawQuery("SELECT amount, type, IFNULL(wallet_id,0) FROM transactions WHERE id=?", new String[]{String.valueOf(transId)});
        long oldAmount = 0; String oldType = ""; int oldWalletId = 0;
        if (c.moveToFirst()) { oldAmount = c.getLong(0); oldType = c.getString(1); oldWalletId = c.getInt(2); }
        c.close();
        if (oldWalletId > 0) {
            updateWalletBalanceWithOpenDB(db, oldWalletId, oldAmount, oldType, false);
        }

        // Cập nhật CSDL Transaction
        ContentValues cv = new ContentValues();
        cv.put("category_name", categoryName);
        cv.put("amount", amount);
        cv.put("date", date);
        cv.put("type", type);
        cv.put("note", note);
        cv.put("wallet_id", walletId);
        db.update("transactions", cv, "id=?", new String[]{String.valueOf(transId)});
        
        // Trừ/Cộng tiền vào ví mới
        if (walletId > 0) {
            updateWalletBalanceWithOpenDB(db, walletId, amount, type, true);
        }
        
        db.close();
    }

    public long getTotalAmountByType(long userId, String type) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE user_id=? AND type=?",
                new String[]{String.valueOf(userId), type}
        );
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        db.close();
        return total;
    }

    public long getTotalAmountByMonth(long userId, String type, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String monthStr = String.format("%04d-%02d", year, month);
        Cursor cursor = db.rawQuery(
                "SELECT SUM(amount) FROM transactions WHERE user_id=? AND type=? AND date LIKE ?",
                new String[]{String.valueOf(userId), type, monthStr + "%"}
        );
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        db.close();
        return total;
    }

    /**
     * Lấy chi tiêu theo danh mục trong tháng để kiểm tra budget alert.
     * Returns Cursor với (category_name, spent)
     */
    public Cursor getExpenseByCategory(long userId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        String monthStr = String.format("%04d-%02d", year, month) + "%";
        return db.rawQuery(
                "SELECT category_name, SUM(amount) as spent FROM transactions " +
                        "WHERE user_id=? AND type='expense' AND date LIKE ? " +
                        "GROUP BY category_name",
                new String[]{String.valueOf(userId), monthStr}
        );
    }

    /**
     * Kiểm tra danh mục vừa chi có vượt/gần budget không.
     * Trả về phần trăm đã dùng (0-100+). -1 = không có budget.
     */
    public int getBudgetUsagePercent(long userId, String categoryName, int month, int year) {
        // Lấy budget
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor bc = db.rawQuery(
                "SELECT budget_amount FROM budgets WHERE user_id=? AND category_name=? AND month=? AND year=?",
                new String[]{String.valueOf(userId), categoryName, String.valueOf(month), String.valueOf(year)});
        if (!bc.moveToFirst()) { bc.close(); db.close(); return -1; }
        long budget = bc.getLong(0);
        bc.close();

        if (budget <= 0) { db.close(); return -1; }

        // Lấy spent
        String monthStr = String.format("%04d-%02d", year, month) + "%";
        Cursor sc = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM transactions " +
                        "WHERE user_id=? AND type='expense' AND category_name=? AND date LIKE ?",
                new String[]{String.valueOf(userId), categoryName, monthStr});
        long spent = 0;
        if (sc.moveToFirst()) spent = sc.getLong(0);
        sc.close();
        db.close();

        return (int)((spent * 100) / budget);
    }

    public Cursor getTransactionsByDateRange(long userId, String type, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (startDate.equals(endDate)) {
            return db.rawQuery(
                    "SELECT category_name, SUM(amount) as total FROM transactions " +
                            "WHERE user_id=? AND type=? AND date=? GROUP BY category_name",
                    new String[]{String.valueOf(userId), type, startDate});
        } else {
            return db.rawQuery(
                    "SELECT category_name, SUM(amount) as total FROM transactions " +
                            "WHERE user_id=? AND type=? AND date>=? AND date<=? GROUP BY category_name",
                    new String[]{String.valueOf(userId), type, startDate, endDate});
        }
    }

    public Cursor getAllTransactionsDesc(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, user_id, category_name, amount, date, type, note " +
                        "FROM transactions WHERE user_id=? ORDER BY date DESC, id DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    public Cursor searchTransactions(long userId, String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        String likeKeyword = "%" + keyword + "%";
        return db.rawQuery(
                "SELECT id, user_id, category_name, amount, date, type, note " +
                        "FROM transactions " +
                        "WHERE user_id=? AND (category_name LIKE ? OR note LIKE ?) " +
                        "ORDER BY date DESC, id DESC",
                new String[]{String.valueOf(userId), likeKeyword, likeKeyword}
        );
    }

    public Cursor getRecentTransactions(long userId, int limit) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT id, user_id, category_name, amount, date, type, note " +
                        "FROM transactions WHERE user_id=? ORDER BY date DESC, id DESC LIMIT ?",
                new String[]{String.valueOf(userId), String.valueOf(limit)}
        );
    }

    public void deleteTransaction(int transactionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Hoàn lại tiền cho ví
        Cursor c = db.rawQuery("SELECT amount, type, IFNULL(wallet_id,0) FROM transactions WHERE id=?", new String[]{String.valueOf(transactionId)});
        long oldAmount = 0; String oldType = ""; int oldWalletId = 0;
        if (c.moveToFirst()) { oldAmount = c.getLong(0); oldType = c.getString(1); oldWalletId = c.getInt(2); }
        c.close();
        if (oldWalletId > 0) {
            updateWalletBalanceWithOpenDB(db, oldWalletId, oldAmount, oldType, false);
        }

        db.delete("transactions", "id=?", new String[]{String.valueOf(transactionId)});
        db.close();
    }

    // ==========================================
    // =            BUDGET QUERIES              =
    // ==========================================

    public void setBudget(long userId, String categoryName, long budgetAmount, int month, int year) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM budgets WHERE user_id=? AND category_name=? AND month=? AND year=?",
                new String[]{String.valueOf(userId), categoryName, String.valueOf(month), String.valueOf(year)}
        );
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("budget_amount", budgetAmount);
            db.update("budgets", cv,
                    "user_id=? AND category_name=? AND month=? AND year=?",
                    new String[]{String.valueOf(userId), categoryName, String.valueOf(month), String.valueOf(year)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("category_name", categoryName);
            cv.put("budget_amount", budgetAmount);
            cv.put("month", month);
            cv.put("year", year);
            db.insert("budgets", null, cv);
        }
        cursor.close();
        db.close();
    }

    public Cursor getBudgets(long userId, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT b.id, b.category_name, b.budget_amount, " +
                        "COALESCE((SELECT SUM(t.amount) FROM transactions t " +
                        "WHERE t.user_id=b.user_id AND t.category_name=b.category_name " +
                        "AND t.type='expense' AND t.date LIKE ?), 0) as spent " +
                        "FROM budgets b WHERE b.user_id=? AND b.month=? AND b.year=? " +
                        "ORDER BY b.category_name",
                new String[]{
                        String.format("%04d-%02d", year, month) + "%",
                        String.valueOf(userId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );
    }

    public void deleteBudget(int budgetId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("budgets", "id=?", new String[]{String.valueOf(budgetId)});
        db.close();
    }

    // =====================================================
    // =         RECURRING TRANSACTIONS (v4/v5)           =
    // =====================================================

    public long addRecurring(long userId, String categoryName, long amount, String type,
                             String note, int dayOfMonth, String nextDate, String frequency) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("category_name", categoryName);
        cv.put("amount", amount);
        cv.put("type", type);
        cv.put("note", note);
        cv.put("day_of_month", dayOfMonth);
        cv.put("next_date", nextDate);
        cv.put("is_active", 1);
        cv.put("frequency", frequency != null ? frequency : "monthly");
        long id = db.insert("recurring", null, cv);
        db.close();
        return id;
    }

    /** Backward compat */
    public long addRecurring(long userId, String categoryName, long amount, String type,
                             String note, int dayOfMonth, String nextDate) {
        return addRecurring(userId, categoryName, amount, type, note, dayOfMonth, nextDate, "monthly");
    }

    public Cursor getRecurringList(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, user_id, category_name, amount, type, note, day_of_month, next_date, is_active, " +
                        "COALESCE(frequency,'monthly') as frequency " +
                        "FROM recurring WHERE user_id=? ORDER BY day_of_month ASC",
                new String[]{String.valueOf(userId)}
        );
    }

    /**
     * Lấy tổng chi phí định kỳ theo tháng (chỉ loại expense, is_active=1)
     */
    public long getRecurringMonthlyTotal(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        long total = 0;
        // monthly: cộng thẳng
        Cursor c1 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM recurring " +
                        "WHERE user_id=? AND is_active=1 AND type='expense' AND COALESCE(frequency,'monthly')='monthly'",
                new String[]{String.valueOf(userId)});
        if (c1.moveToFirst()) total += c1.getLong(0);
        c1.close();

        // weekly: x4 tuần/tháng
        Cursor c2 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM recurring " +
                        "WHERE user_id=? AND is_active=1 AND type='expense' AND frequency='weekly'",
                new String[]{String.valueOf(userId)});
        if (c2.moveToFirst()) total += c2.getLong(0) * 4;
        c2.close();

        // yearly: /12 tháng
        Cursor c3 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM recurring " +
                        "WHERE user_id=? AND is_active=1 AND type='expense' AND frequency='yearly'",
                new String[]{String.valueOf(userId)});
        if (c3.moveToFirst()) total += c3.getLong(0) / 12;
        c3.close();

        db.close();
        return total;
    }

    /**
     * Xử lý giao dịch định kỳ: insert vào transactions, tính next_date mới.
     * Gọi mỗi lần app mở.
     */
    public int processRecurring(long userId, String todayDate) {
        SQLiteDatabase db = getWritableDatabase();
        
        // Tìm ví mặc định
        Cursor wc = db.rawQuery("SELECT id FROM wallets WHERE user_id=? AND is_default=1", new String[]{String.valueOf(userId)});
        int defaultWalletId = 0;
        if (wc.moveToFirst()) defaultWalletId = wc.getInt(0);
        wc.close();

        int count = 0;
        Cursor cursor = db.rawQuery(
                "SELECT id, category_name, amount, type, note, day_of_month, next_date, " +
                        "COALESCE(frequency,'monthly') as frequency " +
                        "FROM recurring WHERE user_id=? AND is_active=1 AND next_date<=?",
                new String[]{String.valueOf(userId), todayDate}
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int rid           = cursor.getInt(0);
                String catName    = cursor.getString(1);
                long amount       = cursor.getLong(2);
                String type       = cursor.getString(3);
                String note       = cursor.getString(4);
                int dayOfMonth    = cursor.getInt(5);
                String nextDate   = cursor.getString(6);
                String frequency  = cursor.getString(7);

                // Insert giao dịch
                ContentValues cv = new ContentValues();
                cv.put("user_id", userId);
                cv.put("category_name", catName);
                cv.put("amount", amount);
                cv.put("date", nextDate);
                cv.put("type", type);
                cv.put("note", (note != null ? note : "") + " (Định kỳ)");
                cv.put("wallet_id", defaultWalletId);
                db.insert("transactions", null, cv);
                if (defaultWalletId > 0) updateWalletBalanceWithOpenDB(db, defaultWalletId, amount, type, true);
                count++;

                // Tính next_date theo frequency
                try {
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
                    cal.setTime(sdf.parse(nextDate));

                    if ("weekly".equals(frequency)) {
                        cal.add(java.util.Calendar.WEEK_OF_YEAR, 1);
                    } else if ("yearly".equals(frequency)) {
                        cal.add(java.util.Calendar.YEAR, 1);
                    } else {
                        // monthly
                        cal.add(java.util.Calendar.MONTH, 1);
                        int maxDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                        cal.set(java.util.Calendar.DAY_OF_MONTH, Math.min(dayOfMonth, maxDay));
                    }
                    String newNextDate = sdf.format(cal.getTime());

                    ContentValues update = new ContentValues();
                    update.put("next_date", newNextDate);
                    db.update("recurring", update, "id=?", new String[]{String.valueOf(rid)});
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            cursor.close();
        }
        db.close();
        return count;
    }

    public void deleteRecurring(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("recurring", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void toggleRecurringActive(int id, boolean active) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_active", active ? 1 : 0);
        db.update("recurring", cv, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // =====================================================
    // =           SAVINGS GOALS (v4/v5)                  =
    // =====================================================

    public long addSavingsGoal(long userId, String name, long targetAmount,
                               String createdDate, String deadlineDate, long monthlyRequired) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("target_amount", targetAmount);
        cv.put("created_date", createdDate);
        cv.put("deadline_date", deadlineDate);
        cv.put("monthly_required", monthlyRequired);
        long id = db.insert("savings_goals", null, cv);
        db.close();
        return id;
    }

    /** Backward compat */
    public long addSavingsGoal(long userId, String name, long targetAmount, String createdDate) {
        return addSavingsGoal(userId, name, targetAmount, createdDate, null, 0);
    }

    public Cursor getSavingsGoals(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, name, target_amount, created_date, " +
                        "COALESCE(deadline_date,'') as deadline_date, " +
                        "COALESCE(monthly_required,0) as monthly_required " +
                        "FROM savings_goals WHERE user_id=? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    public void deleteSavingsGoal(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("savings_goals", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * Tính số tiền tiết kiệm từ ngày tạo goal đến nay.
     * savings = SUM(income) - SUM(expense) từ ngày đó đến nay.
     */
    public long getSavingsAmount(long userId, String fromDate) {
        SQLiteDatabase db = getReadableDatabase();
        long income = 0, expense = 0;

        Cursor c1 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM transactions WHERE user_id=? AND type='income' AND date>=?",
                new String[]{String.valueOf(userId), fromDate});
        if (c1 != null) {
            if (c1.moveToFirst()) income = c1.getLong(0);
            c1.close();
        }

        Cursor c2 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM transactions WHERE user_id=? AND type='expense' AND date>=?",
                new String[]{String.valueOf(userId), fromDate});
        if (c2 != null) {
            if (c2.moveToFirst()) expense = c2.getLong(0);
            c2.close();
        }

        return Math.max(income - expense, 0);
    }

    // =====================================================
    // =          BILL REMINDERS (v5 - MỚI)               =
    // =====================================================

    public long addBillReminder(long userId, String title, long amount, int dueDay,
                                String category, String note, int remindDaysBefore, String nextDueDate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("title", title);
        cv.put("amount", amount);
        cv.put("due_day", dueDay);
        cv.put("category", category);
        cv.put("note", note);
        cv.put("is_paid", 0);
        cv.put("paid_date", "");
        cv.put("remind_days_before", remindDaysBefore);
        cv.put("next_due_date", nextDueDate);
        cv.put("is_active", 1);
        long id = db.insert("bill_reminders", null, cv);
        db.close();
        return id;
    }

    public Cursor getBillReminders(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, user_id, title, amount, due_day, category, note, " +
                        "is_paid, paid_date, remind_days_before, next_due_date, is_active " +
                        "FROM bill_reminders WHERE user_id=? AND is_active=1 " +
                        "ORDER BY due_day ASC",
                new String[]{String.valueOf(userId)}
        );
    }

    /**
     * Đánh dấu hóa đơn đã trả. Tính next_due_date tháng sau.
     */
    public void markBillPaid(int billId, int dueDay, String paidDate) {
        SQLiteDatabase db = getWritableDatabase();

        // Tính next due date (tháng sau)
        String nextDue = paidDate;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(sdf.parse(paidDate));
            cal.add(java.util.Calendar.MONTH, 1);
            int maxDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
            cal.set(java.util.Calendar.DAY_OF_MONTH, Math.min(dueDay, maxDay));
            nextDue = sdf.format(cal.getTime());
        } catch (Exception e) {
            e.printStackTrace();
        }

        ContentValues cv = new ContentValues();
        cv.put("is_paid", 1);
        cv.put("paid_date", paidDate);
        cv.put("next_due_date", nextDue);
        db.update("bill_reminders", cv, "id=?", new String[]{String.valueOf(billId)});
        db.close();
    }

    /**
     * Reset trạng thái đã trả về chưa trả (dùng khi user muốn hủy đánh dấu).
     */
    public void markBillUnpaid(int billId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_paid", 0);
        cv.put("paid_date", "");
        db.update("bill_reminders", cv, "id=?", new String[]{String.valueOf(billId)});
        db.close();
    }

    public void deleteBillReminder(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("bill_reminders", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void toggleBillActive(int id, boolean active) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_active", active ? 1 : 0);
        db.update("bill_reminders", cv, "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * Lấy các hóa đơn sắp đến hạn (dùng cho notification check).
     * Trả về hóa đơn chưa trả có next_due_date <= todayDate + remindDaysBefore
     */
    public Cursor getUpcomingBills(long userId, String todayDate) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, title, amount, due_day, remind_days_before, next_due_date " +
                        "FROM bill_reminders " +
                        "WHERE user_id=? AND is_active=1 AND is_paid=0 AND next_due_date>=? " +
                        "ORDER BY next_due_date ASC",
                new String[]{String.valueOf(userId), todayDate}
        );
    }

    /**
     * Thống kê hóa đơn tháng: tổng, đã trả, chưa trả.
     * Returns long[3] = {total, paid, unpaid}
     */
    public long[] getBillStatsByMonth(long userId, int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        String monthStr = String.format("%04d-%02d", year, month);

        // Tổng tất cả hóa đơn active
        Cursor c1 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM bill_reminders WHERE user_id=? AND is_active=1",
                new String[]{String.valueOf(userId)});
        long total = 0;
        if (c1.moveToFirst()) total = c1.getLong(0);
        c1.close();

        // Đã trả trong tháng này
        Cursor c2 = db.rawQuery(
                "SELECT COALESCE(SUM(amount),0) FROM bill_reminders " +
                        "WHERE user_id=? AND is_active=1 AND is_paid=1 AND paid_date LIKE ?",
                new String[]{String.valueOf(userId), monthStr + "%"});
        long paid = 0;
        if (c2.moveToFirst()) paid = c2.getLong(0);
        c2.close();

        db.close();
        return new long[]{total, paid, total - paid};
    }

    // =====================================================
    // =         BAR CHART / ANALYTICS                    =
    // =====================================================

    public long[] getMonthlyTotals(long userId, String type, int year) {
        long[] totals = new long[12];
        SQLiteDatabase db = getReadableDatabase();
        for (int m = 1; m <= 12; m++) {
            String monthStr = String.format(java.util.Locale.getDefault(), "%04d-%02d", year, m);
            Cursor c = db.rawQuery(
                    "SELECT COALESCE(SUM(amount),0) FROM transactions " +
                            "WHERE user_id=? AND type=? AND date LIKE ?",
                    new String[]{String.valueOf(userId), type, monthStr + "%"}
            );
            if (c != null) {
                if (c.moveToFirst()) totals[m - 1] = c.getLong(0);
                c.close();
            }
        }
        return totals;
    }

    public long[] getMonthComparison(long userId, String type, int month, int year) {
        long current  = getTotalAmountByMonth(userId, type, month, year);
        int prevMonth = month - 1;
        int prevYear  = year;
        if (prevMonth == 0) { prevMonth = 12; prevYear--; }
        long previous = getTotalAmountByMonth(userId, type, prevMonth, prevYear);
        return new long[]{current, previous};
    }

    // =====================================================
    // =         WALLETS (v6) - Quản lý nhiều ví          =
    // =====================================================

    public long addWallet(long userId, String name, String type, long balance, String icon, String color, boolean isDefault) {
        SQLiteDatabase db = getWritableDatabase();
        if (isDefault) {
            // Bỏ default của ví cũ
            ContentValues cv0 = new ContentValues();
            cv0.put("is_default", 0);
            db.update("wallets", cv0, "user_id=?", new String[]{String.valueOf(userId)});
        }
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("type", type);
        cv.put("balance", balance);
        cv.put("icon", icon);
        cv.put("color", color);
        cv.put("is_default", isDefault ? 1 : 0);
        long id = db.insert("wallets", null, cv);
        db.close();
        return id;
    }

    public Cursor getWallets(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id, user_id, name, type, balance, icon, color, is_default " +
                        "FROM wallets WHERE user_id=? ORDER BY is_default DESC, id ASC",
                new String[]{String.valueOf(userId)});
    }

    public void updateWalletBalance(int walletId, long newBalance) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("balance", newBalance);
        db.update("wallets", cv, "id=?", new String[]{String.valueOf(walletId)});
        db.close();
    }

    public void updateWallet(int walletId, String name, String type, long balance, String icon, String color) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("type", type);
        cv.put("balance", balance);
        cv.put("icon", icon);
        cv.put("color", color);
        db.update("wallets", cv, "id=?", new String[]{String.valueOf(walletId)});
        db.close();
    }

    public void deleteWallet(int walletId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("wallets", "id=?", new String[]{String.valueOf(walletId)});
        db.close();
    }

    public void setDefaultWallet(long userId, int walletId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv0 = new ContentValues();
        cv0.put("is_default", 0);
        db.update("wallets", cv0, "user_id=?", new String[]{String.valueOf(userId)});
        ContentValues cv = new ContentValues();
        cv.put("is_default", 1);
        db.update("wallets", cv, "id=?", new String[]{String.valueOf(walletId)});
        db.close();
    }

    /** Chuyển tiền giữa các ví: trừ fromWallet, cộng toWallet */
    public boolean transferBetweenWallets(int fromWalletId, int toWalletId, long amount) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.beginTransaction();
            // Lấy số dư ví nguồn
            Cursor c = db.rawQuery("SELECT balance FROM wallets WHERE id=?",
                    new String[]{String.valueOf(fromWalletId)});
            if (!c.moveToFirst()) { c.close(); return false; }
            long fromBalance = c.getLong(0);
            c.close();
            if (fromBalance < amount) { db.endTransaction(); db.close(); return false; }

            // Trừ ví nguồn
            ContentValues cv1 = new ContentValues();
            cv1.put("balance", fromBalance - amount);
            db.update("wallets", cv1, "id=?", new String[]{String.valueOf(fromWalletId)});

            // Cộng ví đích
            Cursor c2 = db.rawQuery("SELECT balance FROM wallets WHERE id=?",
                    new String[]{String.valueOf(toWalletId)});
            long toBalance = 0;
            if (c2.moveToFirst()) toBalance = c2.getLong(0);
            c2.close();
            ContentValues cv2 = new ContentValues();
            cv2.put("balance", toBalance + amount);
            db.update("wallets", cv2, "id=?", new String[]{String.valueOf(toWalletId)});

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public long getTotalWalletBalance(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(balance),0) FROM wallets WHERE user_id=?",
                new String[]{String.valueOf(userId)});
        long total = 0;
        if (c.moveToFirst()) total = c.getLong(0);
        c.close();
        db.close();
        return total;
    }

    public void setupDefaultWallet(long userId, long initialBalance) {
        addWallet(userId, "Ví tiền mặt", "cash", initialBalance, "💵", "#00FFC6", true);
    }

    // =====================================================
    // =         AI ANALYTICS & INSIGHTS                  =
    // =====================================================

    /** Lấy chi tiêu theo danh mục cho 2 tuần gần nhất vs 2 tuần trước đó - phát hiện thói quen bất thường */
    public Cursor getCategorySpendingComparison(long userId, String startDate1, String endDate1,
                                                 String startDate2, String endDate2) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT c1.cat, c1.total1, COALESCE(c2.total2,0) as total2 FROM " +
                        "(SELECT category_name as cat, SUM(amount) as total1 FROM transactions " +
                        " WHERE user_id=? AND type='expense' AND date>=? AND date<=? GROUP BY category_name) c1 " +
                        "LEFT JOIN " +
                        "(SELECT category_name as cat, SUM(amount) as total2 FROM transactions " +
                        " WHERE user_id=? AND type='expense' AND date>=? AND date<=? GROUP BY category_name) c2 " +
                        "ON c1.cat = c2.cat " +
                        "ORDER BY c1.total1 DESC",
                new String[]{String.valueOf(userId), startDate1, endDate1,
                        String.valueOf(userId), startDate2, endDate2});
    }

    /** Số tiền chi mỗi ngày trong tháng - dùng cho heatmap */
    public Cursor getDailySpendingInMonth(long userId, int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        String monthStr = String.format("%04d-%02d", year, month) + "%";
        return db.rawQuery(
                "SELECT date, SUM(amount) as total FROM transactions " +
                        "WHERE user_id=? AND type='expense' AND date LIKE ? " +
                        "GROUP BY date ORDER BY date ASC",
                new String[]{String.valueOf(userId), monthStr});
    }

    /** Lấy thu/chi 12 tháng gần nhất - cho line chart */
    public Cursor getMonthlyTrendLast12(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT strftime('%Y-%m', date) as month, type, SUM(amount) as total " +
                        "FROM transactions WHERE user_id=? " +
                        "AND date >= date('now', '-12 months') " +
                        "GROUP BY month, type ORDER BY month ASC",
                new String[]{String.valueOf(userId)});
    }

    /** Dự báo chi tiêu cuối tháng dựa trên tốc độ hiện tại */
    public long forecastMonthEndExpense(long userId, int month, int year) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int todayDay = cal.get(java.util.Calendar.DAY_OF_MONTH);
        int daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);

        long spent = getTotalAmountByMonth(userId, "expense", month, year);
        if (todayDay == 0) return spent;
        return (spent / todayDay) * daysInMonth;
    }

    /** Tính financial score 0-100:
     * - 40pts: income > expense (tỉ lệ tiết kiệm)
     * - 30pts: không vượt budget
     * - 20pts: chi tiêu đều đặn (không bột phát)
     * - 10pts: có giao dịch định kỳ được theo dõi
     */
    public int calculateFinancialScore(long userId, int month, int year) {
        int score = 0;

        long income  = getTotalAmountByMonth(userId, "income", month, year);
        long expense = getTotalAmountByMonth(userId, "expense", month, year);

        // 1. Saving ratio (40pts)
        if (income > 0) {
            double savingRatio = (double)(income - expense) / income;
            if (savingRatio >= 0.3)       score += 40;
            else if (savingRatio >= 0.1)  score += 25;
            else if (savingRatio >= 0)    score += 10;
        }

        // 2. Budget compliance (30pts)
        SQLiteDatabase db = getReadableDatabase();
        Cursor budgetCursor = getBudgets(userId, month, year);
        int totalBudgets = 0, goodBudgets = 0;
        if (budgetCursor != null) {
            while (budgetCursor.moveToNext()) {
                long budgetAmt = budgetCursor.getLong(2);
                long spent     = budgetCursor.getLong(3);
                totalBudgets++;
                if (spent <= budgetAmt) goodBudgets++;
            }
            budgetCursor.close();
        }
        if (totalBudgets > 0) {
            score += (int)(30.0 * goodBudgets / totalBudgets);
        } else {
            score += 15; // neutral nếu chưa thiết lập budget
        }

        // 3. Consistency (20pts) - có giao dịch trong nhiều ngày khác nhau
        Cursor dayCursor = getDailySpendingInMonth(userId, month, year);
        int activeDays = 0;
        if (dayCursor != null) { activeDays = dayCursor.getCount(); dayCursor.close(); }
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
        double consistency = daysInMonth > 0 ? (double) activeDays / daysInMonth : 0;
        if (consistency >= 0.6) score += 20;
        else if (consistency >= 0.3) score += 12;
        else score += 5;

        // 4. Has recurring tracking (10pts)
        Cursor recCursor = db.rawQuery(
                "SELECT COUNT(*) FROM recurring WHERE user_id=? AND is_active=1",
                new String[]{String.valueOf(userId)});
        if (recCursor != null) {
            if (recCursor.moveToFirst() && recCursor.getInt(0) > 0) {
                score += 10;
            }
            recCursor.close();
        }

        db.close();
        return Math.min(score, 100);
    }

    /** Lấy top categories chi nhiều nhất tháng này */
    public Cursor getTopExpenseCategories(long userId, int month, int year, int limit) {
        SQLiteDatabase db = getReadableDatabase();
        String monthStr = String.format("%04d-%02d", year, month) + "%";
        return db.rawQuery(
                "SELECT category_name, SUM(amount) as total FROM transactions " +
                        "WHERE user_id=? AND type='expense' AND date LIKE ? " +
                        "GROUP BY category_name ORDER BY total DESC LIMIT ?",
                new String[]{String.valueOf(userId), monthStr, String.valueOf(limit)});
    }

    /** Đếm số ngày kể từ lần cuối dùng app (last transaction) */
    public int getDaysSinceLastTransaction(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT date FROM transactions WHERE user_id=? ORDER BY date DESC, id DESC LIMIT 1",
                new String[]{String.valueOf(userId)});
        if (c == null || !c.moveToFirst()) { if(c!=null) c.close(); db.close(); return 999; }
        String lastDate = c.getString(0);
        c.close();
        db.close();
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date last = sdf.parse(lastDate);
            java.util.Date now  = new java.util.Date();
            long diff = now.getTime() - last.getTime();
            return (int)(diff / (1000 * 60 * 60 * 24));
        } catch (Exception e) { return 0; }
    }

    public void resetUserData(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String uid = String.valueOf(userId);
        
        try {
            db.delete("transactions", "user_id=?", new String[]{uid});
            db.delete("budgets", "user_id=?", new String[]{uid});
            db.delete("recurring", "user_id=?", new String[]{uid});
            db.delete("savings_goals", "user_id=?", new String[]{uid});
            db.delete("bill_reminders", "user_id=?", new String[]{uid});
            db.delete("wallets", "user_id=?", new String[]{uid});
            
            // Tạo lại 1 ví tiền mặt
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("name", "Tiền mặt");
            cv.put("balance", 0);
            cv.put("type", "cash");
            cv.put("icon", "💵");
            cv.put("color", "#FF9500");
            cv.put("is_default", 1);
            db.insert("wallets", null, cv);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
    }
}