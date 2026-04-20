package com.example.appdemo.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.example.appdemo.R;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.*;
import com.github.mikephil.charting.data.*;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MonthFragment extends Fragment {

    PieChart pieChart;
    TextView txtMonth, txtEmpty;
    RecyclerView rcvCategory;

    Calendar calendar;

    public MonthFragment(){}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_month, container, false);

        pieChart = view.findViewById(R.id.pieChart);
        txtMonth = view.findViewById(R.id.txtMonth);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        rcvCategory = view.findViewById(R.id.rcvCategory);

        rcvCategory.setLayoutManager(new LinearLayoutManager(getContext()));

        calendar = Calendar.getInstance();

        txtMonth.setText("Tháng " + (calendar.get(Calendar.MONTH)+1)
                + " " + calendar.get(Calendar.YEAR));

        txtMonth.setOnClickListener(v -> openMonthPicker());

        loadChart();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadChart();
    }

    private void openMonthPicker(){

        MaterialDatePicker<Long> picker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText("Chọn tháng")
                        .build();

        picker.show(getParentFragmentManager(),"month");

        picker.addOnPositiveButtonClickListener(selection -> {

            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selection);

            calendar.set(Calendar.MONTH,c.get(Calendar.MONTH));
            calendar.set(Calendar.YEAR,c.get(Calendar.YEAR));

            txtMonth.setText("Tháng " + (calendar.get(Calendar.MONTH)+1)
                    + " " + calendar.get(Calendar.YEAR));

            loadChart();
        });
    }

    private void loadChart(){

        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);

        boolean showExpense = pref.getBoolean("show_expense", true);
        String filterType = showExpense ? "expense" : "income";

        ArrayList<String> names = new ArrayList<>();
        ArrayList<Integer> moneys = new ArrayList<>();
        int total = 0;

        if (userId != -1) {
            
            // Tính ngày đầu và cuối của Tháng hiện tại (calendar)
            Calendar startCal = (Calendar) calendar.clone();
            startCal.set(Calendar.DAY_OF_MONTH, 1);
            Date start = startCal.getTime();

            Calendar endCal = (Calendar) calendar.clone();
            endCal.set(Calendar.DAY_OF_MONTH, endCal.getActualMaximum(Calendar.DAY_OF_MONTH));
            Date end = endCal.getTime();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String startDate = sdf.format(start);
            String endDate = sdf.format(end);

            com.example.appdemo.database.DBHelper dbHelper = new com.example.appdemo.database.DBHelper(getContext());
            android.database.Cursor cursor = dbHelper.getTransactionsByDateRange(userId, filterType, startDate, endDate);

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
            txtEmpty.setVisibility(View.VISIBLE);
            pieChart.setVisibility(View.INVISIBLE);
            return;
        }

        txtEmpty.setVisibility(View.GONE);
        pieChart.setVisibility(View.VISIBLE);

        ArrayList<PieEntry> entries = new ArrayList<>();

        for(int i=0;i<names.size();i++){
            entries.add(new PieEntry(moneys.get(i),names.get(i)));
        }

        PieDataSet set = new PieDataSet(entries,"");

        set.setColors(
                Color.parseColor("#FF7043"),
                Color.parseColor("#29B6F6"),
                Color.parseColor("#66BB6A"),
                Color.parseColor("#AB47BC")
        );

        PieData dataPie = new PieData(set);
        dataPie.setDrawValues(false);

        pieChart.setData(dataPie);
        pieChart.setCenterText(total+" đ");
        pieChart.setCenterTextColor(Color.WHITE);
        pieChart.setCenterTextSize(22);
        pieChart.setCenterTextTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        pieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(android.graphics.Color.TRANSPARENT);

        Description d = new Description();
        d.setText("");
        pieChart.setDescription(d);

        Legend l = pieChart.getLegend();
        l.setEnabled(false);

        pieChart.invalidate();

        CategoryAdapter adapter =
                new CategoryAdapter(names,moneys,total);

        rcvCategory.setAdapter(adapter);
    }
}