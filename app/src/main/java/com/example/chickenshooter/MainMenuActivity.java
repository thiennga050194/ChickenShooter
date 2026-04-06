package com.example.chickenshooter;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    private ImageView playerImage;
    private int currentPlayerIndex = 0;
    private final int[] img = {
            R.drawable.b52,
            R.drawable.phico,
            R.drawable.phithuyen
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);

        // Ánh xạ view
        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnExit = findViewById(R.id.btnExit);
        Button btnRules = findViewById(R.id.btnRules);
        Button btnPrevPlayer = findViewById(R.id.btnPrevPlayer);
        Button btnNextPlayer = findViewById(R.id.btnNextPlayer);

        SeekBar volumeSeekBar = findViewById(R.id.volumeSeekBar);
        playerImage = findViewById(R.id.playerImage);

        // Hiển thị player đầu tiên
        updatePlayerImage();

        // Nút bắt đầu chơi
        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(MainMenuActivity.this, GameActivity.class);
            // Có thể truyền player đã chọn vào GameActivity nếu cần
            startActivity(intent);
        });

        // Nút thoát
        btnExit.setOnClickListener(v -> finishAffinity());


        // Nút chọn player
        btnPrevPlayer.setOnClickListener(v -> {
            currentPlayerIndex--;
            if (currentPlayerIndex < 0) currentPlayerIndex = img.length - 1;
            updatePlayerImage();
        });

        btnNextPlayer.setOnClickListener(v -> {
            currentPlayerIndex++;
            if (currentPlayerIndex >= img.length) currentPlayerIndex = 0;
            updatePlayerImage();
        });

        // Nút âm thanh
        volumeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                Toast.makeText(MainMenuActivity.this, "Âm lượng: " + progress + "%", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void updatePlayerImage() {
        playerImage.setImageResource(img[currentPlayerIndex]);
    }

}
