package com.example.aovmenu;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    public static final String ACTION_STOP = "com.example.aovmenu.STOP";
    public static final String ACTION_OPEN_MENU = "com.example.aovmenu.OPEN_MENU";
    private static final int NOTI_ID = 1001;
    private static final int[] THEMES = {0xFFE8B93B, 0xFF38BDF8, 0xFFF472B6, 0xFF4ADE80, 0xFFA78BFA};

    private WindowManager wm;
    private SharedPreferences prefs;
    private View floatBtn, menu;
    private EspPreviewView preview;
    private boolean menuShown = false;
    private WindowManager.LayoutParams floatParams, menuParams;

    public static void defaults(SharedPreferences.Editor e) {
        e.putBoolean("espBox", true); e.putBoolean("espLine", false);
        e.putBoolean("espHealth", true); e.putBoolean("espName", true);
        e.putBoolean("aimbot", false); e.putBoolean("mapHack", false);
        e.putBoolean("skin", false); e.putBoolean("speed", false); e.putBoolean("noCd", false);
        e.putInt("fov", 120); e.putInt("smooth", 10); e.putInt("opacity", 96);
        e.putInt("theme", THEMES[0]);
    }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("aov_menu", MODE_PRIVATE);
        startForegroundWithNotification();
        floatBtn = buildFloatButton();
        int fx = prefs.getInt("floatX", 60), fy = prefs.getInt("floatY", 260);
        floatParams = params(170, 170, fx, fy);
        wm.addView(floatBtn, floatParams);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) { stopSelf(); return START_NOT_STICKY; }
        if (intent != null && ACTION_OPEN_MENU.equals(intent.getAction())) showMenu();
        return START_STICKY;
    }

    private void startForegroundWithNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel("aov") == null) {
            nm.createNotificationChannel(new NotificationChannel("aov", "AOV Menu", NotificationManager.IMPORTANCE_LOW));
        }
        Intent stop = new Intent(this, OverlayService.class).setAction(ACTION_STOP);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT |
                (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop, piFlags);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "aov") : new Notification.Builder(this);
        Notification n = b.setSmallIcon(R.drawable.ic_stat_aov)
                .setContentTitle("AOV Menu đang chạy")
                .setContentText("Chạm nút AOV trên màn hình để mở menu • bấm để dừng")
                .setContentIntent(stopPi).setOngoing(true).build();
        try {
            if (Build.VERSION.SDK_INT >= 34)
                startForeground(NOTI_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else if (Build.VERSION.SDK_INT >= 29)
                startForeground(NOTI_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(NOTI_ID, n);
        } catch (Exception e) { startForeground(NOTI_ID, n); }
    }

    private WindowManager.LayoutParams params(int w, int h, int x, int y) {
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START; p.x = x; p.y = y;
        return p;
    }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }

    private View buildFloatButton() {
        TextView t = new TextView(this);
        t.setText("AOV"); t.setTextColor(0xFF151515); t.setTextSize(22);
        t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(prefs.getInt("theme", THEMES[0]), 90f));
        t.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy; int startX, startY; boolean moved;
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dx = e.getRawX() - floatParams.x; dy = e.getRawY() - floatParams.y;
                        startX = floatParams.x; startY = floatParams.y; moved = false; return true;
                    case MotionEvent.ACTION_MOVE:
                        floatParams.x = Math.round(e.getRawX() - dx);
                        floatParams.y = Math.round(e.getRawY() - dy);
                        if (Math.abs(floatParams.x - startX) > 14 || Math.abs(floatParams.y - startY) > 14) moved = true;
                        wm.updateViewLayout(v, floatParams); return true;
                    case MotionEvent.ACTION_UP:
                        prefs.edit().putInt("floatX", floatParams.x).putInt("floatY", floatParams.y).apply();
                        if (!moved) toggleMenu();
                        return true;
                }
                return false;
            }
        });
        return t;
    }

    private void toggleMenu() { if (menuShown) hideMenu(); else showMenu(); }
    private void showMenu() {
        if (menuShown) return;
        menu = buildMenu();
        menuParams = params(880, 1500,
                Math.min(prefs.getInt("menuX", 40), 400), Math.min(prefs.getInt("menuY", 120), 600));
        wm.addView(menu, menuParams); menuShown = true;
    }
    private void hideMenu() {
        if (!menuShown) return;
        try { wm.removeView(menu); } catch (Exception ignored) {}
        menuShown = false; menu = null; preview = null;
    }

    private View buildMenu() {
        int theme = prefs.getInt("theme", THEMES[0]);
        int alpha = Math.round(255f * prefs.getInt("opacity", 96) / 100f);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(round((alpha << 24) | 0x000D1020, 28f));

        // Header (kéo được) + nút đóng
        LinearLayout header = new LinearLayout(this);
        header.setBackground(round(theme, 28f)); header.setPadding(36, 24, 36, 24);
        TextView title = new TextView(this);
        title.setText("⚙ AOV MENU"); title.setTextColor(0xFF151515); title.setTextSize(20);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        Button close = new Button(this); close.setText("✕");
        close.setBackground(round(0x33000000, 40f)); close.setTextColor(0xFF151515);
        close.setOnClickListener(v -> hideMenu());
        header.addView(title); header.addView(close);
        header.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                header.setTag(new float[]{e.getRawX() - menuParams.x, e.getRawY() - menuParams.y});
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                float[] o = (float[]) header.getTag(); if (o == null) return true;
                menuParams.x = Math.round(e.getRawX() - o[0]);
                menuParams.y = Math.round(e.getRawY() - o[1]);
                wm.updateViewLayout(menu, menuParams); return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP)
                prefs.edit().putInt("menuX", menuParams.x).putInt("menuY", menuParams.y).apply();
            return false;
        });
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL); body.setPadding(36, 12, 36, 12);

        preview = new EspPreviewView(this, prefs);
        body.addView(preview, new LinearLayout.LayoutParams(-1, 300));

        addSection(body, "ESP", new String[][]{
            {"espBox", "ESP Box"}, {"espLine", "ESP Line"},
            {"espHealth", "ESP Health"}, {"espName", "ESP Name"}});
        addSection(body, "AIMBOT (UI)", new String[][]{{"aimbot", "Aimbot"}});
        body.addView(slider("FOV", "fov", 10, 300, 120));
        body.addView(slider("Smooth", "smooth", 1, 100, 10));
        addSection(body, "KHÁC (UI)", new String[][]{
            {"mapHack", "Map Hack"}, {"skin", "Skin Changer"},
            {"speed", "Speed"}, {"noCd", "No Cooldown"}});
        body.addView(slider("Độ mờ menu", "opacity", 50, 100, 96));

        // Theme swatches
        TextView thLabel = sectionLabel("MÀU CHỦ ĐẠO");
        body.addView(thLabel);
        LinearLayout swRow = new LinearLayout(this);
        for (int c : THEMES) {
            Button sw = new Button(this); sw.setBackground(round(c, 60f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(90, 90); lp.setMargins(10, 6, 10, 6);
            sw.setLayoutParams(lp);
            sw.setOnClickListener(v -> {
                prefs.edit().putInt("theme", c).apply(); rebuildMenu();
            });
            swRow.addView(sw);
        }
        body.addView(swRow);

        // Save / Load / Reset
        LinearLayout actions = new LinearLayout(this);
        Button save = actionBtn("Save", () -> toast("Đã lưu cấu hình"));
        Button load = actionBtn("Load", () -> { rebuildMenu(); toast("Đã tải cấu hình đã lưu"); });
        Button reset = actionBtn("Reset", () -> {
            SharedPreferences.Editor e = prefs.edit(); defaults(e); e.apply(); rebuildMenu(); toast("Đã reset");
        });
        actions.addView(save); actions.addView(load); actions.addView(reset);
        body.addView(actions);
        scroll.addView(body); root.addView(scroll);
        return root;
    }

    private void rebuildMenu() {
        if (!menuShown) return;
        int x = menuParams.x, y = menuParams.y;
        hideMenu();
        menu = buildMenu(); menuParams = params(880, 1500, x, y);
        wm.addView(menu, menuParams); menuShown = true;
    }
    private void toast(String s) {
        android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show();
    }
    private Button actionBtn(String label, Runnable r) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setBackground(round(0xFF2A3358, 24f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f); lp.setMargins(6, 12, 6, 6);
        b.setLayoutParams(lp); b.setOnClickListener(v -> r.run()); return b;
    }
    private TextView sectionLabel(String s) {
        TextView t = new TextView(this); t.setText(s);
        t.setTextColor(prefs.getInt("theme", THEMES[0])); t.setTextSize(15);
        t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        t.setPadding(0, 22, 0, 6); return t;
    }
    private void addSection(LinearLayout body, String title, String[][] items) {
        body.addView(sectionLabel(title));
        for (String[] it : items) {
            CheckBox c = new CheckBox(this);
            c.setText(it[1]); c.setTextColor(Color.WHITE); c.setTextSize(17);
            c.setChecked(prefs.getBoolean(it[0], false));
            c.setOnCheckedChangeListener((v, on) -> {
                prefs.edit().putBoolean(it[0], on).apply();
                if (preview != null) preview.invalidate();
            });
            body.addView(c);
        }
    }
    private View slider(String label, String key, int min, int max, int def) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(this); tv.setTextColor(Color.WHITE); tv.setTextSize(16);
        int cur = prefs.getInt(key, def);
        tv.setText(label + ": " + cur);
        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min); sb.setProgress(cur - min);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int val = p + min; tv.setText(label + ": " + val);
                prefs.edit().putInt(key, val).apply();
                if (preview != null) preview.invalidate();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                if ("opacity".equals(key)) rebuildMenu();
            }
        });
        row.addView(tv); row.addView(sb); return row;
    }

    @Override public void onDestroy() {
        hideMenu();
        if (floatBtn != null) try { wm.removeView(floatBtn); } catch (Exception ignored) {}
        stopForeground(true);
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
