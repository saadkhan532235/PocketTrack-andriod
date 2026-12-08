package com.example.pockettrack;

public class Transaction {
    private final int id;
    private final String category;
    private final String note;
    private final int amount;
    private final String date;

    public Transaction(int id, String category, String note, int amount, String date) {
        this.id = id;
        this.category = category;
        this.note = note;
        this.amount = amount;
        this.date = date;
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getNote() { return note; }
    public int getAmount() { return amount; }
    public String getDate() { return date; }
}