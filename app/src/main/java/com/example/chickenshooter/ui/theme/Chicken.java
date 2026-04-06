package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.DisplayMetrics;

import com.example.chickenshooter.R;

import java.util.Random;

public class Chicken {
    public float x, y;
    public int width, height;
    private float speed;
    private final float baseSpeed;
    private Bitmap bitmap; // bỏ final để clear() được
    private long dp = 0; // thời gian đổi hướng
    private boolean isActive = true; // trạng thái hoạt động

    public Chicken(Context context, float x, float y) {
        this.x = x;
        this.y = y;

        // 📱 Lấy kích thước màn hình
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int screenWidth = dm.widthPixels;

        // 🎨 Danh sách ảnh gà hoặc quái vật
        int[] img = {
                R.drawable.vatcan,
                R.drawable.smileblue,
                R.drawable.smilegreen,
                R.drawable.smilered,
                R.drawable.smileviolet
        };

        // 🎲 Chọn ngẫu nhiên 1 ảnh
        Random random = new Random();
        int ck = img[random.nextInt(img.length)];

        // 🖼️ Tạo bitmap gốc
        Bitmap tempBitmap = BitmapFactory.decodeResource(context.getResources(), ck);

        // 🧮 Giữ nguyên tỉ lệ hình
        this.width = (int) (screenWidth * 0.13f);
        float aspectRatio = (float) tempBitmap.getHeight() / tempBitmap.getWidth();
        this.height = (int) (this.width * aspectRatio);

        // 🔹 Scale ảnh
        bitmap = Bitmap.createScaledBitmap(tempBitmap, width, height, true);

        // ⚡ Tốc độ rơi cơ bản
        baseSpeed = 50 + random.nextInt(5);
        this.speed = baseSpeed;
    }

    public void update() {
        y += speed;
    }

    public void updateTowards(Player player) {
        y += speed;
        long now = System.currentTimeMillis();
        if (now - dp > 1) {
            float dx = (player.x + player.width / 2f) - (x + width / 2f);
            if (Math.abs(dx) > 10f) {
                x += Math.signum(dx) * speed * 0.3f;
            }
            dp = now;
        }
    }

    public void draw(Canvas canvas, Paint paint) {
        if (isActive && bitmap != null)
            canvas.drawBitmap(bitmap, x, y, paint);
    }

    public boolean collidesWith(Bullet b) {
        return x < b.x + b.width &&
                x + width > b.x &&
                y < b.y + b.height &&
                y + height > b.y;
    }

    public boolean collidesWith(Player p) {
        return x < p.x + p.width &&
                x + width > p.x &&
                y < p.y + p.height &&
                y + height > p.y;
    }

    public float getBaseSpeed() { return baseSpeed; }
    public void setSpeed(float newSpeed) { this.speed = newSpeed; }

    public float getX() { return x; }
    public float getY() { return y; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }

}
