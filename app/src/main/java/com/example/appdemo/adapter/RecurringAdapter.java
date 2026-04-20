package com.example.appdemo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.RecurringTransaction;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

public class RecurringAdapter extends RecyclerView.Adapter<RecurringAdapter.ViewHolder> {

    public interface OnDeleteListener { void onDelete(RecurringTransaction r); }
    public interface OnToggleListener { void onToggle(RecurringTransaction r, boolean active); }

    Context context;
    List<RecurringTransaction> list;
    OnDeleteListener deleteListener;
    OnToggleListener toggleListener;
    String todayDate;

    public RecurringAdapter(Context context, List<RecurringTransaction> list, String todayDate,
                            OnDeleteListener deleteListener, OnToggleListener toggleListener) {
        this.context = context;
        this.list = list;
        this.todayDate = todayDate;
        this.deleteListener = deleteListener;
        this.toggleListener = toggleListener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recurring, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecurringTransaction r = list.get(position);

        holder.txtCategory.setText(r.categoryName);

        // Số tiền với màu theo loại
        String amountText = ("income".equals(r.type) ? "+ " : "- ") + FormatUtils.formatMoney(r.amount);
        holder.txtAmount.setText(amountText);
        holder.txtAmount.setTextColor("income".equals(r.type) ? 0xFF00FFC6 : 0xFFFF6B6B);

        // Tần suất + ngày
        String freqIcon;
        switch (r.frequency) {
            case "weekly": freqIcon = "📅"; break;
            case "yearly": freqIcon = "🗓"; break;
            default:       freqIcon = "🔁"; break;
        }
        holder.txtDay.setText(freqIcon + " " + r.getFrequencyLabel()
                + (!"weekly".equals(r.frequency) ? " • Ngày " + r.dayOfMonth : ""));

        // Chip tần suất
        if (holder.txtFreqBadge != null) {
            holder.txtFreqBadge.setText(r.getFrequencyLabel());
            int badgeColor;
            switch (r.frequency) {
                case "weekly": badgeColor = 0xFF4A90E2; break;
                case "yearly": badgeColor = 0xFF7F5AF0; break;
                default:       badgeColor = 0xFF00B894; break;
            }
            holder.txtFreqBadge.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(badgeColor));
        }

        // Countdown đến lần tiếp theo
        int daysLeft = r.getDaysUntilNext(todayDate);
        if (holder.txtCountdown != null) {
            if (daysLeft <= 0) {
                holder.txtCountdown.setText("⚡ Hôm nay");
                holder.txtCountdown.setTextColor(0xFFFF6B6B);
            } else if (daysLeft <= 3) {
                holder.txtCountdown.setText("⚠ Còn " + daysLeft + " ngày");
                holder.txtCountdown.setTextColor(0xFFFFD93D);
            } else {
                holder.txtCountdown.setText("📆 Còn " + daysLeft + " ngày");
                holder.txtCountdown.setTextColor(0xFF00FFC6);
            }
        }

        // Ngày kế tiếp
        holder.txtNextDate.setText("Lần tới: " + r.nextDate);

        // Ghi chú
        if (r.note != null && !r.note.isEmpty()) {
            holder.txtNote.setVisibility(View.VISIBLE);
            holder.txtNote.setText("📝 " + r.note);
        } else {
            holder.txtNote.setVisibility(View.GONE);
        }

        // Trạng thái hoạt động
        if (holder.txtStatus != null) {
            if (r.isActive) {
                holder.txtStatus.setText("● Hoạt động");
                holder.txtStatus.setTextColor(0xFF00FFC6);
            } else {
                holder.txtStatus.setText("● Tạm dừng");
                holder.txtStatus.setTextColor(0xFF888888);
            }
        }

        // Switch toggle - tạm thời remove listener để tránh trigger khi bind
        holder.switchActive.setOnCheckedChangeListener(null);
        holder.switchActive.setChecked(r.isActive);
        holder.switchActive.setOnCheckedChangeListener((btn, checked) -> {
            if (toggleListener != null) toggleListener.onToggle(r, checked);
        });

        holder.btnDelete.setOnClickListener(vv -> {
            if (deleteListener != null) deleteListener.onDelete(r);
        });
    }

    @Override public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategory, txtAmount, txtDay, txtNextDate, txtNote, btnDelete;
        TextView txtFreqBadge, txtCountdown, txtStatus;
        Switch switchActive;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategory  = itemView.findViewById(R.id.txtRecurringCategory);
            txtAmount    = itemView.findViewById(R.id.txtRecurringAmount);
            txtDay       = itemView.findViewById(R.id.txtRecurringDay);
            txtNextDate  = itemView.findViewById(R.id.txtRecurringNextDate);
            txtNote      = itemView.findViewById(R.id.txtRecurringNote);
            btnDelete    = itemView.findViewById(R.id.btnDeleteRecurring);
            switchActive = itemView.findViewById(R.id.switchRecurringActive);
            txtFreqBadge = itemView.findViewById(R.id.txtRecurringFreqBadge);
            txtCountdown = itemView.findViewById(R.id.txtRecurringCountdown);
            txtStatus    = itemView.findViewById(R.id.txtRecurringStatus);
        }
    }
}
