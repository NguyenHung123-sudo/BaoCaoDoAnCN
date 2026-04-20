package com.example.appdemo.fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.AIAnalysisActivity;
import com.example.appdemo.BudgetActivity;
import com.example.appdemo.R;
import com.example.appdemo.WalletActivity;
import com.example.appdemo.adapter.BudgetOverviewAdapter;
import com.example.appdemo.adapter.TransactionAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.Budget;
import com.example.appdemo.model.Transaction;
import com.example.appdemo.utils.FormatUtils;
import com.example.appdemo.utils.NotificationHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    TextView txtMonthExpense, txtMonthIncome;
    TextView txtGoToBudget, txtGoToHistory;
    TextView txtNoBudget, txtNoTransaction;
    TextView txtWalletTotalHome;
    LinearLayout cardBudgetAlert, cardWalletTotal;
    LinearLayout btnQuickAI, btnQuickWallet;
    RecyclerView rcvBudgetOverview, rcvRecentTransactions, rcvBudgetAlerts;

    DBHelper dbHelper;
    List<Budget> budgetList = new ArrayList<>();
    List<Transaction> transactionList = new ArrayList<>();

    BudgetOverviewAdapter budgetAdapter;
    TransactionAdapter transactionAdapter;

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        txtMonthExpense    = view.findViewById(R.id.txtMonthExpense);
        txtMonthIncome     = view.findViewById(R.id.txtMonthIncome);
        txtGoToBudget      = view.findViewById(R.id.txtGoToBudget);
        txtGoToHistory     = view.findViewById(R.id.txtGoToHistory);
        txtNoBudget        = view.findViewById(R.id.txtNoBudget);
        txtNoTransaction   = view.findViewById(R.id.txtNoTransaction);
        txtWalletTotalHome = view.findViewById(R.id.txtWalletTotalHome);
        cardBudgetAlert    = view.findViewById(R.id.cardBudgetAlert);
        cardWalletTotal    = view.findViewById(R.id.cardWalletTotal);
        btnQuickAI         = view.findViewById(R.id.btnQuickAI);
        btnQuickWallet     = view.findViewById(R.id.btnQuickWallet);
        rcvBudgetOverview      = view.findViewById(R.id.rcvBudgetOverview);
        rcvRecentTransactions  = view.findViewById(R.id.rcvRecentTransactions);
        rcvBudgetAlerts        = view.findViewById(R.id.rcvBudgetAlerts);

        dbHelper = new DBHelper(getContext());

        rcvBudgetOverview.setLayoutManager(new LinearLayoutManager(getContext()));
        budgetAdapter = new BudgetOverviewAdapter(getContext(), budgetList);
        rcvBudgetOverview.setAdapter(budgetAdapter);

        rcvRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionAdapter = new TransactionAdapter(getContext(), transactionList, null);
        rcvRecentTransactions.setAdapter(transactionAdapter);

        txtGoToBudget.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BudgetActivity.class);
            startActivity(intent);
        });

        txtGoToHistory.setOnClickListener(v -> {
            if (getActivity() instanceof com.example.appdemo.MainActivity) {
                ((com.example.appdemo.MainActivity) getActivity()).switchToChartsTab();
            }
        });

        if (cardWalletTotal != null) {
            cardWalletTotal.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), WalletActivity.class)));
        }
        if (btnQuickAI != null) {
            btnQuickAI.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), AIAnalysisActivity.class)));
        }
        if (btnQuickWallet != null) {
            btnQuickWallet.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), WalletActivity.class)));
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year  = cal.get(Calendar.YEAR);

        // Tổng thu/chi tháng này
        long monthExpense = dbHelper.getTotalAmountByMonth(userId, "expense", month, year);
        long monthIncome  = dbHelper.getTotalAmountByMonth(userId, "income",  month, year);
        txtMonthExpense.setText(FormatUtils.formatMoney(monthExpense));
        txtMonthIncome.setText(FormatUtils.formatMoney(monthIncome));

        // Tổng tài sản các ví
        if (txtWalletTotalHome != null) {
            long walletTotal = dbHelper.getTotalWalletBalance(userId);
            txtWalletTotalHome.setText(FormatUtils.formatMoney(walletTotal));
        }

        // Budget overview
        budgetList.clear();
        Cursor budgetCursor = dbHelper.getBudgets(userId, month, year);
        if (budgetCursor != null) {
            while (budgetCursor.moveToNext()) {
                int id = budgetCursor.getInt(0);
                String catName = budgetCursor.getString(1);
                long budgetAmt = budgetCursor.getLong(2);
                long spent     = budgetCursor.getLong(3);

                Budget b = new Budget(id, userId, catName, budgetAmt, month, year);
                b.spentAmount = spent;
                budgetList.add(b);
            }
            budgetCursor.close();
        }
        if (budgetList.isEmpty()) {
            txtNoBudget.setVisibility(View.VISIBLE);
            rcvBudgetOverview.setVisibility(View.GONE);
        } else {
            txtNoBudget.setVisibility(View.GONE);
            rcvBudgetOverview.setVisibility(View.VISIBLE);
        }
        budgetAdapter.notifyDataSetChanged();

        // =============================================
        // KIỂM TRA CẢNH BÁO NGÂN SÁCH - PHẦN MỚI
        // =============================================
        checkBudgetAlerts(userId, month, year);

        // 5 giao dịch gần nhất
        transactionList.clear();
        Cursor cursor = dbHelper.getRecentTransactions(userId, 5);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id     = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String cat = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                int amount = cursor.getInt(cursor.getColumnIndexOrThrow("amount"));
                String date= cursor.getString(cursor.getColumnIndexOrThrow("date"));
                String type= cursor.getString(cursor.getColumnIndexOrThrow("type"));
                int noteCol = cursor.getColumnIndex("note");
                String note = (noteCol >= 0 && !cursor.isNull(noteCol)) ? cursor.getString(noteCol) : "";

                transactionList.add(new Transaction(id, userId, cat, amount, date, type, note));
            }
            cursor.close();
        }
        if (transactionList.isEmpty()) {
            txtNoTransaction.setVisibility(View.VISIBLE);
            rcvRecentTransactions.setVisibility(View.GONE);
        } else {
            txtNoTransaction.setVisibility(View.GONE);
            rcvRecentTransactions.setVisibility(View.VISIBLE);
        }
        transactionAdapter.notifyDataSetChanged();

        // Cập nhật lại header balance của MainActivity
        if (getActivity() instanceof com.example.appdemo.MainActivity) {
            ((com.example.appdemo.MainActivity) getActivity()).updateHeaderBalance();
        }
    }

    /**
     * Kiểm tra tất cả danh mục có budget thiết lập và hiển thị cảnh báo nếu vượt/gần ngưỡng.
     * Đồng thời gửi notification cho các danh mục vượt.
     */
    private void checkBudgetAlerts(long userId, int month, int year) {
        if (cardBudgetAlert == null || rcvBudgetAlerts == null) return;

        List<String> alertMessages = new ArrayList<>();

        // Duyệt qua danh sách budget để kiểm tra % đã dùng
        for (Budget b : budgetList) {
            if (b.budgetAmount <= 0) continue;
            int percent = (int)((b.spentAmount * 100) / b.budgetAmount);

            if (percent >= 100) {
                long overAmount = b.spentAmount - b.budgetAmount;
                alertMessages.add("🚨 " + b.categoryName + ": Vượt " + FormatUtils.formatMoney(overAmount)
                        + " (" + percent + "%)");
                // Gửi notification hệ thống
                NotificationHelper.sendBudgetAlert(getContext(), b.categoryName, percent);
            } else if (percent >= 80) {
                long leftAmount = b.budgetAmount - b.spentAmount;
                alertMessages.add("⚠️ " + b.categoryName + ": Còn " + FormatUtils.formatMoney(leftAmount)
                        + " (" + percent + "% đã dùng)");
                if (percent >= 90) {
                    NotificationHelper.sendBudgetAlert(getContext(), b.categoryName, percent);
                }
            }
        }

        if (!alertMessages.isEmpty()) {
            cardBudgetAlert.setVisibility(View.VISIBLE);

            // Hiển thị inline alerts trong LinearLayout dạng text
            if (rcvBudgetAlerts != null) {
                // Dùng adapter đơn giản để hiển thị danh sách cảnh báo
                rcvBudgetAlerts.setLayoutManager(new LinearLayoutManager(getContext()));
                rcvBudgetAlerts.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                        TextView tv = new TextView(getContext());
                        tv.setTextColor(0xFFFFFFFF);
                        tv.setTextSize(12);
                        tv.setPadding(40, 8, 16, 8);
                        tv.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x33FF3B30));
                        tv.setLayoutParams(new RecyclerView.LayoutParams(
                                RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                        return new RecyclerView.ViewHolder(tv) {};
                    }
                    @Override
                    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                        ((TextView) holder.itemView).setText(alertMessages.get(position));
                        // Màu đỏ cho vượt, vàng cho gần
                        if (alertMessages.get(position).startsWith("🚨")) {
                            ((TextView) holder.itemView).setBackgroundColor(0x22FF3B30);
                        } else {
                            ((TextView) holder.itemView).setBackgroundColor(0x22FF9500);
                        }
                    }
                    @Override public int getItemCount() { return alertMessages.size(); }
                });
            }
        } else {
            cardBudgetAlert.setVisibility(View.GONE);
        }
    }
}
