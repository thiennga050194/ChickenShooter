package com.example.chickenshooter.ui.theme;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Paint.FontMetrics;
import android.graphics.RectF;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.example.chickenshooter.R;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressLint("ViewConstructor")
public class GameView extends SurfaceView implements Runnable {

    private Thread thread;
    private boolean isPlaying;
    private boolean isGameOver = false;
    private final Background background;
    private final Player player;
    private final List<Bullet> bullets = new CopyOnWriteArrayList<>();
    private final List<Chicken> chickens = new CopyOnWriteArrayList<>();
    private final List<ItemBullet> itemBullets = new CopyOnWriteArrayList<>();
    private final List<ExplosionImage> explosions = new CopyOnWriteArrayList<>();

    // Rage
    private final float maxRage = 100f;
    private float rage = 0f;

    private SoundManager soundManager;
    private Joystick joystick;

    private final Paint paint;
    private final SurfaceHolder holder;
    private final Random random = new Random();

    private int score = 0;
    private int currentBulletType = 0;
    private int bulletLevel = 20;
    private int itemCooldown = 0;

    private long startTime = 0;
    private long lastSpeedIncreaseTime = 0;
    private float speedMultiplier = 1.0f;
    private boolean showSpeedUpText = false;
    private long speedUpDisplayTime = 0;

    // UI areas
    private RectF retryButton, exitButton;
    private RectF rageButton; // bounding box of circular button

    // Paints
    private final Paint buttonPaint;
    private final Paint buttonTextPaint;
    private final Paint scorePaint;
    private final Paint ragePaint;
    private final Paint rageBarPaint;
    private final Paint rageBorderPaint;
    private final Paint rageButtonPaint;

    private int scoreX;
    private int scoreY;
    private int rageX;
    private int rageY;

    private float currentVolume = 1.0f;

    // small guard to avoid double-subtraction
    private boolean rageActionLocked = false;

    public GameView(Context context, int playerRes, float volume) {
        super(context);
        holder = getHolder();
        paint = new Paint();

        background = new Background(context);
        player = new Player(context, playerRes);

        // Buttons
        buttonPaint = new Paint();
        buttonPaint.setColor(Color.argb(100,0,0,0));
        buttonPaint.setStyle(Paint.Style.FILL);

        buttonTextPaint = new Paint();
        buttonTextPaint.setColor(Color.WHITE);
        buttonTextPaint.setTextSize(60);
        buttonTextPaint.setTextAlign(Paint.Align.CENTER);
        buttonTextPaint.setAntiAlias(true);

        // Score paint
        scorePaint = new Paint();
        scorePaint.setColor(Color.GREEN);
        scorePaint.setTextSize(60);
        scorePaint.setFakeBoldText(true);
        scorePaint.setShadowLayer(5, 3, 3, Color.BLACK);
        scorePaint.setAntiAlias(true);

        // Rage text paint
        ragePaint = new Paint();
        ragePaint.setColor(Color.RED);
        ragePaint.setTextSize(60);
        ragePaint.setFakeBoldText(true);
        ragePaint.setAntiAlias(true);

        // Rage bar paints
        rageBarPaint = new Paint();
        rageBarPaint.setStyle(Paint.Style.FILL);
        rageBarPaint.setAntiAlias(true);
        rageBarPaint.setColor(Color.MAGENTA);

        rageBorderPaint = new Paint();
        rageBorderPaint.setStyle(Paint.Style.STROKE);
        rageBorderPaint.setStrokeWidth(4);
        rageBorderPaint.setAntiAlias(true);
        rageBorderPaint.setColor(Color.WHITE);

        // Rage button paint
        rageButtonPaint = new Paint();
        rageButtonPaint.setStyle(Paint.Style.FILL);
        rageButtonPaint.setAntiAlias(true);

        currentVolume = volume;
        soundManager = new SoundManager(context);
        soundManager.setVolume(currentVolume);
    }

    public Player getPlayer() { return player; }

