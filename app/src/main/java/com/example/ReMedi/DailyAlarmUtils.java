package com.example.ReMedi;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;


public final class DailyAlarmUtils {

    private static final String TAG = "DailyAlarmUtils";

    private DailyAlarmUtils() {
    }


    public static boolean canScheduleExactAlarms(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return alarmManager.canScheduleExactAlarms();
        }
        return true;
    }


    public static Calendar nextDailyOccurrence(String timeHHmm) {
        if (timeHHmm == null) {
            return null;
        }
        String normalized = timeHHmm.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        String[] parts = normalized.split(":", 3);
        if (parts.length < 2) {
            return null;
        }
        try {
            int hour = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].trim());
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return null;
            }
            TimeZone zone = TimeZone.getDefault();
            long nowMillis = System.currentTimeMillis();
            Calendar calendar = new GregorianCalendar(zone, Locale.getDefault());
            calendar.setTimeInMillis(nowMillis);
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            if (calendar.getTimeInMillis() <= nowMillis) {
                calendar.add(Calendar.DAY_OF_MONTH, 1);
            }
            return calendar;
        } catch (NumberFormatException ex) {
            return null;
        }
    }


    public static boolean scheduleAlarmClock(Context context, int requestCode, Intent intent, long triggerAtMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            Log.w(TAG, "canScheduleExactAlarms() is false; user must allow exact alarms for this app.");
            return false;
        }
        try {
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(triggerAtMillis, pendingIntent);
            alarmManager.setAlarmClock(info, pendingIntent);
            return true;
        } catch (SecurityException e) {
            Log.w(TAG, "setAlarmClock denied", e);
            return false;
        }
    }

    public static void cancelAlarm(Context context, int requestCode, Intent intentTemplate) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intentTemplate,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        try {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        } catch (SecurityException e) {
            Log.w(TAG, "cancel alarm denied", e);
        }
    }

    public static String formatTime(int hour, int minute) {
        return String.format(Locale.US, "%02d:%02d", hour, minute);
    }
}
