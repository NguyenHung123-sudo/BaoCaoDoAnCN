package com.example.appdemo.adapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.appdemo.fragment.DayFragment;
import com.example.appdemo.fragment.WeekFragment;
import com.example.appdemo.fragment.MonthFragment;
import com.example.appdemo.fragment.YearFragment;
import com.example.appdemo.fragment.RangeFragment;
import com.example.appdemo.fragment.HistoryFragment;

public class TabAdapter extends FragmentStateAdapter {

    public TabAdapter(@NonNull AppCompatActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        switch (position) {

            case 0:
                return new DayFragment();

            case 1:
                return new WeekFragment();

            case 2:
                return new MonthFragment();

            case 3:
                return new YearFragment();

            case 4:
                return new RangeFragment();

            case 5:
                return new HistoryFragment();

            default:
                return new DayFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 6;
    }
}