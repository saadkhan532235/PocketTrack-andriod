package com.example.pockettrack;

import java.util.ArrayList;
import java.util.List;

public class DummyData {

    public static final int MONTHLY_BUDGET = 10000;
    public static final int INCOME = 10000;

    public static final String[] CATEGORIES = {
            "Food", "Transport", "Printing", "Study supplies", "Other"
    };

    public static List<Transaction> getTransactions() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction(1, "Food", "Lunch at cafeteria", 450, "28 Oct 2026"));
        list.add(new Transaction(2, "Transport", "Bus fare to campus", 200, "27 Oct 2026"));
        list.add(new Transaction(3, "Printing", "Assignment printouts", 150, "26 Oct 2026"));
        list.add(new Transaction(4, "Study supplies", "Notebooks and pens", 550, "25 Oct 2026"));
        list.add(new Transaction(5, "Food", "Dinner", 350, "24 Oct 2026"));
        list.add(new Transaction(6, "Other", "Mobile data package", 300, "23 Oct 2026"));
        list.add(new Transaction(7, "Transport", "Rickshaw", 250, "22 Oct 2026"));
        list.add(new Transaction(8, "Food", "Snacks", 400, "21 Oct 2026"));
        list.add(new Transaction(9, "Transport", "Bus fare", 300, "20 Oct 2026"));
        list.add(new Transaction(10, "Printing", "Lab report", 100, "19 Oct 2026"));
        list.add(new Transaction(11, "Food", "Lunch", 400, "18 Oct 2026"));
        list.add(new Transaction(12, "Transport", "Ride share", 250, "17 Oct 2026"));
        list.add(new Transaction(13, "Other", "Phone recharge", 300, "16 Oct 2026"));
        return list;
    }

    public static Transaction getById(int id) {
        for (Transaction t : getTransactions()) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    public static int getTotalSpent() {
        int sum = 0;
        for (Transaction t : getTransactions()) sum += t.getAmount();
        return sum;
    }

    public static int getTotalForCategory(String category) {
        int sum = 0;
        for (Transaction t : getTransactions()) {
            if (t.getCategory().equals(category)) sum += t.getAmount();
        }
        return sum;
    }
}