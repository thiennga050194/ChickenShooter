package com.example.chickenshooter.ui.theme;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Joystick {
    private float centerX, centerY; // Tâm joystick
    private float baseRadius, hatRadius; // Bán kính vòng ngoài và núm điều khiển
    private float actuatorX, actuatorY; // Độ kéo theo trục X/Y
    private boolean isPressed = false;
    private Paint basePaint, hatPaint;

    public Joystick(float centerX, float centerY, float baseRadius, float hatRadius) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.baseRadius = baseRadius;
        this.hatRadius = hatRadius;

        basePaint = new Paint();
        basePaint.setColor(Color.GRAY);
        basePaint.setAlpha(150);

        hatPaint = new Paint();
        hatPaint.setColor(Color.CYAN);
        hatPaint.setAlpha(200);
    }

    public void draw(Canvas canvas) {
        // Vẽ vòng ngoài
        canvas.drawCircle(centerX, centerY, baseRadius, basePaint);
        // Vẽ núm điều khiển
        canvas.drawCircle(centerX + actuatorX * baseRadius, centerY + actuatorY * baseRadius, hatRadius, hatPaint);
    }

    public void update() {
        // không cần gì thêm ở đây cho joystick đơn giản
    }

    public boolean isPressed(float x, float y) {
        double dist = Math.sqrt(Math.pow(centerX - x, 2) + Math.pow(centerY - y, 2));
        return dist < baseRadius;
    }

    public void setPressed(boolean pressed) {
        this.isPressed = pressed;
    }

    public boolean getIsPressed() {
        return isPressed;
    }

    public void setActuator(float x, float y) {
        float deltaX = x - centerX;
        float deltaY = y - centerY;
        float deltaDistance = (float) Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));

        if (deltaDistance < baseRadius) {
            actuatorX = deltaX / baseRadius;
            actuatorY = deltaY / baseRadius;
        } else {
            actuatorX = deltaX / deltaDistance;
            actuatorY = deltaY / deltaDistance;
        }
    }

    public void resetActuator() {
        actuatorX = 0;
        actuatorY = 0;
    }

    public float getActuatorX() {
        return actuatorX;
    }

    public float getActuatorY() {
        return actuatorY;
    }
}