    @Override
    public void run() {
        // wait until surface valid
        while (!holder.getSurface().isValid()) {
            try { Thread.sleep(30); } catch (InterruptedException ignored) {}
        }

        // main loop
        while (isPlaying) {
            if (!isGameOver) update();
            draw();
            sleep();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // joystick sized to screen
        float baseRadius = w * 0.1f;
        float hatRadius = w * 0.05f;
        float centerX = w * 0.15f;
        float centerY = h * 0.9f;
        joystick = new Joystick(centerX, centerY, baseRadius, hatRadius);


        float radius = Math.min(w, h) * 0.05f;
        float cx = w*0.15f;
        float cy = h*0.82f;
        rageButton = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

        // HUD positions (computed once)
        scoreX = (int)(w * 0.05f);
        scoreY = (int)(h * 0.05f);

        rageX = (int)(w * 0.05f);
        rageY = (int)(h * 0.05f)+70;

        //tọa độ bắt đầu
        player.x = w / 2f - player.width / 2f;
        player.y = h - player.height - (int)(h * 0.08f);
    }

    private synchronized void update() {
        float moveSpeed = getWidth() * 0.04f;
        if (joystick != null) {
            player.x += joystick.getActuatorX() * moveSpeed;
            player.y += joystick.getActuatorY() * moveSpeed;
        }
        player.x = Math.max(0, Math.min(player.x, getWidth() - player.width));
        player.y = Math.max(0, Math.min(player.y, getHeight() - player.height));

        // bắn đạn tự động
        /*
        // Hướng bắn của nhân vật (ví dụ: joystick hoặc góc quay)
        if (random.nextInt(8) == 0) {
        float dirX = (float) Math.cos(Math.toRadians(360));
        float dirY = (float) Math.sin(Math.toRadians(360));

        float bulletStartX = player.x + player.width / 2f;
        float bulletStartY = player.y + player.height / 2f;

        float speed = 25f;
        float spread = 10f; // độ tỏa

         for (int i = 0; i < bulletLevel; i++) {
             // mỗi viên đạn lệch đi 1 góc nhỏ
             float angleOffset = (i - bulletLevel / 2f) * spread;
             float angle = (float) Math.atan2(dirY, dirX) + (float) Math.toRadians(angleOffset);

             float vx = (float) Math.cos(angle) * speed;
             float vy = (float) Math.sin(angle) * speed;

             Bullet b = new Bullet(getContext(), bulletStartX, bulletStartY, currentBulletType);
              b.vx =vx;
             b.vy = (float ) vy;
             bullets.add(b);

             for (Bullet b : bullets) {
                 b.update();
                 b.x += b.vx;
                 b.y += b.vy;
                 if (b.y < -50 || b.x < -50 || b.x > getWidth() + 50) bullets.remove(b);
             }
         }}

        */

        if (random.nextInt(8) == 0) {
            float bulletStartX = player.x + player.width / 2f - 5;
            float bulletStartY = player.y-2;
            float spacing = getWidth() * 0.03f;

            for (int i = 0; i < bulletLevel; i++) {
                float offset = (i - bulletLevel / 2f) * spacing;
                Bullet b = new Bullet(getContext(), (int)(bulletStartX + offset), (int)bulletStartY, currentBulletType);
                if (bulletLevel >= 3) {
                    if (i < bulletLevel / 2) b.vx = -1;
                    else if (i > bulletLevel / 2) b.vx = 1;
                }
                bullets.add(b);
            }
        }
//update đạn
        for (Bullet b : bullets) {
            b.update();
            b.x += b.vx;
            if (b.y < -50 || b.x < -50 || b.x > getWidth() + 50) bullets.remove(b);
        }

        // spawn chickens
        if (random.nextInt(4) == 0) {
            int screenWidth = getWidth();
            Chicken c = new Chicken(getContext(), random.nextInt(Math.max(1, screenWidth - 200)), -200);
            c.setSpeed(c.getBaseSpeed() * speedMultiplier);
            chickens.add(c);
        }

        // cập nhạt chickens
        for (Chicken c : chickens) {
            c.updateTowards(player);
            if (c.y > getHeight()) chickens.remove(c);
            if (c.collidesWith(player)) {
                isGameOver = true;
                createGameOverButtons();
                if (soundManager != null) soundManager.stopLoopSound();
            }
        }

        // va chạm: bullets & chickens
        for (Bullet b : bullets) {
            for (Chicken c : chickens) {
                if (b.collidesWith(c)) {
                    bullets.remove(b);
                    chickens.remove(c);
                    score += 10;
                    rage = Math.min(maxRage, rage + 10f);
                    explosions.add(new ExplosionImage(getContext(), R.drawable.no, c.x + c.width/2f, c.y + c.height/2f, getWidth()));
                    if (random.nextInt(100) < 30 && itemCooldown == 0) {
                        int type = random.nextInt(5);
                        itemBullets.add(new ItemBullet(getContext(), (float)c.getX(), (float)c.getY(), type));
                        itemCooldown = 150;
                    }
                }
            }
        }

        // explosions update
        for (ExplosionImage e : explosions) {
            e.update();
            if (e.isFinished()) explosions.remove(e);
        }

        // items update
        if (itemCooldown > 0) itemCooldown--;
        for (ItemBullet it : itemBullets) {
            it.update();
            if (it.y > getHeight()) itemBullets.remove(it);
            if (it.collidesWith(player)) {
                soundManager.playSoundOnce(R.raw.haha);
                if (it.type == currentBulletType) {
                    bulletLevel = Math.min(bulletLevel + 1, 30);
                } else {
                    currentBulletType = it.type;
                    itemBullets.remove(it);
                    bulletLevel=1;// rếset đạn về mức 1
                }
            }
        }

        // speed up logic
        long now = System.currentTimeMillis();
        if (startTime == 0) startTime = now;
        //muoiwf giây tăng 1 lần
        if (now - lastSpeedIncreaseTime >= 10000) {
            //tối đa 6 lần tốc ban đầu,mỗi lần tằng 0.1f
            if (speedMultiplier < 6.0f) {
                speedMultiplier += 0.2f;
                showSpeedUpText = true;
                speedUpDisplayTime = now;
                for (Chicken c : chickens) {
                    c.setSpeed(c.getBaseSpeed() * speedMultiplier);
                }
                lastSpeedIncreaseTime = now;
            }
        }
    }


    private void draw() {
        if (!holder.getSurface().isValid()) return;
        Canvas canvas = holder.lockCanvas();
        if (canvas == null) return;


        canvas.drawBitmap(background.getScaledBitmap(getWidth(), getHeight()), 0, 0, paint);
        player.draw(canvas, paint);

        for (Bullet b : bullets) b.draw(canvas, paint);
        for (Chicken c : chickens) c.draw(canvas, paint);
        for (ItemBullet it : itemBullets) it.draw(canvas, paint);
        for (ExplosionImage e : explosions) e.draw(canvas);

        canvas.drawText("Điểm: " + score, (float)scoreX, (float)scoreY, scorePaint);

        // Rage label and bar
        float ragePercent = rage / maxRage;
        canvas.drawText("Nộ", (float)rageX, (float)rageY, ragePaint);

        float textWidth = ragePaint.measureText("Nộ");
        float spacing =40;
        float barLeft = rageX + textWidth + spacing;
        float barRight = getWidth() * 0.95f;
        float barTop = rageY-10;
        float barBottom = rageY-40;

        canvas.drawRect(barLeft, barTop, barRight, barBottom, rageBorderPaint);
        float fillRight = barLeft + (barRight - barLeft) * ragePercent;
        canvas.drawRect(barLeft, barTop, fillRight, barBottom, rageBarPaint);

        // Rage circular button (draw only if rageButton assigned)
        if (rageButton != null) {
            float cx = rageButton.centerX();
            float cy = rageButton.centerY();
            float radius = rageButton.width() / 2f;

            // choose color based on availability and active state
            if (rage >= 50f) rageButtonPaint.setColor(Color.MAGENTA);
            else rageButtonPaint.setColor(Color.GRAY);

            // simple active flash when pressed
            if (rageActionLocked) {
                rageButtonPaint.setColor(Color.CYAN);
            }

            canvas.drawCircle(cx, cy, radius, rageButtonPaint);

            // draw border
            Paint border = new Paint();
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(6);
            border.setColor(Color.WHITE);
            border.setAntiAlias(true);
            canvas.drawCircle(cx, cy, radius, border);


            Paint labelPaint = new Paint(buttonTextPaint);
            labelPaint.setTextAlign(Paint.Align.CENTER);

            labelPaint.setTextSize(radius * 0.45f);
            FontMetrics fm = labelPaint.getFontMetrics();
            float textOffset = (fm.descent + fm.ascent) / 2f;
            canvas.drawText("Nộ", cx, cy - textOffset, labelPaint);
        }

        //
        if (showSpeedUpText) {
            paint.setColor(Color.YELLOW);
            paint.setTextSize(30);
            canvas.drawText("⚡ GÀ TĂNG TỐC! ⚡", getWidth() /3f, getHeight() / 2f - 100, paint);
        }
        //
        if (isGameOver) drawGameOverScreen(canvas);

        // draw joystick on top
        if (joystick != null) joystick.draw(canvas);

        holder.unlockCanvasAndPost(canvas);
    }
//
    private void drawGameOverScreen(Canvas canvas) {
        Paint overlay = new Paint();
        overlay.setColor(Color.argb(180, 0, 0, 0));
        canvas.drawRect(0, 0, getWidth(), getHeight(), overlay);

        paint.setColor(Color.RED);
        paint.setTextSize(120);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("GAME OVER", getWidth()/2f, getHeight()/2f - 200, paint);

        paint.setColor(Color.WHITE);
        paint.setTextSize(70);
        canvas.drawText("Điểm: " + score, getWidth()/2f, getHeight()/2f - 100, paint);

        if (retryButton != null && exitButton != null) {
            canvas.drawRoundRect(retryButton, 40, 40, buttonPaint);
            canvas.drawRoundRect(exitButton, 40, 40, buttonPaint);
            canvas.drawText("CHƠI LẠI", retryButton.centerX(), retryButton.centerY() + 20, buttonTextPaint);
            canvas.drawText("THOÁT", exitButton.centerX(), exitButton.centerY() + 20, buttonTextPaint);
        }
    }
//
    private void createGameOverButtons() {
        int bw = (int)(getWidth() * 0.35f);
        int bh = (int)(getHeight() * 0.08f);
        int cx = getWidth()/2;
        int cy = getHeight()/2 + 50;
        retryButton = new RectF(cx - bw - 20, cy, cx - 20, cy + bh);
        exitButton = new RectF(cx + 20, cy, cx + bw + 20, cy + bh);
    }
//
    private void sleep() {
        try { Thread.sleep(17); } catch (InterruptedException ignored) {}
    }
//
    @Override
    public boolean onTouchEvent(MotionEvent event) {
  //
        float x = event.getX(), y = event.getY();
       //
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // joystick priority
                if (joystick != null && joystick.isPressed(x, y)) {
                    joystick.setPressed(true);
                    joystick.setActuator(x, y);
                    return true;
                }

                //
                if (isGameOver) {
                    if (retryButton != null && retryButton.contains(x, y)) resetGame();
                    else if (exitButton != null && exitButton.contains(x, y)) System.exit(0);
                    return true;
                }

                // rage button (circular hit test)
                if (rageButton != null) {
                    float cx = rageButton.centerX();
                    float cy = rageButton.centerY();
                    float radius = rageButton.width()/2f;
                    float dx = x - cx;
                    float dy = y - cy;
                    if (dx*dx + dy*dy <= radius*radius && rage >= 50f && !rageActionLocked) {

                        rageActionLocked = true;

                        triggerRageBomb();
                        return true;
                    }
                }

                // dị chuyển trực tiếp ấn màn hình
         /*       if (!isGameOver) {
                    player.x = x - player.width/2f;
                    player.y = y - player.height/2f;
                }  */
                break;


            case MotionEvent.ACTION_MOVE:
                if (joystick != null && joystick.getIsPressed()) joystick.setActuator(x, y);
              // di chuyên ấn màn hình
                /*  else if (!isGameOver) {
                    player.x = x - player.width/2f;
                    player.y = y - player.height/2f;
                } */
                break;

            case MotionEvent.ACTION_UP:
                if (joystick != null) {
                    joystick.setPressed(false);
                    joystick.resetActuator();
                }
                // unlock rage action on finger up
                rageActionLocked = false;
                break;
        }
        return true;
    }
//
    private synchronized void triggerRageBomb() {
        if (rage < 25f) return;
        // subtract once
        rage = Math.max(0f, rage - 25f);

        // clear chickens, play sound, create fullscreen explosion, vibrate
        chickens.clear();
        if (soundManager != null) soundManager.playSoundOnce(R.raw.bomb);
        explosions.add(ExplosionImage.createFullScreen(getContext(), R.drawable.no, getWidth(), getHeight()));

        Vibrator vibrator = (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(500);
            }
        }
    }
