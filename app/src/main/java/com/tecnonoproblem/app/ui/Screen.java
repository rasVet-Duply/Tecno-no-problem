package com.tecnonoproblem.app.ui;
import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import com.tecnonoproblem.app.storage.Store;
public abstract class Screen extends Activity {
    protected LinearLayout root;
    protected void begin(String title, String sub) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(32), dp(20), dp(32));
        ScrollView s = new ScrollView(this); s.setFitsSystemWindows(true); s.addView(root);
        s.setBackgroundColor(Store.dark(this) ? 0xFF101014 : 0xFFF2F2F7);
        setContentView(s);
        text(title, 30); text(sub, 15);
    }
    protected int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    protected int fg() { return Store.dark(this) ? 0xFFFFFFFF : 0xFF111111; }
    protected TextView text(String t, int size) {
        TextView v = new TextView(this); v.setText(t); v.setTextSize(size); v.setTextColor(fg());
        v.setPadding(0, dp(6), 0, dp(6)); root.addView(v); return v;
    }
    protected TextView card(String t, int color, Runnable r) {
        TextView v = text(t, 16); v.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(22)); v.setBackground(g);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(10); v.setLayoutParams(p);
        v.setOnClickListener(x -> r.run()); return v;
    }
    protected void button(String t, Runnable r) { card(t, (Store.accent(this) & 0xFFFFFF) | 0x55000000, r); }
    protected void toggle(String t, boolean on, java.util.function.Consumer<Boolean> c) {
        Switch s = new Switch(this); s.setText(t); s.setTextColor(fg()); s.setChecked(on); s.setPadding(0, dp(12), 0, dp(12));
        s.setOnCheckedChangeListener((b, v) -> c.accept(v)); root.addView(s);
    }
    protected void slider(String t, int max, int now, java.util.function.IntConsumer c) {
        text(t, 15); SeekBar s = new SeekBar(this); s.setMax(max); s.setProgress(now); root.addView(s);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int v, boolean user) { if (user) try { c.accept(v); } catch (SecurityException e) { toast("Android denied this change"); } }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
    }
    protected void open(Intent i) { try { startActivity(i); } catch (Exception e) { toast("Not available on this device"); } }
    protected void settings(String label, String action) { button(label, () -> open(new Intent(action))); }
    protected void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
