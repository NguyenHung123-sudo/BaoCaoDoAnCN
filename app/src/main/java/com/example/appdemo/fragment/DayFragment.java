package com.example.appdemo.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.appdemo.R;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DayFragment extends Fragment {

    PieChart pieChart;
    TextView txtEmpty, txtDate;

    RecyclerView rcvCategory;

    public DayFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_day, container, false);

        pieChart = view.findViewById(R.id.pieChart);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        txtDate = view.findViewById(R.id.txtDate);

        rcvCategory = view.findViewById(R.id.rcvCategory);
        rcvCategory.setLayoutManager(new LinearLayoutManager(getContext()));

        showTodayDate();
        loadChart();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadChart();
    }

    private void showTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("d 'tháng' M, yyyy", Locale.getDefault());
        txtDate.setText(sdf.format(new Date()));
    }

    private void loadChart() {

        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);

        // ===== ĐỌC LOẠI ĐANG XEM: Chi phí hay Thu nhập =====
        boolean showExpense = pref.getBoolean("show_expense", true);
        String filterType = showExpense ? "expense" : "income";

        ArrayList<String> names = new ArrayList<>();
        ArrayList<Integer> moneys = new ArrayList<>();
        int total = 0;

        if (userId != -1) {
            
            // Ngày hiện tại
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = sdf.format(new Date());

            com.example.appdemo.database.DBHelper dbHelper = new com.example.appdemo.database.DBHelper(getContext());
            android.database.Cursor cursor = dbHelper.getTransactionsByDateRange(userId, filterType, today, today);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String cateName = cursor.getString(0);
                    int money = cursor.getInt(1);

                    names.add(cateName);
                    moneys.add(money);
                    total += money;
                }
                cursor.close();
            }
        }

        if (names.isEmpty()) {
            pieChart.setVisibility(View.INVISIBLE);
            rcvCategory.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
            // Đổi text theo loại đang xem
            txtEmpty.setText(showExpense
                    ? "Hôm nay\nkhông có\nchi phí nào"
                    : "Hôm nay\nkhông có\nthu nhập nào");
            return;
        }

        pieChart.setVisibility(View.VISIBLE);
        txtEmpty.setVisibility(View.GONE);
        rcvCategory.setVisibility(View.VISIBLE);

        // ===== TẠO PIE ENTRY =====
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            entries.add(new PieEntry(moneys.get(i), names.get(i)));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        ArrayList<Integer> colors = new ArrayList<>();
        if (showExpense) {
            // Chi tiêu: màu đỏ/cam
            colors.add(Color.parseColor("#FF7043"));
            colors.add(Color.parseColor("#FF6B6B"));
            colors.add(Color.parseColor("#FFA726"));
            colors.add(Color.parseColor("#AB47BC"));
            colors.add(Color.parseColor("#29B6F6"));
        } else {
            // Thu nhập: màu xanh/tươi
            colors.add(Color.parseColor("#00FFC6"));
            colors.add(Color.parseColor("#66BB6A"));
            colors.add(Color.parseColor("#26C6DA"));
            colors.add(Color.parseColor("#9CCC65"));
            colors.add(Color.parseColor("#42A5F5"));
        }

        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);

        PieData pieData = new PieData(dataSet);
        pieData.setDrawValues(false);

        pieChart.setData(pieData);
        pieChart.setUsePercentValues(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setHoleRadius(70f);
        pieChart.setTransparentCircleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(75f);
        pieChart.setCenterText(total + " đ");
        pieChart.setCenterTextSize(22);
        pieChart.setCenterTextTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pieChart.setCenterTextColor(Color.WHITE);

        Description desc = new Description();
        desc.setText("");
        pieChart.setDescription(desc);

        Legend legend = pieChart.getLegend();
        legend.setEnabled(false);

        pieChart.invalidate();

        // ===== RECYCLERVIEW =====
        CategoryAdapter adapter = new CategoryAdapter(names, moneys, total);
        rcvCategory.setAdapter(adapter);
    }
}