//
    private synchronized void clearAllObjects() {
        bullets.clear();
        chickens.clear();
        itemBullets.clear();
        explosions.clear();
    }
//
    public synchronized void resetGame() {
        clearAllObjects();
        player.x = getWidth() / 2f - player.width / 2f;
        player.y = getHeight() - player.height - 100;
        score = 0;
        rage = 0;
        bulletLevel = 1;
        currentBulletType = 0;
        speedMultiplier = 1.0f;
        startTime = System.currentTimeMillis();
        lastSpeedIncreaseTime = startTime;
        isGameOver = false;
        rageActionLocked = false;

        //
        scoreY = (int)(getHeight() * 0.05f);
        scoreX = (int)(getWidth() * 0.05f);
        rageY = (int)(getHeight() * 0.08f);
        rageX = (int)(getWidth() * 0.05f);

        if (soundManager != null) soundManager.setVolume(currentVolume);
    }
//
    public void resume() {
        if (!isPlaying) {
            isPlaying = true;
            thread = new Thread(this);
            thread.start();
        }
        if (soundManager == null) soundManager = new SoundManager(getContext());
        soundManager.setVolume(currentVolume);
    }
//
    public void pause() {
        isPlaying = false;
        if (soundManager != null) soundManager.release();
        try { if (thread != null) thread.join(); } catch (InterruptedException ignored) {}
    }
//
    public void setVolume(float volume) {
        currentVolume = Math.max(0f, Math.min(1f, volume));
        if (soundManager != null) soundManager.setVolume(currentVolume);
    }
}
