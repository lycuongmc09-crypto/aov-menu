package com.example.aovmenu;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

/** Mini ESP preview: vẽ giả lập theo đúng toggle đang bật trong menu. */
public class EspPreviewView extends View {
    private final SharedPreferences prefs;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public EspPreviewView(Context c, SharedPreferences p) { super(c); prefs = p; }

    @Override protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        paint.setColor(0xFF141A30); cv.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setColor(0x22FFFFFF); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1f);
        for (int x = 0; x < getWidth(); x += 28) cv.drawLine(x, 0, x, getHeight(), paint);
        for (int y = 0; y < getHeight(); y += 28) cv.drawLine(0, y, getWidth(), y, paint);

        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float bx = cx - 34, by = cy - 52, bw = 68, bh = 104;
        int theme = prefs.getInt("theme", 0xFFE8B93B);

        if (prefs.getBoolean("aimbot", false)) {
            float r = Math.max(10f, prefs.getInt("fov", 120) / 3f);
            paint.setStyle(Paint.Style.STROKE); paint.setColor(theme); paint.setStrokeWidth(2f);
            cv.drawCircle(cx, cy, r, paint);
        }
        if (prefs.getBoolean("espLine", false)) {
            paint.setStyle(Paint.Style.STROKE); paint.setColor(Color.RED); paint.setStrokeWidth(2f);
            cv.drawLine(cx, getHeight(), cx, by + bh, paint);
        }
        paint.setStyle(Paint.Style.FILL); paint.setColor(0xFF5AA9FF);
        cv.drawCircle(cx, by + 16, 13, paint);
        cv.drawRect(cx - 17, by + 28, cx + 17, by + 74, paint);
        if (prefs.getBoolean("espBox", false)) {
            paint.setStyle(Paint.Style.STROKE); paint.setColor(theme); paint.setStrokeWidth(3f);
            cv.drawRect(bx, by, bx + bw, by + bh, paint);
        }
        if (prefs.getBoolean("espHealth", true)) {
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.BLACK);
            cv.drawRect(bx, by - 12, bx + bw, by - 5, paint);
            paint.setColor(0xFF33EE66); cv.drawRect(bx, by - 12, bx + bw * 0.72f, by - 5, paint);
        }
        if (prefs.getBoolean("espName", true)) {
            paint.setColor(Color.WHITE); paint.setTextSize(22f); paint.setTextAlign(Paint.Align.CENTER);
            cv.drawText("Valhein", cx, by - 20, paint);
        }
        paint.setTextAlign(Paint.Align.LEFT); paint.setTextSize(18f);
        StringBuilder sb = new StringBuilder();
        if (prefs.getBoolean("mapHack", false)) sb.append("Map ");
        if (prefs.getBoolean("skin", false)) sb.append("Skin ");
        if (prefs.getBoolean("speed", false)) sb.append("Speed ");
        if (prefs.getBoolean("noCd", false)) sb.append("NoCD ");
        if (sb.length() > 0) { paint.setColor(theme); cv.drawText(sb.toString().trim(), 8, getHeight() - 8, paint); }
    }
}
