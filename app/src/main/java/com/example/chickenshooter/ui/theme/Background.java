package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.example.chickenshooter.R;

import java.util.Random;

public class Background {
    private final Bitmap bitmap;
    public Background(Context context) {
     // danh sách hình nen
        int[] backgroundIds = {
                R.drawable.thienha1,
                R.drawable.hinhnen,
                R.drawable.thienha2,
                R.drawable.thienha3,
                R.drawable.thienha4,
                R.drawable.hinhnen,
                R.drawable.nen
        };
        Random random =new Random();
        int r =random.nextInt(backgroundIds.length);
        int s =backgroundIds[r];
        // Lấy kích thước thật của màn hình
        DisplayMetrics ms = new DisplayMetrics();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        if (wm != null && wm.getDefaultDisplay() != null) {
            wm.getDefaultDisplay().getMetrics(ms);
        }
        int screenWidth = ms.widthPixels;
        int screenHeight = ms.heightPixels;
        // Load ảnh từ drawable
        Bitmap temp = BitmapFactory.decodeResource(context.getResources(), s);
        // Scale ảnh nền full màn hình
        bitmap = Bitmap.createScaledBitmap(temp, screenWidth, screenHeight, true);
    }

    public Bitmap getScaledBitmap(int screenWidth, int screenHeight) {
        return Bitmap.createScaledBitmap(bitmap, screenWidth, screenHeight, true);
    }

}
