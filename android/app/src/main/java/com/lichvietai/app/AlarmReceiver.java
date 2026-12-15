package com.lichvietai.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String CHANNEL_ID = "lich_viet_ai_alarm_v2";
    public static final String ACTION_DISMISS = "com.lichvietai.app.ACTION_DISMISS";
    public static final String ACTION_SNOOZE = "com.lichvietai.app.ACTION_SNOOZE";
    private static final int NOTIF_ID = 7777;
    private static Ringtone activeRingtone;

    public static void stopActiveRingtone() {
        try {
            if (activeRingtone != null && activeRingtone.isPlaying()) {
                activeRingtone.stop();
            }
        } catch (Exception ignored) {}
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String action = intent != null ? intent.getAction() : null;

        if (ACTION_DISMISS.equals(action)) {
            stopActiveRingtone();
            if (nm != null) nm.cancel(NOTIF_ID);
            return;
        }

        if (ACTION_SNOOZE.equals(action)) {
            stopActiveRingtone();
            if (nm != null) nm.cancel(NOTIF_ID);
            String title = intent.getStringExtra("title");
            String body = intent.getStringExtra("body");
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Intent nextIntent = new Intent(context, AlarmReceiver.class);
            nextIntent.putExtra("title", title != null ? title : "⏰ Báo thức (Báo lại)");
            nextIntent.putExtra("body", body != null ? body : "Đã hết 5 phút báo lại");
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, NOTIF_ID + 1, nextIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            if (am != null) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5 * 60 * 1000L, pi);
            }
            return;
        }

        String title = intent != null ? intent.getStringExtra("title") : null;
        String body = intent != null ? intent.getStringExtra("body") : null;
        if (title == null) title = "⏰ Lịch Việt AI";
        if (body == null) body = "Đã đến giờ hẹn / báo thức!";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && nm != null) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "Báo thức & Khóa màn hình",
                    NotificationManager.IMPORTANCE_HIGH
            );
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }

        try {
            stopActiveRingtone();
            Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            activeRingtone = RingtoneManager.getRingtone(context.getApplicationContext(), sound);
            if (activeRingtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    activeRingtone.setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build());
                }
                activeRingtone.play();
            }
        } catch (Exception ignored) {}

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent dismissIntent = new Intent(context, AlarmReceiver.class);
        dismissIntent.setAction(ACTION_DISMISS);
        PendingIntent dismissPi = PendingIntent.getBroadcast(
                context, 1, dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent snoozeIntent = new Intent(context, AlarmReceiver.class);
        snoozeIntent.setAction(ACTION_SNOOZE);
        snoozeIntent.putExtra("title", title);
        snoozeIntent.putExtra("body", body);
        PendingIntent snoozePi = PendingIntent.getBroadcast(
                context, 2, snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        Notification notif = builder
                .setContentTitle(title)
                .setContentText(body)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setCategory(Notification.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, "Tắt", dismissPi).build())
                .addAction(new Notification.Action.Builder(null, "Báo lại 5p", snoozePi).build())
                .build();

        if (nm != null) nm.notify(NOTIF_ID, notif);
    }
}
