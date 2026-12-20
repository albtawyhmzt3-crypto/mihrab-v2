package com.almusaid.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.HashSet;
import java.util.Set;

@CapacitorPlugin(name = "NativeAlarm")
public class NativeAlarmPlugin extends Plugin {
    private static final String PREFS = "almusaid_alarms";
    private static final String KEY_IDS = "scheduled_ids";

    @PluginMethod
    public void scheduleAlarm(PluginCall call) {
        int id = call.getInt("id", 1);
        String title = call.getString("title", "منبّه المساعد");
        String body = call.getString("body", "حان موعدك الآن!");
        Double triggerDouble = call.getDouble("triggerAtMs", null);
        if (triggerDouble == null) {
            call.reject("Missing triggerAtMs");
            return;
        }
        long triggerAt = triggerDouble.longValue();
        scheduleInternal(getContext(), id, title, body, triggerAt);
        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }

    @PluginMethod
    public void cancelAllAlarms(PluginCall call) {
        Context ctx = getContext();
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> ids = new HashSet<>(sp.getStringSet(KEY_IDS, new HashSet<>()));
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            for (String s : ids) {
                try {
                    int id = Integer.parseInt(s);
                    Intent i = new Intent(ctx, AlarmReceiver.class);
                    PendingIntent pi = PendingIntent.getBroadcast(
                        ctx, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
                    am.cancel(pi);
                } catch (Exception ignored) {}
            }
        }
        sp.edit().putStringSet(KEY_IDS, new HashSet<>()).apply();
        call.resolve();
    }

    @PluginMethod
    public void stopRinging(PluginCall call) {
        getContext().stopService(new Intent(getContext(), AlarmService.class));
        call.resolve();
    }

    @PluginMethod
    public void testAlarm5s(PluginCall call) {
        long triggerAt = System.currentTimeMillis() + 5000L;
        scheduleInternal(
            getContext(),
            77777,
            "تجربة منبّه المساعد",
            "يلا على درس الرياضيات — المنبّه الحقيقي شغّال تمام!",
            triggerAt
        );
        JSObject ret = new JSObject();
        ret.put("ok", true);
        call.resolve(ret);
    }

    private void scheduleInternal(Context ctx, int id, String title, String body, long triggerAt) {
        Intent intent = new Intent(ctx, AlarmReceiver.class);
        intent.putExtra("alarmId", id);
        intent.putExtra("title", title);
        intent.putExtra("body", body);

        PendingIntent pi = PendingIntent.getBroadcast(
            ctx, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            try {
                AlarmManager.AlarmClockInfo info = new AlarmManager.AlarmClockInfo(triggerAt, pi);
                am.setAlarmClock(info, pi);
            } catch (SecurityException se) {
                am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        }
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> ids = new HashSet<>(sp.getStringSet(KEY_IDS, new HashSet<>()));
        ids.add(String.valueOf(id));
        sp.edit().putStringSet(KEY_IDS, ids).apply();
    }
}
