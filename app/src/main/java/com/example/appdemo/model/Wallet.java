package com.example.appdemo.model;

public class Wallet {
    public int id;
    public long userId;
    public String name;
    public String type;      // cash / bank / ewallet
    public long balance;
    public String icon;
    public String color;
    public boolean isDefault;

    public Wallet(int id, long userId, String name, String type, long balance,
                  String icon, String color, boolean isDefault) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.balance = balance;
        this.icon = icon;
        this.color = color;
        this.isDefault = isDefault;
    }

    public String getTypeLabel() {
        switch (type) {
            case "bank": return "Ngân hàng";
            case "ewallet": return "Ví điện tử";
            default: return "Tiền mặt";
        }
    }

    public String getTypeEmoji() {
        switch (type) {
            case "bank": return "🏦";
            case "ewallet": return "📱";
            default: return "💵";
        }
    }
}
