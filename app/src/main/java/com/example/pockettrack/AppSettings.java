package com.example.pockettrack;

import android.content.Context;
import android.content.SharedPreferences;

/** Small settings (monthly budget, reminder switch) kept in SharedPreferences. */
public class AppSettings {

    public static final int DEFAULT_BUDGET = 10000;

    private static final String PREFS = "pockettrack_prefs";
    private static final String KEY_BUDGET = "monthly_budget";
    private static final String KEY_REMINDER = "reminder_on";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int getBudget(Context context) {
        return prefs(context).getInt(KEY_BUDGET, DEFAULT_BUDGET);
    }

    public static void setBudget(Context context, int budget) {
        prefs(context).edit().putInt(KEY_BUDGET, budget).apply();
    }

    public static boolean isReminderOn(Context context) {
        return prefs(context).getBoolean(KEY_REMINDER, false);
    }

    public static void setReminderOn(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_REMINDER, on).apply();
    }
}
