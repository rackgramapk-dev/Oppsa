package com.rackgram.app;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.media.AudioManager;
import android.os.*;
import android.widget.RemoteViews;
import androidx.core.app.*;

/** Keeps the mic alive in background during a call and shows the compact call notification. */
public class CallService extends Service {
  private long since;
  private boolean speaker, muted, live;
  private String title = "Call";

  @Override public IBinder onBind(Intent i) { return null; }

  private PendingIntent action(String a, int code) {
    return PendingIntent.getService(this, code, new Intent(this, CallService.class).setAction(a),
      PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
  }

  private RemoteViews views() {
    RemoteViews v = new RemoteViews(getPackageName(), R.layout.call_notif);
    v.setTextViewText(R.id.title, title);
    v.setChronometer(R.id.time, SystemClock.elapsedRealtime() - (System.currentTimeMillis() - since), null, true);
    v.setViewVisibility(R.id.time, live ? android.view.View.VISIBLE : android.view.View.GONE);
    v.setImageViewResource(R.id.mute, muted ? R.drawable.ic_mic_off : R.drawable.ic_mic);
    v.setInt(R.id.speaker, "setImageAlpha", speaker ? 255 : 110);
    v.setOnClickPendingIntent(R.id.mute, action("mute", 2));
    v.setOnClickPendingIntent(R.id.speaker, action("speaker", 3));
    v.setOnClickPendingIntent(R.id.end, action("end", 1));
    return v;
  }

  @SuppressWarnings("deprecation")
  @Override public int onStartCommand(Intent i, int flags, int id) {
    if (i == null) { stopSelf(); return START_NOT_STICKY; }
    String a = i.getAction();
    if ("end".equals(a)) { CallNotifPlugin.emit("end"); stopSelf(); return START_NOT_STICKY; }
    if ("mute".equals(a)) { CallNotifPlugin.emit("mute"); return START_NOT_STICKY; }
    if ("speaker".equals(a)) {
      speaker = !speaker;
      ((AudioManager) getSystemService(AUDIO_SERVICE)).setSpeakerphoneOn(speaker);
    } else {
      title = i.getStringExtra("title");
      muted = i.getBooleanExtra("muted", false);
      boolean now = i.getBooleanExtra("live", false);
      if (now && !live) since = System.currentTimeMillis();
      live = now;
    }
    if (since == 0) since = System.currentTimeMillis();

    NotificationManagerCompat.from(this).createNotificationChannel(
      new NotificationChannelCompat.Builder("call", NotificationManagerCompat.IMPORTANCE_LOW)
        .setName("Ongoing call").build());

    PendingIntent open = PendingIntent.getActivity(this, 0,
      getPackageManager().getLaunchIntentForPackage(getPackageName()), PendingIntent.FLAG_IMMUTABLE);

    Notification n = new NotificationCompat.Builder(this, "call")
      .setSmallIcon(android.R.drawable.stat_sys_phone_call)
      .setContentIntent(open)
      .setOngoing(true)
      .setCategory(NotificationCompat.CATEGORY_CALL)
      .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
      .setCustomContentView(views())
      .build();

    try {
      if (Build.VERSION.SDK_INT >= 30)
        startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
      else startForeground(7, n);
    } catch (Exception e) { stopSelf(); }
    return START_NOT_STICKY;
  }
}
