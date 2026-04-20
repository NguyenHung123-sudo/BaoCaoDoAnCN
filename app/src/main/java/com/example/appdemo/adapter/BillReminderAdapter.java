package com.example.appdemo.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.BillReminder;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

public class BillReminderAdapter extends RecyclerView.Adapter<BillReminderAdapter.ViewHolder> {

    public interface OnPayListener   { void onPay(BillReminder bill); }
    public interface OnDeleteListener { void onDelete(BillReminder bill); }

    Context context;
    List<BillReminder> list;
    String todayDate;
    OnPayListener payListener;
    OnDeleteListener deleteListener;

    public BillReminderAdapter(Context context, List<BillReminder> list, String todayDate,
                               OnPayListener payListener, OnDeleteListener deleteListener) {
        this.context = context;
        this.list = list;
        this.todayDate = todayDate;
        this.payListener = payListener;
        this.deleteListener = deleteListener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bill_reminder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BillReminder bill = list.get(position);
        int urgency = bill.getUrgencyLevel(todayDate);
        int daysLeft = bill.getDaysUntilDue(todayDate);

        // Title
        holder.txtTitle.setText(bill.title);

        // Category
        if (!bill.category.isEmpty()) {
            holder.txtCategory.setVisibility(View.VISIBLE);
            holder.txtCategory.setText("📂 " + bill.category);
        } else {
            holder.txtCategory.setVisibility(View.GONE);
        }

        // Amount
        holder.txtAmount.setText(FormatUtils.formatMoney(bill.amount));

        // Status dot color
        int dotColor;
        if (bill.isPaid) {
            dotColor = 0xFF00FFC6;
        } else if (urgency == 2) {
            dotColor = 0xFFFF3B30;  // Đỏ - quá hạn
        } else if (urgency == 1) {
            dotColor = 0xFFFFD93D;  // Vàng - sắp đến
        } else {
            dotColor = 0xFF00B894;  // Xanh - bình thường
        }
        if (holder.viewUrgencyDot != null) {
            holder.viewUrgencyDot.setBackgroundTintList(ColorStateList.valueOf(dotColor));
        }

        // Amount color
        if (bill.isPaid) {
            holder.txtAmount.setTextColor(0xFF00FFC6);
        } else if (urgency == 2) {
            holder.txtAmount.setTextColor(0xFFFF3B30);
        } else if (urgency == 1) {
            holder.txtAmount.setTextColor(0xFFFFD93D);
        } else {
            holder.txtAmount.setTextColor(0xFFFF6B6B);
        }

        // Countdown / due info
        String dueText;
        if (bill.isPaid) {
            dueText = "✅ Đã trả" + (bill.paidDate.isEmpty() ? "" : " (" + bill.paidDate + ")");
            dueText += " • Hóa đơn tiếp: " + bill.nextDueDate;
        } else if (urgency == 2) {
            dueText = "🚨 QUÁ HẠN " + Math.abs(daysLeft) + " ngày! (đến hạn: " + bill.nextDueDate + ")";
        } else if (urgency == 1) {
            if (daysLeft == 0) dueText = "⚡ Đến hạn HÔM NAY! (" + bill.nextDueDate + ")";
            else dueText = "⚠️ Còn " + daysLeft + " ngày đến hạn (" + bill.nextDueDate + ")";
        } else {
            dueText = "📅 Đến hạn ngày " + bill.nextDueDate + " (còn " + daysLeft + " ngày)";
        }
        holder.txtDueCountdown.setText(dueText);
        holder.txtDueCountdown.setTextColor(urgency == 2 ? 0xFFFF3B30 :
                (urgency == 1 ? (daysLeft <= 0 ? 0xFFFF3B30 : 0xFFFFD93D) : 0xFFAACCFF));

        // Note (Removed from UI for cleaner look)

        // Pay button
        if (bill.isPaid) {
            holder.btnMarkPaid.setText("↩ Hủy");
            holder.btnMarkPaid.setBackgroundTintList(ColorStateList.valueOf(0xFF888888));
        } else {
            holder.btnMarkPaid.setText("✓");
            holder.btnMarkPaid.setBackgroundTintList(ColorStateList.valueOf(0xFF00B894));
        }
        holder.btnMarkPaid.setOnClickListener(v -> {
            if (payListener != null) payListener.onPay(bill);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(bill);
        });
    }

    @Override public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtCategory, txtAmount, txtDueCountdown;
        TextView btnMarkPaid, btnDelete;
        View viewUrgencyDot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle       = itemView.findViewById(R.id.txtBillTitle);
            txtCategory    = itemView.findViewById(R.id.txtBillCategory);
            txtAmount      = itemView.findViewById(R.id.txtBillAmount);
            txtDueCountdown= itemView.findViewById(R.id.txtBillCountdown);
            btnMarkPaid    = itemView.findViewById(R.id.btnPayBill);
            btnDelete      = itemView.findViewById(R.id.btnDeleteBill);
            viewUrgencyDot = itemView.findViewById(R.id.viewUrgencyDot);
        }
    }
}
