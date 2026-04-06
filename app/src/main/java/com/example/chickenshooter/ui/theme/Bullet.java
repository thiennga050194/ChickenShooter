package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.example.chickenshooter.R;

public class Bullet {
    public float x, y;
    public int width, height;
    private float speed;
    public int vx = 0; // Hướng ngang (dương = phải, âm = trái)
    private Bitmap bitmap;
    public int type; // 0=red, 1=blue, 2=yellow
    private boolean isActive = true; // trạng thái hoạt động

    public Bullet(Context context, float x, float y, int type) {
        this.x = x;
        this.y = y;
        this.type = type;

        // 🔹 Lấy kích thước màn hình
        DisplayMetrics dm = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null && wm.getDefaultDisplay() != null) {
            wm.getDefaultDisplay().getMetrics(dm);
        }

        int screenWidth = dm.widthPixels;
        int screenHeight = dm.heightPixels;

        // 🔹 Chọn ảnh đạn theo loại
        int resId;
        switch (type) {
            case 1: resId = R.drawable.tenlua;speed = screenHeight * 0.03f; break;
            case 2: resId = R.drawable.tenlua1;speed = screenHeight * 0.025f; break;
            case 3: resId = R.drawable.tenlua2;speed = screenHeight * 0.015f; break;
            case 4: resId = R.drawable.light;speed = screenHeight * 0.011f; break;
            default: resId = R.drawable.dan;speed = screenHeight * 0.010f; break;
        }

        // 🔹 Load ảnh và giữ đúng tỷ lệ gốc
        Bitmap temp = BitmapFactory.decodeResource(context.getResources(), resId);
        float aspectRatio = (float) temp.getHeight() / temp.getWidth();

        // Đạn chiếm khoảng 5% chiều rộng màn hình
        this.width = (int) (screenWidth * 0.05f);
        this.height = (int) (width * aspectRatio);

        // 🔹 Tạo bitmap đã scale theo đúng tỉ lệ
        bitmap = Bitmap.createScaledBitmap(temp, width, height, true);
    }

    public void update() {
        y -= speed;
        x += vx;
        /*
        * bắn theo góc
        x += vx;
        y += vy;
        * */
    }

    public void draw(Canvas canvas, Paint paint) {
        if (isActive && bitmap != null)
            canvas.drawBitmap(bitmap, x, y, paint);
    }

    public boolean collidesWith(Chicken c) {
        return x < c.x + c.width &&
                x + width > c.x &&
                y < c.y + c.height &&
                y + height > c.y;
    }


}
