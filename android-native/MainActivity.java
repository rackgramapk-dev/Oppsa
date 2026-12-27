package com.rackgram.app;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.getcapacitor.BridgeActivity;

/** Replaces the generated MainActivity: the call screen may appear over the lock screen, the rest of the app never does. */
public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(CallNotifPlugin.class);
        super.onCreate(savedInstanceState);
        fitSystemBars();
        lockScreenMode(getIntent());
    }

    /** Keeps the page exactly between the status bar and the navigation bar (or keyboard) on every phone. */
    private void fitSystemBars() {
        View root = findViewById(android.R.id.content);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        root.setBackgroundColor(dark ? 0xFF111113 : 0xFFFFFFFF);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        lockScreenMode(intent);
    }

    @Override
    public void onStop() {
        super.onStop();
        // user left the app while the phone is unlocked -> go back to normal behaviour
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null || !km.isKeyguardLocked()) setOverLock(false);
    }

    private void lockScreenMode(Intent i) {
        boolean call = i != null && i.getData() != null
                && "rackgram".equals(i.getData().getScheme()) && "call".equals(i.getData().getHost());
        setOverLock(call);
    }

    private void setOverLock(boolean on) {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(on);
            setTurnScreenOn(on);
        } else {
            int f = WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;
            if (on) getWindow().addFlags(f); else getWindow().clearFlags(f);
        }
    }
}
