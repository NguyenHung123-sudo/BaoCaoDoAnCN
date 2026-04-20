package com.example.appdemo.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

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
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class WeekFragment extends Fragment {

    PieChart pieChart;
    TextView txtWeek, txtEmpty;

    Calendar calendar;

    public WeekFragment(){}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_week, container, false);

        pieChart = view.findViewById(R.id.pieChart);
        txtWeek = view.findViewById(R.id.txtWeek);
        txtEmpty = view.findViewById(R.id.txtEmpty);

        calendar = Calendar.getInstance();

        loadChart();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadChart();
    }

    private void loadChart(){

        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);

        boolean showExpense = pref.getBoolean("show_expense", true);
        String filterType = showExpense ? "expense" : "income";

        ArrayList<PieEntry> entries = new ArrayList<>();
        int total = 0;

        if (userId != -1) {
            
            // Tính khoảng Date cho Tuần hiện tại
            Calendar c = (Calendar) calendar.clone();
            c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek());
            Date start = c.getTime();
            
            c.add(Calendar.DAY_OF_WEEK, 6);
            Date end = c.getTime();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String startDate = sdf.format(start);
            String endDate = sdf.format(end);

            com.example.appdemo.database.DBHelper dbHelper = new com.example.appdemo.database.DBHelper(getContext());
            android.database.Cursor cursor = dbHelper.getTransactionsByDateRange(userId, filterType, startDate, endDate);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String cateName = cursor.getString(0);
                    int money = cursor.getInt(1);

                    entries.add(new PieEntry(money, cateName));
                    total += money;
                }
                cursor.close();
            }
        }

        if (entries.isEmpty()) {
            pieChart.setVisibility(View.INVISIBLE);
            txtEmpty.setVisibility(View.VISIBLE);
            return;
        }

        txtEmpty.setVisibility(View.GONE);
        pieChart.setVisibility(View.VISIBLE);

        PieDataSet dataSet = new PieDataSet(entries,"");

        dataSet.setColors(
                Color.parseColor("#FF7043"),
                Color.parseColor("#29B6F6"),
                Color.parseColor("#66BB6A"),
                Color.parseColor("#AB47BC")
        );

        PieData pieData = new PieData(dataSet);
        pieData.setDrawValues(false);

        pieChart.setData(pieData);

        pieChart.setCenterText(total + " đ");
        pieChart.setCenterTextColor(Color.WHITE);
        pieChart.setCenterTextSize(22);
        pieChart.setCenterTextTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(android.graphics.Color.TRANSPARENT);

        Description desc = new Description();
        desc.setText("");
        pieChart.setDescription(desc);

        Legend legend = pieChart.getLegend();
        legend.setEnabled(false);

        pieChart.invalidate();
    }
}