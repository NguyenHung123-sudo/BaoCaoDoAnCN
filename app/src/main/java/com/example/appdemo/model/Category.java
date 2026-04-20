package com.example.appdemo.model;

public class Category {
    public int id;
    public long userId;
    public String name;
    public String type;
    public String icon;
    public String color;

    // Field hỗ trợ hiển thị (không lưu DB)
    public boolean isSelected = false;

    public Category(int id, long userId, String name, String type, String icon, String color) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.icon = icon;
        this.color = color;
    }
}
