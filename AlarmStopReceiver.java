package com.almusaid.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmStopReceiver extends BroadcastReceiver {
    public static final String ACTION_DISMISS = "com.almusaid.app.ACTION_DISMISS";
    public static final String ACTION_SNOOZE = "com.almusaid.app.ACTION_SNOOZE";

    @Override
    public void onReceive(Context context, Intent intent) {
        context.stopService(new Intent(context, AlarmService.class));

        if (intent != null && ACTION_SNOOZE.equals(intent.getAction())) {
            int alarmId = intent.getIntExtra("alarmId", 1);
            String title = intent.getStringExtra("title");
            String body = intent.getStringExtra("body");
            long triggerAt = System.currentTimeMillis() + (5L * 60L * 1000L);

            Intent fire = new Intent(context, AlarmReceiver.class);
            fire.putExtra("alarmId", alarmId);
            fire.putExtra("title", title != null ? title : "منبّه المساعد (غفوة)");
            fire.putExtra("body", body != null ? body : "مرّت 5 دقائق!");
            PendingIntent pi = PendingIntent.getBroadcast(
                context, alarmId, fire, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(triggerAt, pi);
                am.setAlarmClock(info, pi);
            }
        }
    }
}
