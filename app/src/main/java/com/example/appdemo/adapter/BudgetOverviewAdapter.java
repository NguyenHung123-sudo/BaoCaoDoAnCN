package com.example.appdemo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.Budget;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

/**
 * Compact adapter used in HomeFragment budget overview card
 */
public class BudgetOverviewAdapter extends RecyclerView.Adapter<BudgetOverviewAdapter.ViewHolder> {

    private Context context;
    private List<Budget> list;

    public BudgetOverviewAdapter(Context context, List<Budget> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget_overview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Budget budget = list.get(position);
        int percent = budget.getProgressPercent();

        holder.txtCategory.setText(budget.categoryName);
        holder.txtPercent.setText(percent + "%");
        holder.progressBar.setProgress(percent);
        holder.txtSpent.setText("Đã dùng: " + FormatUtils.formatMoney(budget.spentAmount));
        holder.txtTotal.setText("/ " + FormatUtils.formatMoney(budget.budgetAmount));

        // Màu cảnh báo
        if (percent >= 100) {
            holder.txtPercent.setTextColor(0xFFFF6B6B);
        } else if (percent >= 80) {
            holder.txtPercent.setTextColor(0xFFFFD93D);
        } else {
            holder.txtPercent.setTextColor(0xAAFFFFFF);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategory, txtPercent, txtSpent, txtTotal;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategory  = itemView.findViewById(R.id.txtBudgetCategory);
            txtPercent   = itemView.findViewById(R.id.txtBudgetPercent);
            progressBar  = itemView.findViewById(R.id.progressBudget);
            txtSpent     = itemView.findViewById(R.id.txtBudgetSpent);
            txtTotal     = itemView.findViewById(R.id.txtBudgetTotal);
        }
    }
}
