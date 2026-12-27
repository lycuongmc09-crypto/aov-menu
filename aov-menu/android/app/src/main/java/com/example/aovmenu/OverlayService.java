package com.example.aovmenu;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Overlay mẫu bằng WindowManager: nút nổi mở menu với các toggle/slider.
 * Mọi giá trị chỉ lưu SharedPreferences (trạng thái UI) — không can thiệp tiến trình khác.
 */
public class OverlayService extends Service {
    private WindowManager wm;
    private View floatBtn, menu;
    private SharedPreferences prefs;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("aov_menu", MODE_PRIVATE);
        floatBtn = makeFloatButton();
        menu = makeMenu();
        wm.addView(floatBtn, params(120, 120, 100, 200));
        // menu gắn khi bấm nút nổi
    }

    private WindowManager.LayoutParams params(int w, int h, int x, int y) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = x; p.y = y;
        return p;
    }

    private View makeFloatButton() {
        Button b = new Button(this); b.setText("AOV");
        b.setOnClickListener(v -> toggleMenu());
        // kéo di chuyển
        b.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy; boolean moved;
            public boolean onTouch(View v, MotionEvent e) {
                WindowManager.LayoutParams p = (WindowManager.LayoutParams) v.getLayoutParams();
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN: dx = e.getRawX() - p.x; dy = e.getRawY() - p.y; moved = false; break;
                    case MotionEvent.ACTION_MOVE: p.x = (int)(e.getRawX()-dx); p.y = (int)(e.getRawY()-dy); moved = true; wm.updateViewLayout(v,p); break;
                }
                return moved;
            }
        });
        return b;
    }

    private boolean menuShown = false;
    private void toggleMenu() {
        if (menuShown) { wm.removeView(menu); menuShown = false; }
        else { wm.addView(menu, params(720, 1100, 160, 220)); menuShown = true; }
    }

    private View makeMenu() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xE60D1020); root.setPadding(32,32,32,32);
        TextView title = new TextView(this); title.setText("AOV MENU (Demo UI)"); title.setTextColor(Color.WHITE);
        root.addView(title);
        String[][] toggles = {
            {"espBox","ESP Box"},{"espLine","ESP Line"},{"espHealth","ESP Health"},
            {"aimbot","Aimbot (UI)"},{"mapHack","Map Hack (UI)"},{"skin","Skin Changer (UI)"},
            {"speed","Speed (UI)"},{"noCd","No Cooldown (UI)"}};
        for (String[] tg : toggles) {
            CheckBox c = new CheckBox(this); c.setText(tg[1]); c.setTextColor(Color.WHITE);
            c.setChecked(prefs.getBoolean(tg[0], false));
            c.setOnCheckedChangeListener((v, on) -> prefs.edit().putBoolean(tg[0], on).apply());
            root.addView(c);
        }
        root.addView(slider("FOV", "fov", 30, 300, 120));
        root.addView(slider("Smooth", "smooth", 1, 20, 5));
        root.addView(slider("Độ mờ menu (%)", "opacity", 50, 100, 96));
        Button close = new Button(this); close.setText("Đóng");
        close.setOnClickListener(v -> toggleMenu());
        root.addView(close);
        return root;
    }

    private View slider(String label, String key, int min, int max, int def) {
        LinearLayout row = new LinearLayout(this);
        TextView tv = new TextView(this); tv.setText(label + ": " + prefs.getInt(key, def)); tv.setTextColor(Color.WHITE);
        SeekBar sb = new SeekBar(this); sb.setMin(min); sb.setMax(max); sb.setProgress(prefs.getInt(key, def));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                tv.setText(label + ": " + p); prefs.edit().putInt(key, p).apply();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        row.addView(tv); row.addView(sb);
        return row;
    }

    @Override public void onDestroy() {
        try { wm.removeView(floatBtn); } catch (Exception ignored) {}
        if (menuShown) try { wm.removeView(menu); } catch (Exception ignored) {}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
