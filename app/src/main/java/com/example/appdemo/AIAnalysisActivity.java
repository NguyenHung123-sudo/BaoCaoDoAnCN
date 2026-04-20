package com.example.appdemo;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appdemo.database.DBHelper;
import com.example.appdemo.utils.FormatUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AIAnalysisActivity extends AppCompatActivity {

    DBHelper dbHelper;
    long userId;

    TextView txtScore, txtScoreLabel, txtTotalSaving;
    TextView txtForecast, txtTopCategory;
    LinearLayout layoutInsights, layoutAnomalies;
    ProgressBar progressScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_analysis);

        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);
        if (userId == -1) { finish(); return; }

        dbHelper = new DBHelper(this);

        txtScore       = findViewById(R.id.txtFinancialScore);
        txtScoreLabel  = findViewById(R.id.txtScoreLabel);
        progressScore  = findViewById(R.id.progressScore);
        txtTotalSaving = findViewById(R.id.txtTotalSaving);
        txtForecast    = findViewById(R.id.txtForecast);
        txtTopCategory = findViewById(R.id.txtTopCategory);
        layoutInsights = findViewById(R.id.layoutInsights);
        layoutAnomalies= findViewById(R.id.layoutAnomalies);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadAnalysis();
    }

    private void loadAnalysis() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year  = cal.get(Calendar.YEAR);

        // ===== 1. Financial Score =====
        int score = dbHelper.calculateFinancialScore(userId, month, year);
        txtScore.setText(String.valueOf(score));
        progressScore.setProgress(score);
        String scoreLabel;
        int scoreColor;
        if (score >= 80)     { scoreLabel = "Xuất sắc 🏆";     scoreColor = 0xFF00FFC6; }
        else if (score >= 60){ scoreLabel = "Tốt 👍";           scoreColor = 0xFF4CAF50; }
        else if (score >= 40){ scoreLabel = "Trung bình ⚠️";    scoreColor = 0xFFFFB300; }
        else                 { scoreLabel = "Cần cải thiện 🔴"; scoreColor = 0xFFFF5252; }
        txtScoreLabel.setText(scoreLabel);
        txtScore.setTextColor(scoreColor);

        // ===== 2. Saving ratio this month =====
        long income  = dbHelper.getTotalAmountByMonth(userId, "income", month, year);
        long expense = dbHelper.getTotalAmountByMonth(userId, "expense", month, year);
        long saving  = income - expense;
        txtTotalSaving.setText(FormatUtils.formatMoney(saving));
        txtTotalSaving.setTextColor(saving >= 0 ? 0xFF00FFC6 : 0xFFFF5252);

        // ===== 3. Forecast end of month =====
        long forecast = dbHelper.forecastMonthEndExpense(userId, month, year);
        long balance = income - forecast;
        SimpleDateFormat sdf = new SimpleDateFormat("MM/yyyy", Locale.getDefault());
        String balanceStr = FormatUtils.formatMoney(Math.abs(balance));
        if (balance >= 0) {
            txtForecast.setText("📈 Cuối tháng " + sdf.format(new Date()) +
                    " bạn dự kiến còn dư: +\n" + balanceStr);
            txtForecast.setTextColor(0xFF00FFC6);
        } else {
            txtForecast.setText("⚠️ Với đà hiện tại, cuối tháng bạn có thể âm:\n-" + balanceStr);
            txtForecast.setTextColor(0xFFFF6B6B);
        }

        // ===== 4. Top expense category =====
        Cursor topCat = dbHelper.getTopExpenseCategories(userId, month, year, 1);
        if (topCat != null) {
            if (topCat.moveToFirst()) {
                String catName = topCat.getString(0);
                long catTotal  = topCat.getLong(1);
                long catPercent = income > 0 ? (catTotal * 100 / income) : 0;
                txtTopCategory.setText("🏆 " + catName + ": " + FormatUtils.formatMoney(catTotal) +
                        " (" + catPercent + "% thu nhập)");
            } else {
                txtTopCategory.setText("Chưa có dữ liệu chi tiêu tháng này");
            }
            topCat.close();
        } else {
            txtTopCategory.setText("Chưa có dữ liệu chi tiêu tháng này");
        }

        // ===== 5. AI Insights & Suggestions =====
        buildInsights(income, expense, saving, month, year);

        // ===== 6. Spending Anomaly Detection =====
        buildAnomalyDetection(month, year);
    }

    private void buildInsights(long income, long expense, long saving, int month, int year) {
        layoutInsights.removeAllViews();
        List<String> insights = new ArrayList<>();

        // Saving rate
        if (income > 0) {
            double rate = (double) saving / income * 100;
            if (rate >= 30) {
                insights.add("💎 Tuyệt vời! Bạn tiết kiệm được " + String.format("%.0f%%", rate) +
                        " thu nhập. Hãy duy trì thói quen này!");
            } else if (rate >= 0) {
                insights.add("💡 Bạn tiết kiệm " + String.format("%.0f%%", rate) +
                        " thu nhập. Mục tiêu lý tưởng là 30%.");
            } else {
                insights.add("🚨 Chi tiêu vượt thu nhập " + FormatUtils.formatMoney(Math.abs(saving)) +
                        ". Cần xem xét ngay!");
            }
        }

        // Top 3 categories suggestion
        Cursor top3 = dbHelper.getTopExpenseCategories(userId, month, year, 3);
        if (top3 != null) {
            int pos = 0;
            while (top3.moveToNext() && pos < 3) {
                String cat = top3.getString(0);
                long total = top3.getLong(1);
                long cut20 = total / 5;
                insights.add("✂️ Cắt 20% chi tiêu \"" + cat + "\" → tiết kiệm thêm " +
                        FormatUtils.formatMoney(cut20) + "/tháng");
                pos++;
            }
            top3.close();
        }

        // Days since last transaction
        int daysSince = dbHelper.getDaysSinceLastTransaction(userId);
        if (daysSince >= 2) {
            insights.add("📝 Bạn chưa ghi giao dịch " + daysSince + " ngày. Đừng quên cập nhật chi tiêu!");
        }

        for (String insight : insights) {
            addInsightCard(layoutInsights, insight);
        }

        if (insights.isEmpty()) {
            addInsightCard(layoutInsights, "📊 Hãy thêm giao dịch để nhận gợi ý cá nhân hóa!");
        }
    }

    private void buildAnomalyDetection(int month, int year) {
        layoutAnomalies.removeAllViews();

        // So sánh 2 tuần này vs 2 tuần trước
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        String endDate1 = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -14);
        String startDate1 = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -1);
        String endDate2 = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_YEAR, -14);
        String startDate2 = sdf.format(cal.getTime());

        Cursor comp = dbHelper.getCategorySpendingComparison(userId, startDate1, endDate1,
                startDate2, endDate2);
        boolean foundAnomaly = false;
        if (comp != null) {
            while (comp.moveToNext()) {
                String cat    = comp.getString(0);
                long  current = comp.getLong(1);
                long  prev    = comp.getLong(2);

                if (prev > 0 && current > prev) {
                    double changePercent = (double)(current - prev) / prev * 100;
                    if (changePercent >= 50) {
                        String msg = "📈 " + cat + " tăng " + String.format("%.0f%%", changePercent) +
                                " so với 2 tuần trước\n" +
                                "Hiện: " + FormatUtils.formatMoney(current) +
                                " | Trước: " + FormatUtils.formatMoney(prev);
                        addAnomalyCard(msg, changePercent >= 100);
                        foundAnomaly = true;
                    }
                }
            }
            comp.close();
        }

        if (!foundAnomaly) {
            addInsightCard(layoutAnomalies, "✅ Không phát hiện chi tiêu bất thường trong 2 tuần qua.");
        }
    }

    private void addInsightCard(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFE0E0FF);
        tv.setTextSize(13.5f);
        tv.setBackgroundColor(0x1A7F5AF0);
        tv.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dpToPx(8));
        tv.setLayoutParams(lp);
        tv.setBackgroundResource(R.drawable.bg_insight_card);
        parent.addView(tv);
    }

    private void addAnomalyCard(String text, boolean isHighAlert) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(13f);
        tv.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dpToPx(8));
        tv.setLayoutParams(lp);
        tv.setBackgroundColor(isHighAlert ? 0x33FF3B30 : 0x33FF9500);
        layoutAnomalies.addView(tv);
    }

    private int dpToPx(int dp) {
        return (int)(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
