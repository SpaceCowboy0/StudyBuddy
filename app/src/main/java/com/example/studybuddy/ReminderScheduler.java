package com.example.studybuddy;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public final class ReminderScheduler {

    public static final String CHANNEL_ID = "study_reminders";
    public static final String EXTRA_ID = "session_id";
    public static final String EXTRA_SUBJECT = "subject";
    public static final String EXTRA_TIME = "time";
    public static final String EXTRA_LOCATION = "location";
    public static final String EXTRA_MINUTES = "minutes";

    private ReminderScheduler() { }

    public static boolean schedule(Context context, StudySession session, int minutesBefore) {
        long triggerAt = session.getStartMillis() - minutesBefore * 60_000L;
        if (triggerAt <= System.currentTimeMillis()) {
            return false;
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_ID, session.getId());
        intent.putExtra(EXTRA_SUBJECT, session.getSubject());
        intent.putExtra(EXTRA_TIME, session.getTime());
        intent.putExtra(EXTRA_LOCATION, session.getLocation());
        intent.putExtra(EXTRA_MINUTES, minutesBefore);

        PendingIntent pi = PendingIntent.getBroadcast(context, session.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
        return true;
    }

    public static void cancel(Context context, int sessionId) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, sessionId, intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            am.cancel(pi);
            pi.cancel();
        }
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    context.getString(R.string.channel_name), NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(context.getString(R.string.channel_description));
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }
}
