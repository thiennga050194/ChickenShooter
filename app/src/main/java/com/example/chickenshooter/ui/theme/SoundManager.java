package com.example.chickenshooter.ui.theme;

import android.content.Context;
import android.media.MediaPlayer;

public class SoundManager {
    private final Context context;
    private MediaPlayer loopPlayer;
    private float volume = 1.0f;

    public SoundManager(Context context) {
        this.context = context.getApplicationContext(); // ✅ tránh leak activity
    }

    // 🔊 Điều chỉnh âm lượng (0 → 1)
    public void setVolume(float vol) {
        volume = Math.max(0f, Math.min(1f, vol));
        if (loopPlayer != null) {
            loopPlayer.setVolume(volume, volume);
        }
    }

    // 🎵 Phát nhạc nền lặp lại
    public void playLoopSound(int resId) {
        stopLoopSound(); // dừng nhạc cũ
        loopPlayer = MediaPlayer.create(context, resId);
        if (loopPlayer != null) {
            loopPlayer.setLooping(true);
            loopPlayer.setVolume(volume, volume); // ✅ luôn set volume mới
            loopPlayer.start();
        }
    }

    // ⏸ Dừng nhạc nền
    public void stopLoopSound() {
        if (loopPlayer != null) {
            try {
                if (loopPlayer.isPlaying()) loopPlayer.stop();
            } catch (IllegalStateException ignored) {}
            loopPlayer.release();
            loopPlayer = null;
        }
    }

    // 💥 Phát âm thanh hiệu ứng ngắn (bắn, nổ,...)
    public void playSoundOnce(int resId) {
        MediaPlayer mp = MediaPlayer.create(context, resId);
        if (mp != null) {
            mp.setVolume(volume, volume);
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }

    // 🚫 Giải phóng toàn bộ khi thoát game
    public void release() {
        stopLoopSound();
    }
}
