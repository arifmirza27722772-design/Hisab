package com.hisab.personal;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;

public class AlarmService extends Service {
    private MediaPlayer mp;
    private Vibrator vib;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        if (i != null && "STOP".equals(i.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String title = (i != null && i.getStringExtra("title") != null) ? i.getStringExtra("title") : "রিমাইন্ডার";
        String body = (i != null && i.getStringExtra("body") != null) ? i.getStringExtra("body") : "";
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("hisab_alarm", "অ্যালার্ম", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(null, null);
            nm.createNotificationChannel(ch);
        }
        Intent act = new Intent(this, AlarmActivity.class);
        act.putExtra("title", title);
        act.putExtra("body", body);
        act.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent api = PendingIntent.getActivity(this, 1, act,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent st = new Intent(this, AlarmService.class);
        st.setAction("STOP");
        PendingIntent spi = PendingIntent.getService(this, 2, st,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(this, "hisab_alarm")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .setContentIntent(api)
                .setFullScreenIntent(api, true)
                .addAction(0, "বন্ধ করুন", spi);
        startForeground(4242, b.build());
        startSound();
        h.removeCallbacksAndMessages(null);
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                stopSelf();
            }
        }, 3 * 60 * 1000);
        return START_NOT_STICKY;
    }

    private void startSound() {
        stopSound();
        try {
            Uri u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (u == null) u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.setDataSource(this, u);
            mp.setLooping(true);
            mp.prepare();
            mp.start();
        } catch (Exception e) {
        }
        try {
            vib = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            long[] pat = new long[]{0, 800, 600};
            if (Build.VERSION.SDK_INT >= 26) {
                vib.vibrate(VibrationEffect.createWaveform(pat, 0));
            } else {
                vib.vibrate(pat, 0);
            }
        } catch (Exception e) {
        }
    }

    private void stopSound() {
        try {
            if (mp != null) {
                mp.stop();
                mp.release();
            }
        } catch (Exception e) {
        }
        mp = null;
        try {
            if (vib != null) vib.cancel();
        } catch (Exception e) {
        }
    }

    @Override
    public void onDestroy() {
        stopSound();
        h.removeCallbacksAndMessages(null);
        stopForeground(true);
        super.onDestroy();
    }
}
