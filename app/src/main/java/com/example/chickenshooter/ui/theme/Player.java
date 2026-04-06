package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.view.WindowManager;

public class Player {
    public float x, y;
    public int width, height;
    private int screenWidth, screenHeight;
    private Bitmap bitmap;

    public Player(Context context, int drawableRes) {
        // 🔹 Lấy kích thước màn hình
        DisplayMetrics metrics = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null && wm.getDefaultDisplay() != null) {
            wm.getDefaultDisplay().getMetrics(metrics);
        }
        screenWidth = metrics.widthPixels;
        screenHeight = metrics.heightPixels;

        // 🔹 Load ảnh gốc nhân vật
        Bitmap temp = BitmapFactory.decodeResource(context.getResources(), drawableRes);

        // 🔹 Giữ nguyên tỉ lệ ảnh gốc
        float aspectRatio = (float) temp.getHeight() / temp.getWidth();

        // Nhân vật chiếm khoảng 15% chiều rộng màn hình
        width = (int) (screenWidth * 0.25f);
        height = (int) (width * aspectRatio);

        // 🔹 Scale ảnh theo đúng tỉ lệ
        bitmap = Bitmap.createScaledBitmap(temp, width, height, true);

        // 🔹 Đặt vị trí ban đầu ở giữa dưới màn hình
        x = screenWidth / 2f - width / 2f;
        y = screenHeight - height - (screenHeight * 0.05f);
    }

    public void draw(Canvas canvas, Paint paint) {
        canvas.drawBitmap(bitmap, x, y, paint);
    }

    public void move(float dx, float dy) {
        x += dx;
        y += dy;

        // 🔹 Giữ nhân vật trong màn hình
        if (x < 0) x = 0;
        if (x + width > screenWidth) x = screenWidth - width;
        if (y < 0) y = 0;
        if (y + height > screenHeight) y = screenHeight - height;
    }

    // Getter cho vị trí (để kiểm tra va chạm)
    public float getX() { return x; }
    public float getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
