package com.example.pockettrack;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Called by the alarm every evening. Builds the message from today's real data. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!AppSettings.isReminderOn(context)) return;

        String today = DateUtil.todayIso();
        int total = DatabaseHelper.getInstance(context).getTotal(null, today, today);
        String text = total == 0
                ? "You have not logged any expense today. Tap to add one."
                : "Today you spent " + UiHelper.money(total) + ". Make sure everything is logged.";
        ReminderHelper.show(context, "PocketTrack reminder", text);
    }
}
