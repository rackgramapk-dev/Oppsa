package com.rackgram.app;

import android.content.Intent;
import androidx.core.content.ContextCompat;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "CallNotif")
public class CallNotifPlugin extends Plugin {
  static CallNotifPlugin me;
  @Override public void load() { me = this; }

  static void emit(String name) {
    if (me != null) me.notifyListeners("action", new JSObject().put("name", name));
  }

  @PluginMethod public void start(PluginCall c) {
    try {
      Intent i = new Intent(getContext(), CallService.class)
        .putExtra("title", c.getString("title", "Call"))
        .putExtra("muted", c.getBoolean("muted", false))
        .putExtra("live", c.getBoolean("live", false));
      ContextCompat.startForegroundService(getContext(), i);
      c.resolve();
    } catch (Exception e) { c.reject(e.getMessage()); }
  }

  @PluginMethod public void stop(PluginCall c) {
    getContext().stopService(new Intent(getContext(), CallService.class));
    c.resolve();
  }
}
