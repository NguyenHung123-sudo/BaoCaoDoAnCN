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

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(Budget budget);
    }

    private Context context;
    private List<Budget> list;
    private OnDeleteListener deleteListener;

    public BudgetAdapter(Context context, List<Budget> list, OnDeleteListener deleteListener) {
        this.context = context;
        this.list = list;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Budget budget = list.get(position);

        holder.txtCategory.setText(budget.categoryName);
        holder.txtAmount.setText(FormatUtils.formatMoney(budget.budgetAmount));
        holder.txtSpent.setText("Đã chi: " + FormatUtils.formatMoney(budget.spentAmount));

        int percent = budget.getProgressPercent();
        holder.txtPercent.setText(percent + "%");
        holder.progressBar.setProgress(percent);

        // Đổi màu nếu vượt 80%
        if (percent >= 100) {
            holder.txtPercent.setTextColor(0xFFFF6B6B);
            holder.txtAmount.setTextColor(0xFFFF6B6B);
        } else if (percent >= 80) {
            holder.txtPercent.setTextColor(0xFFFFD93D);
            holder.txtAmount.setTextColor(0xFFFFD93D);
        } else {
            holder.txtPercent.setTextColor(0xAAFFFFFF);
            holder.txtAmount.setTextColor(0xFF7F5AF0);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(budget);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategory, txtAmount, txtSpent, txtPercent, btnDelete;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategory  = itemView.findViewById(R.id.txtItemBudgetCategory);
            txtAmount    = itemView.findViewById(R.id.txtItemBudgetAmount);
            txtSpent     = itemView.findViewById(R.id.txtItemBudgetSpent);
            txtPercent   = itemView.findViewById(R.id.txtItemBudgetPercent);
            btnDelete    = itemView.findViewById(R.id.btnDeleteBudget);
            progressBar  = itemView.findViewById(R.id.progressItemBudget);
        }
    }
}
