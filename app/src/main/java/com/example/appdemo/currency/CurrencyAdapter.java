package com.example.appdemo.currency;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;

import java.util.ArrayList;
import java.util.List;

public class CurrencyAdapter extends RecyclerView.Adapter<CurrencyAdapter.VH> {

    private List<CurrencyModel> fullList;
    private List<CurrencyModel> displayList;
    private String currentCode; // currently saved code
    private OnCurrencySelectedListener listener;

    public interface OnCurrencySelectedListener {
        void onSelected(CurrencyModel model);
    }

    public CurrencyAdapter(List<CurrencyModel> list, String currentCode, OnCurrencySelectedListener listener) {
        this.fullList    = list;
        this.displayList = new ArrayList<>(list);
        this.currentCode = currentCode;
        this.listener    = listener;
    }

    public void filter(String query) {
        displayList.clear();
        if (query == null || query.isEmpty()) {
            displayList.addAll(fullList);
        } else {
            String q = query.toLowerCase().trim();
            for (CurrencyModel m : fullList) {
                if (m.getName().toLowerCase().contains(q) ||
                    m.getCode().toLowerCase().contains(q)) {
                    displayList.add(m);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void setCurrentCode(String code) {
        this.currentCode = code;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_currency, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CurrencyModel item = displayList.get(position);
        h.bind(item, currentCode.equals(item.getCode()), listener, code -> {
            currentCode = code;
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() { return displayList.size(); }

    public static class VH extends RecyclerView.ViewHolder {
        TextView txtFlag, txtCode, txtName, txtSymbol, txtCheck, txtPreview;

        VH(@NonNull View v) {
            super(v);
            txtFlag    = v.findViewById(R.id.txtCurrencyFlag);
            txtCode    = v.findViewById(R.id.txtCurrencyCode);
            txtName    = v.findViewById(R.id.txtCurrencyName);
            txtSymbol  = v.findViewById(R.id.txtCurrencySymbol);
            txtCheck   = v.findViewById(R.id.txtCurrencyCheck);
            txtPreview = v.findViewById(R.id.txtCurrencyPreview);
        }

        interface OnCodeChanged { void onChanged(String code); }

        void bind(CurrencyModel m, boolean isSelected, OnCurrencySelectedListener listener, OnCodeChanged codeChanged) {
            if (txtFlag != null)    txtFlag.setText(m.getFlag());
            if (txtCode != null)    txtCode.setText(m.getCode());
            if (txtName != null)    txtName.setText(m.getName());
            if (txtSymbol != null)  txtSymbol.setText(m.getSymbol());
            if (txtPreview != null) txtPreview.setText(m.formatPreview(1000000));

            if (txtCheck != null) {
                txtCheck.setVisibility(isSelected ? View.VISIBLE : View.GONE);
            }

            // Highlight background
            itemView.setAlpha(isSelected ? 1f : 0.85f);
            if (isSelected) {
                itemView.setBackgroundResource(R.drawable.bg_card_purple);
            } else {
                itemView.setBackgroundResource(R.drawable.bg_glass_card);
            }

            itemView.setOnClickListener(v -> {
                codeChanged.onChanged(m.getCode());
                if (listener != null) listener.onSelected(m);
            });
        }
    }
}