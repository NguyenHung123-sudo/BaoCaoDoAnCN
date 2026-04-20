package com.example.appdemo;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.adapter.WalletAdapter;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.model.Wallet;
import com.example.appdemo.utils.FormatUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class WalletActivity extends AppCompatActivity {

    RecyclerView rcvWallets;
    TextView txtTotalAssets;
    DBHelper dbHelper;
    List<Wallet> walletList = new ArrayList<>();
    WalletAdapter adapter;
    long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        SharedPreferences pref = getSharedPreferences("finance", MODE_PRIVATE);
        userId = pref.getLong("user_id", -1);
        if (userId == -1) { finish(); return; }

        dbHelper = new DBHelper(this);

        rcvWallets   = findViewById(R.id.rcvWallets);
        txtTotalAssets = findViewById(R.id.txtTotalAssets);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddWallet).setOnClickListener(v -> showAddWalletDialog(-1, null));
        findViewById(R.id.btnTransfer).setOnClickListener(v -> showTransferDialog());

        adapter = new WalletAdapter(this, walletList,
                wallet -> showAddWalletDialog(wallet.id, wallet),
                wallet -> confirmDeleteWallet(wallet),
                wallet -> {
                    dbHelper.setDefaultWallet(userId, wallet.id);
                    Toast.makeText(this, "✅ Đã đặt \"" + wallet.name + "\" làm ví mặc định", Toast.LENGTH_SHORT).show();
                    loadData();
                });

        rcvWallets.setLayoutManager(new LinearLayoutManager(this));
        rcvWallets.setAdapter(adapter);

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        walletList.clear();
        Cursor c = dbHelper.getWallets(userId);
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(0);
                String name = c.getString(2);
                String type = c.getString(3);
                long balance = c.getLong(4);
                String icon = c.getString(5);
                String color = c.getString(6);
                boolean isDefault = c.getInt(7) == 1;
                walletList.add(new Wallet(id, userId, name, type, balance, icon, color, isDefault));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();

        long total = dbHelper.getTotalWalletBalance(userId);
        txtTotalAssets.setText(FormatUtils.formatMoney(total));
    }

    private void showAddWalletDialog(int walletId, Wallet existing) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_wallet, null);
        EditText edtName    = dialogView.findViewById(R.id.edtWalletName);
        EditText edtBalance = dialogView.findViewById(R.id.edtWalletBalance);
        Spinner  spinType   = dialogView.findViewById(R.id.spinWalletType);

        String[] types = {"Tiền mặt", "Ngân hàng", "Ví điện tử"};
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinType.setAdapter(sa);

        if (existing != null) {
            edtName.setText(existing.name);
            edtBalance.setText(String.valueOf(existing.balance));
            switch (existing.type) {
                case "bank":    spinType.setSelection(1); break;
                case "ewallet": spinType.setSelection(2); break;
                default:        spinType.setSelection(0); break;
            }
        }

        String title = walletId == -1 ? "➕ Thêm ví mới" : "✏️ Chỉnh sửa ví";
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(dialogView)
                .setPositiveButton("Lưu", (d, w) -> {
                    String name = edtName.getText().toString().trim();
                    String balStr = edtBalance.getText().toString().trim();
                    if (name.isEmpty()) { Toast.makeText(this, "Nhập tên ví", Toast.LENGTH_SHORT).show(); return; }
                    long balance = balStr.isEmpty() ? 0 : Long.parseLong(balStr);

                    String[] typeKeys = {"cash", "bank", "ewallet"};
                    String[] typeIcons = {"💵", "🏦", "📱"};
                    String[] typeColors = {"#00FFC6", "#4A90E2", "#FF6B6B"};
                    int sel = spinType.getSelectedItemPosition();
                    String typeKey = typeKeys[sel];
                    String icon = typeIcons[sel];
                    String color = typeColors[sel];

                    if (walletId == -1) {
                        dbHelper.addWallet(userId, name, typeKey, balance, icon, color, walletList.isEmpty());
                        Toast.makeText(this, "✅ Đã thêm ví \"" + name + "\"", Toast.LENGTH_SHORT).show();
                    } else {
                        dbHelper.updateWallet(walletId, name, typeKey, balance, icon, color);
                        Toast.makeText(this, "✅ Đã cập nhật ví", Toast.LENGTH_SHORT).show();
                    }
                    loadData();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showTransferDialog() {
        if (walletList.size() < 2) {
            Toast.makeText(this, "Cần ít nhất 2 ví để chuyển tiền", Toast.LENGTH_SHORT).show();
            return;
        }
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_transfer_wallet, null);
        Spinner spinFrom = dialogView.findViewById(R.id.spinFromWallet);
        Spinner spinTo   = dialogView.findViewById(R.id.spinToWallet);
        EditText edtAmount = dialogView.findViewById(R.id.edtTransferAmount);

        String[] walletNames = walletList.stream()
                .map(w -> w.getTypeEmoji() + " " + w.name + " (" + FormatUtils.formatMoney(w.balance) + ")")
                .toArray(String[]::new);
        ArrayAdapter<String> sa = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, walletNames);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinFrom.setAdapter(sa);
        spinTo.setAdapter(sa);
        if (walletList.size() > 1) spinTo.setSelection(1);

        new AlertDialog.Builder(this)
                .setTitle("💸 Chuyển tiền giữa ví")
                .setView(dialogView)
                .setPositiveButton("Chuyển", (d, w) -> {
                    int fromIdx = spinFrom.getSelectedItemPosition();
                    int toIdx   = spinTo.getSelectedItemPosition();
                    if (fromIdx == toIdx) {
                        Toast.makeText(this, "Không thể chuyển giữa cùng một ví", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String amtStr = edtAmount.getText().toString().trim();
                    if (amtStr.isEmpty()) { Toast.makeText(this, "Nhập số tiền", Toast.LENGTH_SHORT).show(); return; }
                    long amount = Long.parseLong(amtStr);
                    Wallet from = walletList.get(fromIdx);
                    Wallet to   = walletList.get(toIdx);
                    boolean ok = dbHelper.transferBetweenWallets(from.id, to.id, amount);
                    if (ok) {
                        Toast.makeText(this, "✅ Chuyển " + FormatUtils.formatMoney(amount) + " thành công!", Toast.LENGTH_LONG).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "❌ Số dư ví nguồn không đủ!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void confirmDeleteWallet(Wallet wallet) {
        new AlertDialog.Builder(this)
                .setTitle("🗑️ Xóa ví")
                .setMessage("Xóa ví \"" + wallet.name + "\"? Dữ liệu ví sẽ bị mất.")
                .setPositiveButton("Xóa", (d, w) -> {
                    dbHelper.deleteWallet(wallet.id);
                    Toast.makeText(this, "Đã xóa ví", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
