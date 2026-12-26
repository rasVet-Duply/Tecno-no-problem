package com.tecnonoproblem.app.ui;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.widget.*;
import com.tecnonoproblem.app.storage.Store;
public class ModuleActivity extends Screen {
    private int id; private Bitmap shot;
    @Override protected void onCreate(Bundle b) { super.onCreate(b); id = getIntent().getIntExtra("id", 0); }
    @Override protected void onResume() { super.onResume(); if (id != 6 || shot == null) render(); }
    private void render() {
        begin(MainActivity.M[id][0], MainActivity.M[id][1]);
        SharedPreferences p = Store.of(this);
        switch (id) {
            case 0:
                text("HiOS controls the status bar. This app can post a battery notification.", 14);
                button("Show battery notification", this::batteryNote);
                button("Remove notification", () -> getSystemService(NotificationManager.class).cancel(1));
                settings("Display settings", Settings.ACTION_DISPLAY_SETTINGS); break;
            case 1: {
                text("Sets a lock WALLPAPER. It cannot replace the system lock screen or clock.", 14);
                EditText e = new EditText(this); e.setTextColor(fg()); e.setText(p.getString("lock", "Hello")); root.addView(e);
                ImageView v = new ImageView(this); v.setAdjustViewBounds(true); v.setMaxHeight(dp(320)); root.addView(v);
                v.setImageBitmap(wallpaper(e.getText().toString()));
                button("Preview and save text", () -> { p.edit().putString("lock", e.getText().toString()).apply(); v.setImageBitmap(wallpaper(e.getText().toString())); });
                button("Apply to lock screen", () -> { try { WallpaperManager.getInstance(this).setBitmap(wallpaper(e.getText().toString()), null, true, WallpaperManager.FLAG_LOCK); toast("Applied"); }
                    catch (Exception x) { toast("HiOS refused: " + x.getMessage()); } }); break; }
            case 2:
                toggle("Dark theme", Store.dark(this), v -> { p.edit().putBoolean("dark", v).apply(); render(); });
                for (String c : new String[]{"#3D6BFF", "#00A884", "#E0447C", "#F28C28"}) card("Accent " + c, Color.parseColor(c), () -> { p.edit().putInt("accent", Color.parseColor(c)).apply(); render(); });
                button("Export theme", () -> open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, String.format("#%08X,%b", Store.accent(this), Store.dark(this))), "Export")));
                button("Import theme", () -> { EditText e = new EditText(this);
                    new AlertDialog.Builder(this).setTitle("Paste theme text").setView(e).setPositiveButton("Import", (d, w) -> {
                        try { String[] s = e.getText().toString().trim().split(",");
                            p.edit().putInt("accent", Color.parseColor(s[0])).putBoolean("dark", Boolean.parseBoolean(s[1])).apply(); render(); }
                        catch (RuntimeException x) { toast("Invalid theme"); } }).show(); }); break;
            case 3:
                text("Your launcher stays in charge. Recents and home layout belong to HiOS.", 14);
                settings("Default home settings", Settings.ACTION_HOME_SETTINGS); break;
            case 4: {
                AudioManager a = getSystemService(AudioManager.class);
                String[] n = {"Media", "Ring", "Alarm"}; int[] s = {AudioManager.STREAM_MUSIC, AudioManager.STREAM_RING, AudioManager.STREAM_ALARM};
                for (int i = 0; i < 3; i++) { int k = s[i]; slider(n[i], a.getStreamMaxVolume(k), a.getStreamVolume(k), v -> a.setStreamVolume(k, v, 0)); }
                settings("Sound settings", Settings.ACTION_SOUND_SETTINGS); break; }
            case 5:
                text("Apps cannot redraw the navigation bar or remap system gestures without privileges.", 14);
                settings("System settings", Settings.ACTION_SETTINGS); break;
            case 6:
                text("Take a screenshot with your phone's buttons, then open it here.", 14);
                button("Choose screenshot", () -> startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE), 6));
                if (shot != null) {
                    ImageView v = new ImageView(this); v.setAdjustViewBounds(true); v.setImageBitmap(shot); root.addView(v);
                    button("Rotate 90°", () -> { Matrix m = new Matrix(); m.postRotate(90); shot = Bitmap.createBitmap(shot, 0, 0, shot.getWidth(), shot.getHeight(), m, true); render(); });
                    if (Build.VERSION.SDK_INT >= 29) button("Save copy and share", this::saveShot);
                } break;
            case 7:
                text("Needs overlay and notification access. Glows while the screen is on and unlocked.", 14);
                toggle("Edge lighting", p.getBoolean("edge", false), v -> p.edit().putBoolean("edge", v).apply());
                button("Allow overlay", () -> open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
                settings("Allow notification access", Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                text("Glow color follows the Theme Park accent.", 14); break;
            case 8:
                if (Settings.System.canWrite(this)) slider("Brightness (manual mode)", 254, Settings.System.getInt(getContentResolver(), "screen_brightness", 128), v -> {
                    Settings.System.putInt(getContentResolver(), "screen_brightness_mode", 0);
                    Settings.System.putInt(getContentResolver(), "screen_brightness", v + 1); });
                else button("Allow brightness control", () -> open(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()))));
                settings("Wi-Fi", Settings.ACTION_WIFI_SETTINGS); settings("Bluetooth", Settings.ACTION_BLUETOOTH_SETTINGS); break;
            default: {
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm.isNotificationPolicyAccessGranted()) toggle("Do Not Disturb", nm.getCurrentInterruptionFilter() != NotificationManager.INTERRUPTION_FILTER_ALL,
                    v -> nm.setInterruptionFilter(v ? NotificationManager.INTERRUPTION_FILTER_PRIORITY : NotificationManager.INTERRUPTION_FILTER_ALL));
                else settings("Allow Do Not Disturb access", Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo(); getSystemService(ActivityManager.class).getMemoryInfo(m);
                text("Free RAM: " + m.availMem / 1048576 + " MB of " + m.totalMem / 1048576, 15);
                long start = p.getLong("start", 0);
                text("Total played: " + p.getLong("total", 0) / 60000 + " min" + (start > 0 ? " · session running" : ""), 15);
                button(start > 0 ? "Stop session" : "Start session", () -> {
                    if (start > 0) p.edit().putLong("total", p.getLong("total", 0) + System.currentTimeMillis() - start).remove("start").apply();
                    else p.edit().putLong("start", System.currentTimeMillis()).apply();
                    render(); }); }
        }
    }
    private Bitmap wallpaper(String s) {
        Bitmap b = Bitmap.createBitmap(720, 1600, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(b); Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        q.setShader(new LinearGradient(0, 0, 720, 1600, Store.accent(this), Color.BLACK, Shader.TileMode.CLAMP)); c.drawPaint(q);
        q.setShader(null); q.setColor(Color.WHITE); q.setTextSize(64); q.setTextAlign(Paint.Align.CENTER); c.drawText(s, 360, 1200, q); return b;
    }
    private void batteryNote() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) { requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1); return; }
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("status", "Status", NotificationManager.IMPORTANCE_LOW));
        int level = getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        nm.notify(1, new Notification.Builder(this, "status").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Battery " + level + "%").build());
    }
    @Override protected void onActivityResult(int req, int res, Intent d) {
        if (req != 6 || res != RESULT_OK || d == null) return;
        try (java.io.InputStream in = getContentResolver().openInputStream(d.getData())) {
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inSampleSize = 2; shot = BitmapFactory.decodeStream(in, null, o); render();
        } catch (Exception e) { toast("Could not open image"); }
    }
    private void saveShot() {
        ContentValues v = new ContentValues(); v.put("_display_name", "shot_" + System.currentTimeMillis() + ".png"); v.put("mime_type", "image/png");
        try { Uri u = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            try (java.io.OutputStream out = getContentResolver().openOutputStream(u)) { shot.compress(Bitmap.CompressFormat.PNG, 100, out); }
            open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, u).addFlags(1), "Share"));
        } catch (Exception e) { toast("Save failed"); }
    }
}
