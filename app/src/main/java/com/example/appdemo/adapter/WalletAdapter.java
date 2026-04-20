package com.example.appdemo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;
import com.example.appdemo.model.Wallet;
import com.example.appdemo.utils.FormatUtils;

import java.util.List;

public class WalletAdapter extends RecyclerView.Adapter<WalletAdapter.VH> {

    public interface OnWalletAction { void onAction(Wallet wallet); }

    Context context;
    List<Wallet> list;
    OnWalletAction onEdit, onDelete, onSetDefault;

    public WalletAdapter(Context context, List<Wallet> list,
                         OnWalletAction onEdit, OnWalletAction onDelete, OnWalletAction onSetDefault) {
        this.context = context;
        this.list = list;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        this.onSetDefault = onSetDefault;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_wallet, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Wallet w = list.get(position);
        h.txtIcon.setText(w.icon);
        h.txtName.setText(w.name);
        h.txtType.setText(w.getTypeLabel());
        h.txtBalance.setText(FormatUtils.formatMoney(w.balance));
        h.txtBalance.setTextColor(w.balance >= 0 ? 0xFF00FFC6 : 0xFFFF6B6B);
        h.txtDefault.setVisibility(w.isDefault ? View.VISIBLE : View.GONE);

        h.btnEdit.setOnClickListener(v -> onEdit.onAction(w));
        h.btnDelete.setOnClickListener(v -> onDelete.onAction(w));
        h.itemView.setOnLongClickListener(v -> { onSetDefault.onAction(w); return true; });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtIcon, txtName, txtType, txtBalance, txtDefault;
        ImageButton btnEdit, btnDelete;
        VH(View v) {
            super(v);
            txtIcon    = v.findViewById(R.id.txtWalletIcon);
            txtName    = v.findViewById(R.id.txtWalletName);
            txtType    = v.findViewById(R.id.txtWalletType);
            txtBalance = v.findViewById(R.id.txtWalletBalance);
            txtDefault = v.findViewById(R.id.txtWalletDefault);
            btnEdit    = v.findViewById(R.id.btnEditWallet);
            btnDelete  = v.findViewById(R.id.btnDeleteWallet);
        }
    }
}
