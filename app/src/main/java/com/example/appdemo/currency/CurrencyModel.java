package com.example.appdemo.currency;

public class CurrencyModel {
    private String flag;      // emoji flag
    private String name;      // tên (vd: "Đồng Việt Nam")
    private String code;      // mã ISO (vd: "VND")
    private String symbol;    // ký hiệu (vd: "₫", "$", "€")
    private String symbolPosition; // "before" or "after"
    private boolean selected;

    public CurrencyModel(String flag, String name, String code, String symbol, String symbolPosition) {
        this.flag = flag;
        this.name = name;
        this.code = code;
        this.symbol = symbol;
        this.symbolPosition = symbolPosition;
        this.selected = false;
    }

    public String getFlag()           { return flag; }
    public String getName()           { return name; }
    public String getCode()           { return code; }
    public String getSymbol()         { return symbol; }
    public String getSymbolPosition() { return symbolPosition; }
    public boolean isSelected()       { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }

    /** Display label: flag + code + name */
    public String getDisplayLabel() {
        return flag + "  " + code + " – " + name;
    }

    /** Example formatted amount for preview */
    public String formatPreview(long amount) {
        String num = String.valueOf(amount);
        if ("before".equals(symbolPosition)) return symbol + num;
        return num + " " + symbol;
    }
}