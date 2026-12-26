package com.tecnonoproblem.app.ui;
import android.content.Intent;
import android.os.Build;
import com.tecnonoproblem.app.storage.Store;
public class MainActivity extends Screen {
    static final String[][] M = {
        {"★ QuickStar","Status info and display settings"}, {"🔒 LockStar","Lock wallpaper designer"},
        {"🎨 Theme Park","App colors, import and export"}, {"⌂ Home Up","Home settings"},
        {"🔊 Sound Assistant","Volume control"}, {"◀ NavStar","Navigation settings"},
        {"✂ Nice Shot","View, rotate, share screenshots"}, {"✨ Edge Lighting","Notification border glow"},
        {"▦ Quick Panel","Brightness and shortcuts"}, {"🎮 Game Booster","DND, memory, session timer"}};
    @Override protected void onResume() {
        super.onResume();
        begin("Tecno? No problem", "Make your device yours.");
        for (int i = 0; i < M.length; i++) {
            final int id = i;
            String state = i == 7 ? (Store.of(this).getBoolean("edge", false) ? " · On" : " · Off") : "";
            card(M[i][0] + state + "\n" + M[i][1], Store.dark(this) ? 0xFF1E1E26 : 0xFFFFFFFF,
                () -> startActivity(new Intent(this, ModuleActivity.class).putExtra("id", id)));
        }
        text(Build.MANUFACTURER + " " + Build.MODEL + " · Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")", 13);
    }
}
