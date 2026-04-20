package com.example.appdemo.fragment;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.AddTransactionActivity;
import com.example.appdemo.R;
import com.example.appdemo.adapter.TransactionAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment implements TransactionAdapter.OnItemLongClickListener {

    private RecyclerView rcvHistory;
    private TextView txtEmptyMsg, chipAll, chipExpense, chipIncome;
    private EditText edtSearch;
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;
    private DBHelper dbHelper;
    private long userId;

    // Filter state: null = all, "expense", "income"
    private String typeFilter = null;

    public HistoryFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        rcvHistory   = view.findViewById(R.id.rcvHistory);
        txtEmptyMsg  = view.findViewById(R.id.txtEmptyMsg);
        edtSearch    = view.findViewById(R.id.edtSearch);
        chipAll      = view.findViewById(R.id.chipAll);
        chipExpense  = view.findViewById(R.id.chipExpense);
        chipIncome   = view.findViewById(R.id.chipIncome);

        rcvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(getContext(), transactionList, this);
        rcvHistory.setAdapter(adapter);

        dbHelper = new DBHelper(getContext());

        // Filter chip listeners
        chipAll.setOnClickListener(v -> { typeFilter = null; applyFilters(); updateChips(); });
        chipExpense.setOnClickListener(v -> { typeFilter = "expense"; applyFilters(); updateChips(); });
        chipIncome.setOnClickListener(v -> { typeFilter = "income"; applyFilters(); updateChips(); });

        // Search listener
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences pref = getActivity().getSharedPreferences("finance", Context.MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);
        applyFilters();
    }

    private void updateChips() {
        // Reset all to inactive style
        chipAll.setBackgroundResource(R.drawable.bg_glass_card);
        chipExpense.setBackgroundResource(R.drawable.bg_glass_card);
        chipIncome.setBackgroundResource(R.drawable.bg_glass_card);
        // Highlight active
        if (typeFilter == null) chipAll.setBackgroundResource(R.drawable.bg_button_primary);
        else if ("expense".equals(typeFilter)) chipExpense.setBackgroundResource(R.drawable.bg_button_primary);
        else chipIncome.setBackgroundResource(R.drawable.bg_button_primary);
    }

    private void applyFilters() {
        if (userId == -1) return;
        String keyword = edtSearch.getText() != null ? edtSearch.getText().toString().trim() : "";

        transactionList.clear();
        Cursor cursor;
        if (!keyword.isEmpty()) {
            cursor = dbHelper.searchTransactions(userId, keyword);
        } else {
            cursor = dbHelper.getAllTransactionsDesc(userId);
        }
        fillFromCursor(cursor);
    }

    private void fillFromCursor(Cursor cursor) {
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                // Apply type filter
                if (typeFilter != null && !typeFilter.equals(type)) continue;

                int id     = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String cat = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                int amount = cursor.getInt(cursor.getColumnIndexOrThrow("amount"));
                String date= cursor.getString(cursor.getColumnIndexOrThrow("date"));
                int nc     = cursor.getColumnIndex("note");
                String note= (nc >= 0 && !cursor.isNull(nc)) ? cursor.getString(nc) : "";
                transactionList.add(new Transaction(id, userId, cat, amount, date, type, note));
            }
            cursor.close();
        }

        if (transactionList.isEmpty()) {
            txtEmptyMsg.setVisibility(View.VISIBLE);
            rcvHistory.setVisibility(View.GONE);
        } else {
            txtEmptyMsg.setVisibility(View.GONE);
            rcvHistory.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onLongClick(Transaction transaction) {
        new AlertDialog.Builder(getContext())
                .setTitle("Tùy chọn giao dịch")
                .setItems(new String[]{"✏️ Sửa giao dịch", "🗑️ Xóa giao dịch"}, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(getActivity(), AddTransactionActivity.class);
                        intent.putExtra("edit_mode", true);
                        intent.putExtra("transaction_id", transaction.id);
                        intent.putExtra("category_name", transaction.category);
                        intent.putExtra("amount", (long) transaction.amount);
                        intent.putExtra("date", transaction.date);
                        intent.putExtra("type", transaction.type);
                        intent.putExtra("note", transaction.note);
                        startActivity(intent);
                    } else {
                        new AlertDialog.Builder(getContext())
                                .setTitle("Xóa giao dịch")
                                .setMessage("Xác nhận xóa?")
                                .setPositiveButton("Xóa", (d2, w2) -> {
                                    dbHelper.deleteTransaction(transaction.id);
                                    Toast.makeText(getContext(), "Đã xóa", Toast.LENGTH_SHORT).show();
                                    applyFilters();
                                })
                                .setNegativeButton("Hủy", null).show();
                    }
                }).show();
    }
}
