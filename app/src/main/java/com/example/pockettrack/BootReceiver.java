package com.example.pockettrack;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Alarms are cleared when the phone restarts, so schedule the reminder again if it was ON. */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                && AppSettings.isReminderOn(context)) {
            ReminderHelper.schedule(context);
        }
    }
}
