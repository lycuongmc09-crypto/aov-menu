package com.example.aovmenu;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Entry activity: xin quyền overlay + bật/tắt OverlayService. Chỉ UI mẫu, không can thiệp game. */
public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        TextView t = new TextView(this);
        t.setText("AOV Menu Demo (UI giả lập)\nKhông inject / không đọc bộ nhớ game.");
        root.addView(t);
        Button b1 = new Button(this); b1.setText("Cấp quyền hiển thị trên màn hình");
        b1.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()))));
        Button b2 = new Button(this); b2.setText("Bật Overlay");
        b2.setOnClickListener(v -> startService(new Intent(this, OverlayService.class)));
        Button b3 = new Button(this); b3.setText("Tắt Overlay");
        b3.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        root.addView(b1); root.addView(b2); root.addView(b3);
        setContentView(root);
    }
}
