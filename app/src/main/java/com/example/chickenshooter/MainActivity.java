package com.example.chickenshooter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.chickenshooter.ui.theme.GameView;
import com.example.chickenshooter.ui.theme.SoundManager;

public class MainActivity extends AppCompatActivity {

    private final int[] playerImages = {
            R.drawable.b52,
            R.drawable.phico,
            R.drawable.phithuyen
    };
    private int selectedIndex = 0;
    private ImageView playerImageView;
    private SoundManager soundManager;
    private GameView gameView; // thêm vào MainActivity

    private float currentVolume = 1.0f;

    public MainActivity() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        playerImageView = findViewById(R.id.playerImage);
        Button btnPrev = findViewById(R.id.btnPrevPlayer);
        Button btnNext = findViewById(R.id.btnNextPlayer);
        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnRules = findViewById(R.id.btnRules);
        Button btnExit = findViewById(R.id.btnExit);
        SeekBar volumeSeekBar = findViewById(R.id.volumeSeekBar);

        soundManager = new SoundManager(this);
        soundManager.setVolume(currentVolume);

        playerImageView.setImageResource(playerImages[selectedIndex]);

        btnPrev.setOnClickListener(v -> {
            selectedIndex = (selectedIndex - 1 + playerImages.length) % playerImages.length;
            playerImageView.setImageResource(playerImages[selectedIndex]);
        });

        btnNext.setOnClickListener(v -> {
            selectedIndex = (selectedIndex + 1) % playerImages.length;
            playerImageView.setImageResource(playerImages[selectedIndex]);
        });

        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("player", playerImages[selectedIndex]);
            intent.putExtra("volume", currentVolume);
            startActivity(intent);
        });

        btnRules.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("📜 Luật chơi")
                    .setMessage(
                            "🚀 Cách chơi:\n\n" +
                                    "• Điều khiển máy bay bằng cảm ứng hoặc joystick.\n" +
                                    "• Bắn hạ gà để ghi điểm (mỗi con gà: +10 điểm).\n" +
                                    "• Tránh xa gà nó sẽ đuổi theo người chơi, nếu chạm 1 lần sẽ thua.\n" +
                                    "• Ăn vật phẩm để hồ nâng cấp đạn hoặc thay đổi đạn nhưng level đạn sẽ trở về ban đầu.\n\n" +
                                    "🎯 Mục tiêu: Sống sót càng lâu, điểm càng cao!\n\n" +
                                    "Chúc bạn chơi vui! 🐔🔥"
                    )
                    .setPositiveButton("OK", null)
                    .show();
        });

        btnExit.setOnClickListener(v -> finish());
        volumeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float vol = progress / 100f;
                currentVolume = vol;
                // Nếu gameView đang chạy
             //   if (gameView != null) gameView.setVolume(currentVolume);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }
        protected void onDestroy() {
            super.onDestroy();
            if (soundManager != null) soundManager.release(); }
    }
