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
import com.example.appdemo.model.SavingsGoal;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

public class SavingsGoalAdapter extends RecyclerView.Adapter<SavingsGoalAdapter.ViewHolder> {

    public interface OnDeleteListener { void onDelete(SavingsGoal goal); }

    Context context;
    List<SavingsGoal> list;
    OnDeleteListener listener;
    String todayDate;

    public SavingsGoalAdapter(Context context, List<SavingsGoal> list,
                              String todayDate, OnDeleteListener listener) {
        this.context = context;
        this.list = list;
        this.todayDate = todayDate;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_savings, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SavingsGoal goal = list.get(position);
        int percent = goal.getProgressPercent();

        // Tên mục tiêu
        String namePfx = percent >= 100 ? "✅ " : "🎯 ";
        holder.txtName.setText(namePfx + goal.name + (percent >= 100 ? " (Đạt!)" : ""));

        // Màu percent
        if (percent >= 100) {
            holder.txtPercent.setTextColor(0xFF00FFC6);
        } else if (percent >= 80) {
            holder.txtPercent.setTextColor(0xFFFFD93D);
        } else {
            holder.txtPercent.setTextColor(0xFF7F5AF0);
        }
        holder.txtPercent.setText(percent + "%");
        holder.progressBar.setProgress(percent);

        // Thông tin số tiền
        holder.txtTarget.setText("Mục tiêu: " + FormatUtils.formatMoney(goal.targetAmount));
        holder.txtCurrent.setText("Đã có: " + FormatUtils.formatMoney(goal.currentAmount));
        holder.txtRemaining.setText("Còn: " + FormatUtils.formatMoney(goal.getRemainingAmount()));

        // Deadline & monthly required
        if (goal.hasDeadline() && holder.txtDeadline != null) {
            holder.txtDeadline.setVisibility(View.VISIBLE);
            int months = goal.getMonthsRemaining(todayDate);
            if (months <= 0) {
                holder.txtDeadline.setText("⏰ Hạn chót: " + goal.deadlineDate + " (Đã quá hạn!)");
                holder.txtDeadline.setTextColor(0xFFFF6B6B);
            } else {
                holder.txtDeadline.setText("⏰ Hạn chót: " + goal.deadlineDate + " (còn " + months + " tháng)");
                holder.txtDeadline.setTextColor(months <= 2 ? 0xFFFFD93D : 0xFFAAFFFF);
            }
        } else if (holder.txtDeadline != null) {
            holder.txtDeadline.setVisibility(View.GONE);
        }

        long needPerMonth = goal.monthlyRequired > 0 ? goal.monthlyRequired : goal.calcMonthlyRequired(todayDate);
        if (needPerMonth > 0 && holder.txtMonthly != null) {
            holder.txtMonthly.setVisibility(View.VISIBLE);
            holder.txtMonthly.setText("💰 " + FormatUtils.formatMoney(needPerMonth) + "/tháng");
        } else if (holder.txtMonthly != null) {
            holder.txtMonthly.setVisibility(View.GONE);
        }

        // Pace warning
        if (holder.txtPaceWarning != null) {
            int paceWarn = goal.getPaceWarning(todayDate);
            if (paceWarn == 1) {
                holder.txtPaceWarning.setVisibility(View.VISIBLE);
                holder.txtPaceWarning.setText("⚠️ Tiến độ hơi chậm, cần tăng tốc tiết kiệm!");
                holder.txtPaceWarning.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(0xFFFF8C00));
            } else if (paceWarn == 2) {
                holder.txtPaceWarning.setVisibility(View.VISIBLE);
                holder.txtPaceWarning.setText("🚨 Trễ tiến độ nghiêm trọng! Khó đạt mục tiêu đúng hạn");
                holder.txtPaceWarning.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(0xFFCC0000));
            } else {
                holder.txtPaceWarning.setVisibility(View.GONE);
            }
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(goal);
        });
    }

    @Override public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtTarget, txtCurrent, txtRemaining, txtPercent, btnDelete;
        TextView txtDeadline, txtMonthly, txtPaceWarning;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName      = itemView.findViewById(R.id.txtGoalName);
            txtTarget    = itemView.findViewById(R.id.txtGoalTarget);
            txtCurrent   = itemView.findViewById(R.id.txtGoalCurrent);
            txtRemaining = itemView.findViewById(R.id.txtGoalRemaining);
            txtPercent   = itemView.findViewById(R.id.txtGoalPercent);
            progressBar  = itemView.findViewById(R.id.progressGoal);
            btnDelete    = itemView.findViewById(R.id.btnDeleteGoal);
            txtDeadline  = itemView.findViewById(R.id.txtGoalDeadline);
            txtMonthly   = itemView.findViewById(R.id.txtGoalMonthly);
            txtPaceWarning = itemView.findViewById(R.id.txtGoalPaceWarning);
        }
    }
}
