package com.tecnonoproblem.app.modules;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.service.notification.*;
import android.view.*;
import com.tecnonoproblem.app.storage.Store;
public class EdgeService extends NotificationListenerService {
    private View glow;
    @Override public void onNotificationPosted(StatusBarNotification n) {
        if (glow != null || n.isOngoing() || !Store.of(this).getBoolean("edge", false) || !Settings.canDrawOverlays(this)) return;
        try {
            View v = new View(this); GradientDrawable g = new GradientDrawable();
            g.setStroke(Math.round(6 * getResources().getDisplayMetrics().density), Store.accent(this)); v.setBackground(g);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
            p.alpha = 0.8f;
            getSystemService(WindowManager.class).addView(v, p); glow = v;
            v.animate().alpha(0.2f).setDuration(2500);
            new Handler(Looper.getMainLooper()).postDelayed(this::clear, 2600);
        } catch (RuntimeException e) { android.util.Log.e("Edge", "overlay failed", e); }
    }
    private void clear() { if (glow != null) { getSystemService(WindowManager.class).removeView(glow); glow = null; } }
    @Override public void onDestroy() { clear(); super.onDestroy(); }
}
