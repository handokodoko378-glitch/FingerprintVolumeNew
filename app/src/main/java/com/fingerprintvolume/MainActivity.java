package com.fingerprintvolume;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.media.AudioManager;

public class MainActivity extends Activity {

    private WindowManager windowManager;
    private View floatingButton;
    private AudioManager audioManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 45, 35, 35);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Fingerprint Volume V2");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);

        TextView description = new TextView(this);
        description.setText(
            "Pengatur volume POCO F4\n\n" +
            "Tes tombol melayang dan pemeriksaan gestur fingerprint."
        );
        description.setTextSize(16);
        description.setTextColor(Color.DKGRAY);
        description.setPadding(0, 25, 0, 25);

        Button enableButton = new Button(this);
        enableButton.setText("Aktifkan Tombol Melayang");

        enableButton.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(intent);
            } else {
                showFloatingButton();
            }
        });

        Button volumeButton = new Button(this);
        volumeButton.setText("Tes Panel Volume");
        volumeButton.setOnClickListener(v -> showVolumePanel());

        Button fingerprintButton = new Button(this);
        fingerprintButton.setText("Tes Fingerprint V2");
        fingerprintButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, FingerprintTestActivity.class);
            startActivity(intent);
        });

        layout.addView(title);
        layout.addView(description);
        layout.addView(enableButton);
        layout.addView(volumeButton);
        layout.addView(fingerprintButton);

        setContentView(layout);
    }

    private void showVolumePanel() {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_SAME,
            AudioManager.FLAG_SHOW_UI
        );
    }

    private void showFloatingButton() {
        if (floatingButton != null) return;

        Button button = new Button(this);
        button.setText("VOL");
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(Color.rgb(35, 110, 220))
        );

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20;
        params.y = 300;

        button.setOnTouchListener(new View.OnTouchListener() {
            private int startX;
            private int startY;
            private float touchX;
            private float touchY;
            private boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (event.getRawX() - touchX);
                        int dy = (int) (event.getRawY() - touchY);

                        if (Math.abs(dx) > 8 || Math.abs(dy) > 8) {
                            moved = true;
                        }

                        params.x = startX + dx;
                        params.y = startY + dy;
                        windowManager.updateViewLayout(button, params);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            showVolumePanel();
                        }
                        return true;
                }
                return false;
            }
        });

        floatingButton = button;
        windowManager.addView(floatingButton, params);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (floatingButton != null) {
            windowManager.removeView(floatingButton);
            floatingButton = null;
        }
    }
}
