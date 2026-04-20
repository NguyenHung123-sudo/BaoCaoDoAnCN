package com.example.appdemo.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.appdemo.R;
import com.example.appdemo.adapter.TabAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.utils.FormatUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Wraps the existing ViewPager tab-based charts + history.
 * Also carries the Chi / Thu header switching logic.
 */
public class ChartsContainerFragment extends Fragment {

    TabLayout tabLayout;
    ViewPager2 viewPager;
    TextView txtChiPhi, txtThuNhap, txtTotalExpense, txtTotalIncome;
    LinearLayout tabExpense, tabIncome;

    boolean isExpense = true;
    String[] tabs = {"Ngày", "Tuần", "Tháng", "Năm", "Khoảng\nthời gian", "Lịch sử"};

    public ChartsContainerFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_charts_container, container, false);

        tabLayout        = view.findViewById(R.id.tabLayout);
        viewPager        = view.findViewById(R.id.viewPager);
        txtChiPhi        = view.findViewById(R.id.txtChiPhi);
        txtThuNhap       = view.findViewById(R.id.txtThuNhap);
        txtTotalExpense  = view.findViewById(R.id.txtTotalExpense);
        txtTotalIncome   = view.findViewById(R.id.txtTotalIncome);
        tabExpense       = view.findViewById(R.id.tabExpense);
        tabIncome        = view.findViewById(R.id.tabIncome);

        TabAdapter adapter = new TabAdapter((androidx.appcompat.app.AppCompatActivity) getActivity());
        viewPager.setAdapter(adapter);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabs[position])
        ).attach();

        setupHeaderTabs();
        loadSummary(view);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) loadSummary(getView());
        // Dùng post() để tránh gọi commitNow() khi FragmentManager đang thực thi transaction
        if (viewPager != null) {
            viewPager.post(() -> {
                if (viewPager.getAdapter() != null) {
                    viewPager.getAdapter().notifyDataSetChanged();
                }
            });
        }
    }

    private void loadSummary(View view) {
        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        DBHelper dbHelper = new DBHelper(getContext());
        long totalExpense = dbHelper.getTotalAmountByType(userId, "expense");
        long totalIncome  = dbHelper.getTotalAmountByType(userId, "income");

        txtTotalExpense.setText(FormatUtils.formatMoney(totalExpense));
        txtTotalIncome.setText(FormatUtils.formatMoney(totalIncome));

        // Update the parent activity balance header
        if (getActivity() instanceof com.example.appdemo.MainActivity) {
            ((com.example.appdemo.MainActivity) getActivity()).updateHeaderBalance();
        }
    }

    private void setupHeaderTabs() {
        setActiveTab(true);
        tabExpense.setOnClickListener(v -> {
            isExpense = true;
            setActiveTab(true);
            getActivity().getSharedPreferences("finance", 0)
                    .edit().putBoolean("show_expense", true).apply();
            if (viewPager.getAdapter() != null) viewPager.getAdapter().notifyDataSetChanged();
        });
        tabIncome.setOnClickListener(v -> {
            isExpense = false;
            setActiveTab(false);
            getActivity().getSharedPreferences("finance", 0)
                    .edit().putBoolean("show_expense", false).apply();
            if (viewPager.getAdapter() != null) viewPager.getAdapter().notifyDataSetChanged();
        });
    }

    private void setActiveTab(boolean expense) {
        if (expense) {
            txtChiPhi.setTextColor(Color.parseColor("#FF6B6B"));
            txtTotalExpense.setTextColor(Color.WHITE);
            tabExpense.setAlpha(1f);
            txtThuNhap.setTextColor(Color.parseColor("#AAAAAA"));
            txtTotalIncome.setTextColor(Color.parseColor("#AAAAAA"));
            tabIncome.setAlpha(0.6f);
        } else {
            txtThuNhap.setTextColor(Color.parseColor("#00FFC6"));
            txtTotalIncome.setTextColor(Color.WHITE);
            tabIncome.setAlpha(1f);
            txtChiPhi.setTextColor(Color.parseColor("#AAAAAA"));
            txtTotalExpense.setTextColor(Color.parseColor("#AAAAAA"));
            tabExpense.setAlpha(0.6f);
        }
    }
}
