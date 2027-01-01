package com.example.pockettrack;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.util.Calendar;

/** Everything about the daily reminder notification lives here (integration: FR-10). */
public final class ReminderHelper {

    private static final String CHANNEL_ID = "pockettrack_reminders";
    private static final int REQUEST_CODE = 1001;
    private static final int NOTIFICATION_ID = 2001;
    private static final int REMINDER_HOUR = 20;   // 8 PM every day

    private ReminderHelper() { }

    /** False if the user denied the permission (Android 13+) or blocked notifications in settings. */
    public static boolean canNotify(Context ctx) {
        if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) {
            return false;
        }
        // The user can also switch off just our "Expense reminders" channel in settings.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) {
                NotificationChannel channel = nm.getNotificationChannel(CHANNEL_ID);
                if (channel != null
                        && channel.getImportance() == NotificationManager.IMPORTANCE_NONE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static PendingIntent alarmIntent(Context ctx) {
        Intent intent = new Intent(ctx, ReminderReceiver.class);
        return PendingIntent.getBroadcast(ctx, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Repeats once a day at 8 PM. Inexact alarm, so no special permission is needed. */
    public static void schedule(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        time.set(Calendar.MINUTE, 0);
        time.set(Calendar.SECOND, 0);
        if (time.getTimeInMillis() <= System.currentTimeMillis()) {
            time.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, time.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, alarmIntent(ctx));
    }

    public static void cancel(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(alarmIntent(ctx));
    }

    /** Shows a notification now. Does nothing (no crash) if notifications are not allowed. */
    @SuppressLint("MissingPermission")
    public static void show(Context ctx, String title, String text) {
        if (!canNotify(ctx)) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Expense reminders", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }

        PendingIntent open = PendingIntent.getActivity(ctx, 0,
                new Intent(ctx, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException ignored) {
            // Permission was revoked at the last moment: skip quietly instead of crashing.
        }
    }
}
