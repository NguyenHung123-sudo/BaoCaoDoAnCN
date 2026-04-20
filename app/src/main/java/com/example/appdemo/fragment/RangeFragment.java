package com.example.appdemo.fragment;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.*;
import android.widget.TextView;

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

public class RangeFragment extends Fragment {

    PieChart pieChart;
    TextView txtRange, txtEmpty;
    RecyclerView rcvCategory;

    long startDate = 0;
    long endDate = 0;

    public RangeFragment(){}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_range, container, false);

        pieChart = view.findViewById(R.id.pieChart);
        txtRange = view.findViewById(R.id.txtRange);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        rcvCategory = view.findViewById(R.id.rcvCategory);

        rcvCategory.setLayoutManager(new LinearLayoutManager(getContext()));

        txtRange.setOnClickListener(v -> openDateRange());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if(startDate != 0 && endDate != 0){
            loadChart();
        }
    }

    private void openDateRange(){

        MaterialDatePicker<Pair<Long, Long>> picker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Chọn khoảng thời gian")
                        .build();

        picker.show(getParentFragmentManager(),"range");

        picker.addOnPositiveButtonClickListener(selection -> {

            if(selection!=null){

                startDate = selection.first;
                endDate = selection.second;

                SimpleDateFormat sdf =
                        new SimpleDateFormat("dd/MM/yyyy");

                txtRange.setText(
                        sdf.format(new Date(startDate))
                                + " - " +
                                sdf.format(new Date(endDate))
                );

                loadChart();
            }
        });
    }

    private void loadChart(){

        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);

        boolean showExpense = pref.getBoolean("show_expense", true);
        String filterType = showExpense ? "expense" : "income";

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        ArrayList<Integer> moneys = new ArrayList<>();
        int total = 0;

        if (userId != -1 && startDate != 0 && endDate != 0) {
            
            // Format startDate và endDate từ long sang yyyy-MM-dd
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String startStr = sdf.format(new Date(startDate));
            String endStr = sdf.format(new Date(endDate));

            com.example.appdemo.database.DBHelper dbHelper = new com.example.appdemo.database.DBHelper(getContext());
            android.database.Cursor cursor = dbHelper.getTransactionsByDateRange(userId, filterType, startStr, endStr);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String cateName = cursor.getString(0);
                    int money = cursor.getInt(1);

                    entries.add(new PieEntry(money, cateName));
                    names.add(cateName);
                    moneys.add(money);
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

        CategoryAdapter adapter =
                new CategoryAdapter(names,moneys,total);

        rcvCategory.setAdapter(adapter);
    }
}