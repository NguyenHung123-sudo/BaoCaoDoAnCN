package com.example.appdemo.currency;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdemo.R;

import java.util.ArrayList;
import java.util.List;

public class CurrencyActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText edtSearch;
    TextView btnBack, txtCurrentFlag, txtCurrentCurrencyName, txtCurrentSymbol;

    List<CurrencyModel> currencyList;
    CurrencyAdapter adapter;
    String currentCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency);

        recyclerView           = findViewById(R.id.recyclerCurrency);
        edtSearch              = findViewById(R.id.edtSearchCurrency);
        btnBack                = findViewById(R.id.btnBackCurrency);
        txtCurrentFlag         = findViewById(R.id.txtCurrentFlag);
        txtCurrentCurrencyName = findViewById(R.id.txtCurrentCurrencyName);
        txtCurrentSymbol       = findViewById(R.id.txtCurrentSymbol);

        currentCode = CurrencyManager.getCurrencyCode(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        currencyList = buildCurrencyList();

        adapter = new CurrencyAdapter(currencyList, currentCode, model -> {
            // Lưu ngay khi chọn
            CurrencyManager.saveCurrency(this, model);
            currentCode = model.getCode();
            updateCurrentCard(model);
            Toast.makeText(this, "✅ Đã chọn " + model.getCode() + " – " + model.getName(), Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(adapter);

        // Hiển thị currency hiện tại
        updateCurrentCardByCode(currentCode);

        // Search
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void updateCurrentCardByCode(String code) {
        for (CurrencyModel m : currencyList) {
            if (m.getCode().equals(code)) {
                updateCurrentCard(m);
                return;
            }
        }
    }

    private void updateCurrentCard(CurrencyModel m) {
        if (txtCurrentFlag != null) txtCurrentFlag.setText(m.getFlag());
        if (txtCurrentCurrencyName != null)
            txtCurrentCurrencyName.setText(m.getName() + " (" + m.getCode() + ")");
        if (txtCurrentSymbol != null) txtCurrentSymbol.setText(m.getSymbol());
        adapter.setCurrentCode(m.getCode());
    }

    private List<CurrencyModel> buildCurrencyList() {
        List<CurrencyModel> list = new ArrayList<>();

        // Châu Á - Đông Nam Á (phổ biến nhất với người Việt)
        list.add(new CurrencyModel("🇻🇳", "Đồng Việt Nam",       "VND", "₫",  "after"));
        list.add(new CurrencyModel("🇹🇭", "Baht Thái Lan",        "THB", "฿",  "before"));
        list.add(new CurrencyModel("🇸🇬", "Đô la Singapore",      "SGD", "$",  "before"));
        list.add(new CurrencyModel("🇲🇾", "Ringgit Malaysia",     "MYR", "RM", "before"));
        list.add(new CurrencyModel("🇮🇩", "Rupiah Indonesia",     "IDR", "Rp", "before"));
        list.add(new CurrencyModel("🇵🇭", "Peso Philippines",     "PHP", "₱",  "before"));
        list.add(new CurrencyModel("🇰🇭", "Riel Campuchia",       "KHR", "₭",  "after"));
        list.add(new CurrencyModel("🇲🇲", "Kyat Myanmar",         "MMK", "K",  "before"));
        list.add(new CurrencyModel("🇱🇦", "Kip Lào",              "LAK", "₭",  "after"));
        list.add(new CurrencyModel("🇧🇳", "Đô la Brunei",         "BND", "$",  "before"));

        // Châu Á - Đông Bắc Á
        list.add(new CurrencyModel("🇯🇵", "Yên Nhật",             "JPY", "¥",  "before"));
        list.add(new CurrencyModel("🇰🇷", "Won Hàn Quốc",         "KRW", "₩",  "before"));
        list.add(new CurrencyModel("🇨🇳", "Nhân dân tệ (Tệ)",     "CNY", "¥",  "before"));
        list.add(new CurrencyModel("🇹🇼", "Đô la Đài Loan",       "TWD", "NT$","before"));
        list.add(new CurrencyModel("🇭🇰", "Đô la Hồng Kông",      "HKD", "HK$","before"));
        list.add(new CurrencyModel("🇲🇴", "Pataca Ma Cao",         "MOP", "P",  "before"));

        // Châu Á - Nam Á / Tây Á
        list.add(new CurrencyModel("🇮🇳", "Rupee Ấn Độ",          "INR", "₹",  "before"));
        list.add(new CurrencyModel("🇵🇰", "Rupee Pakistan",       "PKR", "₨",  "before"));
        list.add(new CurrencyModel("🇧🇩", "Taka Bangladesh",       "BDT", "৳",  "before"));
        list.add(new CurrencyModel("🇸🇦", "Riyal Saudi Arabia",   "SAR", "﷼",  "before"));
        list.add(new CurrencyModel("🇦🇪", "Dirham UAE",            "AED", "د.إ","before"));
        list.add(new CurrencyModel("🇶🇦", "Riyal Qatar",           "QAR", "﷼",  "before"));
        list.add(new CurrencyModel("🇰🇼", "Dinar Kuwait",          "KWD", "KD", "before"));
        list.add(new CurrencyModel("🇮🇱", "Shekel Israel",         "ILS", "₪",  "before"));
        list.add(new CurrencyModel("🇹🇷", "Lira Thổ Nhĩ Kỳ",      "TRY", "₺",  "before"));

        // Châu Mỹ
        list.add(new CurrencyModel("🇺🇸", "Đô la Mỹ",             "USD", "$",  "before"));
        list.add(new CurrencyModel("🇨🇦", "Đô la Canada",          "CAD", "CA$","before"));
        list.add(new CurrencyModel("🇲🇽", "Peso Mexico",           "MXN", "$",  "before"));
        list.add(new CurrencyModel("🇧🇷", "Real Brazil",           "BRL", "R$", "before"));
        list.add(new CurrencyModel("🇦🇷", "Peso Argentina",        "ARS", "$",  "before"));
        list.add(new CurrencyModel("🇨🇱", "Peso Chile",            "CLP", "$",  "before"));
        list.add(new CurrencyModel("🇨🇴", "Peso Colombia",         "COP", "$",  "before"));
        list.add(new CurrencyModel("🇵🇪", "Sol Peru",              "PEN", "S/", "before"));

        // Châu Âu
        list.add(new CurrencyModel("🇪🇺", "Euro",                  "EUR", "€",  "before"));
        list.add(new CurrencyModel("🇬🇧", "Bảng Anh",              "GBP", "£",  "before"));
        list.add(new CurrencyModel("🇨🇭", "Franc Thụy Sĩ",         "CHF", "Fr", "before"));
        list.add(new CurrencyModel("🇸🇪", "Krona Thụy Điển",       "SEK", "kr", "after"));
        list.add(new CurrencyModel("🇳🇴", "Krone Na Uy",           "NOK", "kr", "after"));
        list.add(new CurrencyModel("🇩🇰", "Krone Đan Mạch",        "DKK", "kr", "after"));
        list.add(new CurrencyModel("🇵🇱", "Zloty Ba Lan",           "PLN", "zł", "after"));
        list.add(new CurrencyModel("🇨🇿", "Koruna Séc",             "CZK", "Kč", "after"));
        list.add(new CurrencyModel("🇭🇺", "Forint Hungary",         "HUF", "Ft", "after"));
        list.add(new CurrencyModel("🇷🇴", "Leu Romania",            "RON", "lei","after"));
        list.add(new CurrencyModel("🇷🇺", "Ruble Nga",              "RUB", "₽",  "after"));
        list.add(new CurrencyModel("🇺🇦", "Hryvnia Ukraine",        "UAH", "₴",  "before"));

        // Châu Đại Dương
        list.add(new CurrencyModel("🇦🇺", "Đô la Úc",              "AUD", "A$", "before"));
        list.add(new CurrencyModel("🇳🇿", "Đô la New Zealand",     "NZD", "NZ$","before"));

        // Châu Phi
        list.add(new CurrencyModel("🇿🇦", "Rand Nam Phi",           "ZAR", "R",  "before"));
        list.add(new CurrencyModel("🇳🇬", "Naira Nigeria",          "NGN", "₦",  "before"));
        list.add(new CurrencyModel("🇰🇪", "Shilling Kenya",         "KES", "KSh","before"));
        list.add(new CurrencyModel("🇬🇭", "Cedi Ghana",             "GHS", "₵",  "before"));
        list.add(new CurrencyModel("🇲🇦", "Dirham Morocco",         "MAD", "MAD","before"));
        list.add(new CurrencyModel("🇪🇬", "Pound Ai Cập",           "EGP", "£",  "before"));

        return list;
    }
}