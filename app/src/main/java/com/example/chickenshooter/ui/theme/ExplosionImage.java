package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

public class ExplosionImage {
    private Bitmap bitmap;
    public float x, y;
    private int frame = 0;
    private final int maxFrame = 3;

    // Constructor bình thường
    public ExplosionImage(Context context, int resId, float x, float y, float screenWidth) {
        Bitmap original = BitmapFactory.decodeResource(context.getResources(), resId);
        float targetWidth = screenWidth * 0.2f;
        float scale = targetWidth / original.getWidth();
        float targetHeight = original.getHeight() * scale;
        bitmap = Bitmap.createScaledBitmap(original, (int) targetWidth, (int) targetHeight, true);
        this.x = x - bitmap.getWidth()/2f;
        this.y = y - bitmap.getHeight()/2f;
    }

    // Factory method tĩnh cho full màn
    public static ExplosionImage createFullScreen(Context context, int resId, float screenWidth, float screenHeight) {
        ExplosionImage e = new ExplosionImage(); // private constructor
        Bitmap original = BitmapFactory.decodeResource(context.getResources(), resId);
        e.bitmap = Bitmap.createScaledBitmap(original, (int)screenWidth, (int)screenHeight, true);
        e.x = 0;
        e.y = 0;
        return e;
    }

    // Private constructor rỗng để factory method dùng
    private ExplosionImage() {}

    public void update() { frame++; }
    public void draw(Canvas canvas) { canvas.drawBitmap(bitmap, x, y, null); }
    public boolean isFinished() { return frame > maxFrame; }
}
