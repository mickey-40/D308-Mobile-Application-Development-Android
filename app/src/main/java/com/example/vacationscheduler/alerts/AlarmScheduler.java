package com.example.vacationscheduler.alerts;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.time.LocalDate;
import java.time.ZoneId;

public class AlarmScheduler {

    private static final String ACTION_VACATION_ALARM =
            "com.example.vacationscheduler.ACTION_VACATION_ALARM";

    private static PendingIntent buildPI(Context ctx, String title, String when, int requestCode) {
        Intent i = new Intent(ctx, VacationAlarmReceiver.class)
                .setAction(ACTION_VACATION_ALARM)
                .setPackage(ctx.getPackageName());
        i.putExtra("title", title);
        i.putExtra("when", when);
        i.putExtra("notifId", requestCode);
        return PendingIntent.getBroadcast(
                ctx,
                requestCode,
                i,
                PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    /** Start/end alerts — day precision is fine (no exact-alarm permission required). */
    public static void scheduleVacationAlert(Context ctx, String title, LocalDate date, String when, int requestCode) {
        long triggerAt = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPI(ctx, title, when, requestCode);
        try {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi); // inexact, no special perm needed
        } catch (SecurityException ignored) { /* should not happen with set() */ }
    }

    /** Test helper: fire in N seconds without exact-alarm permission. */
    public static void scheduleTestInSeconds(Context ctx, String title, int seconds) {
        long triggerAt = System.currentTimeMillis() + (seconds * 1000L);
        int reqCode = (int) (System.currentTimeMillis() & 0x7FFFFFFF);
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPI(ctx, title, "starting", reqCode);
        try {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi); // inexact, permitted
        } catch (SecurityException ignored) { }
    }
}
