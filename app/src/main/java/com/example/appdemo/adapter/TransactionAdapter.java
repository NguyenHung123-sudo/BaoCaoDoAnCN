package com.example.appdemo.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.Transaction;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private Context context;
    private List<Transaction> list;
    private OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onLongClick(Transaction transaction);
    }

    public TransactionAdapter(Context context, List<Transaction> list, OnItemLongClickListener listener) {
        this.context = context;
        this.list = list;
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction tran = list.get(position);

        holder.txtCategoryName.setText(tran.category);
        holder.txtDate.setText(tran.date);

        // Hiển thị note nếu có
        if (tran.note != null && !tran.note.isEmpty()) {
            holder.txtNote.setVisibility(View.VISIBLE);
            holder.txtNote.setText("📝 " + tran.note);
        } else {
            holder.txtNote.setVisibility(View.GONE);
        }

        // Format tiền theo FormatUtils
        if ("income".equals(tran.type)) {
            holder.txtAmount.setText(FormatUtils.formatMoneyWithSign(tran.amount, "income"));
            holder.txtAmount.setTextColor(Color.parseColor("#00FFC6"));
        } else {
            holder.txtAmount.setText(FormatUtils.formatMoneyWithSign(tran.amount, "expense"));
            holder.txtAmount.setTextColor(Color.parseColor("#FF6B6B"));
        }

        // Map icon category nếu cần
        // (Giữ icon mặc định - có thể mở rộng sau)

        // Long click để xóa/sửa
        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onLongClick(tran);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtCategoryName, txtDate, txtNote, txtAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon         = itemView.findViewById(R.id.imgCategoryIcon);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
            txtDate         = itemView.findViewById(R.id.txtTransactionDate);
            txtNote         = itemView.findViewById(R.id.txtTransactionNote);
            txtAmount       = itemView.findViewById(R.id.txtAmount);
        }
    }
}
