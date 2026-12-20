package com.almusaid.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                PowerManager.WakeLock wl = pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "almusaid:AlarmWakeLock"
                );
                wl.acquire(15000);
            }
        } catch (Exception ignored) {}

        Intent svc = new Intent(context, AlarmService.class);
        svc.putExtra("alarmId", intent.getIntExtra("alarmId", 1));
        svc.putExtra("title", intent.getStringExtra("title"));
        svc.putExtra("body", intent.getStringExtra("body"));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(svc);
        } else {
            context.startService(svc);
        }
    }
}
