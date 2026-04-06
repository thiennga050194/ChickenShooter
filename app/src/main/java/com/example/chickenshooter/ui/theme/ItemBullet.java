package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.example.chickenshooter.R;

public class ItemBullet {
    public float x, y;
    public int width, height;
    private float speed;
    public int type; // Loại đạn
    private Bitmap bitmap;
    private boolean isActive = true; // trạng thái hoạt động

    public ItemBullet(Context context, float x, float y, int type) {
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

        // 🔹 Xác định loại ảnh
        int resId;
        switch (type) {
            case 1: resId = R.drawable.tenlua; break;
            case 2: resId = R.drawable.tenlua1; break;
            case 3: resId = R.drawable.tenlua2; break;
            case 4: resId = R.drawable.light; break;
            default: resId = R.drawable.dan; break;
        }

        // 🔹 Load ảnh gốc
        Bitmap temp = BitmapFactory.decodeResource(context.getResources(), resId);

        // 🔹 Giữ đúng tỉ lệ gốc của viên đạn
        float aspectRatio = (float) temp.getHeight() / temp.getWidth();

        // Viên đạn chiếm ~5% chiều rộng màn hình
        this.width = (int) (screenWidth * 0.05f);
        this.height = (int) (width * aspectRatio);

        // 🔹 Tốc độ rơi theo tỉ lệ màn hình
        this.speed = screenHeight * 0.06f;

        // 🔹 Tạo bitmap đã scale
        bitmap = Bitmap.createScaledBitmap(temp, width, height, true);
    }

    public void update() {
        y += speed;
    }

    public void draw(Canvas canvas, Paint paint) {
        if (isActive && bitmap != null)
            canvas.drawBitmap(bitmap, x, y, paint);
    }

    public boolean collidesWith(Player p) {
        return x < p.x + p.width &&
                x + width > p.x &&
                y < p.y + p.height &&
                y + height > p.y;
    }


}
