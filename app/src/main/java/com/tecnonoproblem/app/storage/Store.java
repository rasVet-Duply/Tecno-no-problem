package com.tecnonoproblem.app.storage;
import android.content.*;
public final class Store {
    public static SharedPreferences of(Context c) { return c.getSharedPreferences("settings", 0); }
    public static int accent(Context c) { return of(c).getInt("accent", 0xFF3D6BFF); }
    public static boolean dark(Context c) { return of(c).getBoolean("dark", true); }
}
