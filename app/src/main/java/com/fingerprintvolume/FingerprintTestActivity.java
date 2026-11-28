package com.fingerprintvolume;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class FingerprintTestActivity extends Activity {

    private TextView serviceStatus;
    private TextView gestureStatus;
    private TextView eventStatus;

    private int gestureCount = 0;
    private boolean receiverRegistered = false;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String status = intent.getStringExtra(
                FingerprintTestService.EXTRA_STATUS
            );

            String gesture = intent.getStringExtra(
                FingerprintTestService.EXTRA_GESTURE
            );

            boolean available = intent.getBooleanExtra(
                FingerprintTestService.EXTRA_AVAILABLE, false
            );

            gestureStatus.setText(
                "STATUS SENSOR: " + (status == null ? "-" : status)
            );

            if (gesture != null && !gesture.equals("-")) {
                gestureCount++;
                eventStatus.setText(
                    "GESTUR TERDETEKSI: " + gestureCount +
                    "\nHasil terakhir: " + gesture
                );
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 45, 35, 35);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("PENGUJI FINGERPRINT V2");
        title.setTextSize(23);
        title.setTextColor(Color.BLACK);

        serviceStatus = createTextView();
        gestureStatus = createTextView();
        eventStatus = createTextView();

        Button refreshButton = new Button(this);
        refreshButton.setText("Periksa Status Layanan");
        refreshButton.setOnClickListener(v -> refreshStatus());

        TextView instruction = createTextView();
        instruction.setText(
            "CARA PENGUJIAN:\n\n" +
            "1. Aktifkan layanan Fingerprint Volume di Aksesibilitas.\n\n" +
            "2. Kembali ke halaman ini.\n\n" +
            "3. Coba usap sensor fingerprint ke atas atau bawah.\n\n" +
            "4. Perhatikan apakah hasil gestur muncul.\n\n" +
            "Catatan: Ketukan biasa belum tentu dikenali sebagai gestur."
        );

        layout.addView(title);
        layout.addView(serviceStatus);
        layout.addView(gestureStatus);
        layout.addView(eventStatus);
        layout.addView(refreshButton);
        layout.addView(instruction);

        setContentView(layout);
        refreshStatus();
    }

    private TextView createTextView() {
        TextView text = new TextView(this);
        text.setTextSize(16);
        text.setTextColor(Color.DKGRAY);
        text.setPadding(0, 25, 0, 10);
        return text;
    }

    private void refreshStatus() {
        AccessibilityManager manager =
            (AccessibilityManager) getSystemService(
                Context.ACCESSIBILITY_SERVICE
            );

        String enabledServices = Settings.Secure.getString(
            getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        String expected = getPackageName() + "/" +
            FingerprintTestService.class.getName();

        boolean enabled = manager != null &&
            manager.isEnabled() &&
            enabledServices != null &&
            enabledServices.toLowerCase().contains(
                expected.toLowerCase()
            );

        serviceStatus.setText(
            "LAYANAN AKSESIBILITAS: " +
            (enabled ? "AKTIF" : "BELUM AKTIF")
        );

        gestureStatus.setText("STATUS SENSOR: Menunggu informasi...");
        eventStatus.setText("GESTUR TERDETEKSI: 0");
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!receiverRegistered) {
            IntentFilter filter = new IntentFilter(
                FingerprintTestService.ACTION_STATUS
            );

            if (android.os.Build.VERSION.SDK_INT >= 33) {
                registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(receiver, filter);
            }

            receiverRegistered = true;
        }

        refreshStatus();
    }

    @Override
    protected void onPause() {
        if (receiverRegistered) {
            unregisterReceiver(receiver);
            receiverRegistered = false;
        }

        super.onPause();
    }
}
