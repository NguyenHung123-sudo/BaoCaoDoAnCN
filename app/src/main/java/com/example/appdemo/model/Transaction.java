package com.example.appdemo.model;

public class Transaction {

    public int id;
    public long userId;
    public String category;
    public int amount;
    public String date;
    public String type;
    public String note;

    // Phục vụ Code cũ
    public Transaction(String category, int amount){
        this.category = category;
        this.amount = amount;
    }

    // Phục vụ Lịch sử giao dịch DB (không note)
    public Transaction(int id, long userId, String category, int amount, String date, String type) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.note = "";
    }

    // Phục vụ Lịch sử giao dịch DB (có note)
    public Transaction(int id, long userId, String category, int amount, String date, String type, String note) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.note = note != null ? note : "";
    }
}