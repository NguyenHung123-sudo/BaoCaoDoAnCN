package com.example.appdemo.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.appdemo.AIAnalysisActivity;
import com.example.appdemo.BillReminderActivity;
import com.example.appdemo.BudgetActivity;
import com.example.appdemo.R;
import com.example.appdemo.RecurringActivity;
import com.example.appdemo.SavingsGoalActivity;
import com.example.appdemo.WalletActivity;
import com.example.appdemo.auth.LoginActivity;
import com.example.appdemo.currency.CurrencyActivity;
import com.example.appdemo.currency.CurrencyManager;
import com.example.appdemo.database.DBHelper;
import com.example.appdemo.utils.ExportUtils;

public class ProfileFragment extends Fragment {

    TextView txtProfileName, txtProfileEmail, txtAvatarInitial;
    LinearLayout menuBudget, menuChangePassword, menuLogout, menuResetData;
    LinearLayout menuRecurring, menuSavings, menuExport, menuBillReminder, menuCurrency;
    LinearLayout menuWallet, menuAI;
    TextView txtCurrentCurrencyBadge;

    DBHelper dbHelper;

    public ProfileFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        txtProfileName   = view.findViewById(R.id.txtProfileName);
        txtProfileEmail  = view.findViewById(R.id.txtProfileEmail);
        txtAvatarInitial = view.findViewById(R.id.txtAvatarInitial);
        menuBudget          = view.findViewById(R.id.menuBudget);
        menuChangePassword  = view.findViewById(R.id.menuChangePassword);
        menuLogout          = view.findViewById(R.id.menuLogout);
        menuResetData       = view.findViewById(R.id.menuResetData);
        menuRecurring       = view.findViewById(R.id.menuRecurring);
        menuSavings         = view.findViewById(R.id.menuSavings);
        menuExport          = view.findViewById(R.id.menuExport);
        menuBillReminder    = view.findViewById(R.id.menuBillReminder);
        menuCurrency        = view.findViewById(R.id.menuCurrency);
        menuWallet          = view.findViewById(R.id.menuWallet);
        menuAI              = view.findViewById(R.id.menuAI);
        txtCurrentCurrencyBadge = view.findViewById(R.id.txtCurrentCurrencyBadge);

        dbHelper = new DBHelper(getContext());

        loadProfile();

        menuBudget.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BudgetActivity.class)));

        menuRecurring.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), RecurringActivity.class)));

        menuSavings.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SavingsGoalActivity.class)));

        menuBillReminder.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), BillReminderActivity.class)));

        if (menuWallet != null) {
            menuWallet.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), WalletActivity.class)));
        }

        if (menuAI != null) {
            menuAI.setOnClickListener(v ->
                    startActivity(new Intent(getActivity(), AIAnalysisActivity.class)));
        }

        menuExport.setOnClickListener(v -> {
            SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
            long userId = pref.getLong("user_id", -1);
            if (userId != -1) ExportUtils.exportCsv(getContext(), userId);
        });

        menuCurrency.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), CurrencyActivity.class)));

        menuChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        if (menuResetData != null) {
            menuResetData.setOnClickListener(v -> confirmResetData());
        }
        menuLogout.setOnClickListener(v -> confirmLogout());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Cập nhật badge currency mỗi khi quay lại
        if (txtCurrentCurrencyBadge != null) {
            txtCurrentCurrencyBadge.setText(CurrencyManager.getCurrencyCode(getContext()));
        }
    }

    private void loadProfile() {
        SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
        long userId = pref.getLong("user_id", -1);
        if (userId == -1) return;

        Cursor cursor = dbHelper.getUserInfo(userId);
        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(0);
            String email    = cursor.getString(1);
            cursor.close();

            txtProfileName.setText(username);
            txtProfileEmail.setText(email != null && !email.isEmpty() ? email : "Chưa có email");

            String initial = username.length() > 0 ? String.valueOf(username.charAt(0)).toUpperCase() : "U";
            txtAvatarInitial.setText(initial);
        }
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_change_password, null);
        EditText edtOld = dialogView.findViewById(R.id.edtOldPassword);
        EditText edtNew = dialogView.findViewById(R.id.edtNewPassword);
        EditText edtConfirm = dialogView.findViewById(R.id.edtConfirmPassword);

        new AlertDialog.Builder(getContext())
                .setTitle("🔑 Đổi mật khẩu")
                .setView(dialogView)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    String oldPass = edtOld.getText().toString().trim();
                    String newPass = edtNew.getText().toString().trim();
                    String confirm = edtConfirm.getText().toString().trim();

                    if (oldPass.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                        Toast.makeText(getContext(), "Nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newPass.equals(confirm)) {
                        Toast.makeText(getContext(), "Mật khẩu mới không khớp", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (newPass.length() < 6) {
                        Toast.makeText(getContext(), "Mật khẩu phải ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
                    long userId = pref.getLong("user_id", -1);
                    boolean success = dbHelper.updatePassword(userId, oldPass, newPass);
                    if (success) Toast.makeText(getContext(), "✅ Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                    else Toast.makeText(getContext(), "❌ Mật khẩu cũ không đúng", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null).show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(getContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất không?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    getActivity().getSharedPreferences("finance", 0).edit().clear().apply();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", null).show();
    }

    private void confirmResetData() {
        new AlertDialog.Builder(getContext())
                .setTitle("🚨 Xóa Toàn Bộ Dữ Liệu!")
                .setMessage("Bạn có chắc chắn muốn xóa tất cả giao dịch, ví, ngân sách... không? Hành động này KHÔNG THỂ KHÔI PHỤC được!")
                .setPositiveButton("Xóa hết", (dialog, which) -> {
                    SharedPreferences pref = getActivity().getSharedPreferences("finance", 0);
                    long userId = pref.getLong("user_id", -1);
                    if (userId != -1) {
                        dbHelper.resetUserData(userId);
                        Toast.makeText(getContext(), "✅ Đã xóa toàn bộ dữ liệu!", Toast.LENGTH_SHORT).show();
                        // Trở về Home hoặc cập nhật lại UI (tốt nhất là restart app hoặc chuyển sang Home)
                        if (getActivity() instanceof com.example.appdemo.MainActivity) {
                            ((com.example.appdemo.MainActivity) getActivity()).updateHeaderBalance();
                            ((com.example.appdemo.MainActivity) getActivity()).switchToChartsTab(); // Vừa xóa thì mượn cái tab để init
                        }
                    }
                })
                .setNegativeButton("Hủy", null).show();
    }
}
