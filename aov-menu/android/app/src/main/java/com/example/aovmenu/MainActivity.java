package com.example.aovmenu;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView statusText;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(56, 72, 56, 56);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF141A30, 0xFF0B0E1A});
        root.setBackground(bg);

        TextView logo = text("AOV", 44, 0xFFE8B93B, true);
        TextView name = text("AOV MENU", 26, Color.WHITE, true);
        TextView desc = text("Overlay UI độc lập — kéo nút nổi AOV, mở menu, "
                + "bật/tắt các mục giả lập ESP / Aimbot / Map / Skin / Speed / NoCD.\n"
                + "Không can thiệp vào game của bạn.", 15, 0xFFB9C0DE, false);
        desc.setGravity(Gravity.CENTER);
        statusText = text("", 16, Color.WHITE, true);
        statusText.setPadding(0, 36, 0, 24);

        Button btnPerm = btn("1. Cấp quyền hiển thị trên màn hình", 0xFF2A3358);
        btnPerm.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        Button btnStart = btn("2. Bắt đầu Overlay", 0xFFE8B93B);
        btnStart.setTextColor(0xFF151515);
        btnStart.setOnClickListener(v -> startOverlay(false));
        Button btnOpen = btn("Mở lại menu", 0xFF2A3358);
        btnOpen.setOnClickListener(v -> startOverlay(true));
        Button btnStop = btn("Dừng Overlay", 0xFF53303A);
        btnStop.setOnClickListener(v -> { stopService(new Intent(this, OverlayService.class)); refresh(); });

        root.addView(logo); root.addView(name); root.addView(desc); root.addView(statusText);
        root.addView(btnPerm); root.addView(btnStart); root.addView(btnOpen); root.addView(btnStop);
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        boolean ok = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
        statusText.setText(ok ? "● Quyền overlay: ĐÃ CẤP — bấm Bắt đầu"
                              : "● Quyền overlay: CHƯA CẤP — bấm nút 1");
        statusText.setTextColor(ok ? 0xFF4ADE80 : 0xFFF87171);
    }

    private void startOverlay(boolean openMenu) {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Hãy cấp quyền hiển thị trên màn hình trước", Toast.LENGTH_LONG).show();
            return;
        }
        Intent i = new Intent(this, OverlayService.class);
        if (openMenu) i.setAction(OverlayService.ACTION_OPEN_MENU);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        Toast.makeText(this, "AOV Menu đang chạy — kéo nút AOV trên màn hình", Toast.LENGTH_SHORT).show();
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        return t;
    }
    private Button btn(String s, int bgColor) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        GradientDrawable d = new GradientDrawable(); d.setColor(bgColor); d.setCornerRadius(36f);
        b.setBackground(d);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 150);
        p.setMargins(0, 18, 0, 0); b.setLayoutParams(p); b.setAllCaps(false);
        return b;
    }
}
