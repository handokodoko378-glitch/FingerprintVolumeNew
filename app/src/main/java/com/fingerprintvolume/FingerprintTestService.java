package com.fingerprintvolume;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.FingerprintGestureController;
import android.content.Intent;
import android.os.Build;
import android.widget.Toast;

public class FingerprintTestService extends AccessibilityService {

    public static final String ACTION_STATUS =
        "com.fingerprintvolume.FINGERPRINT_STATUS";

    public static final String EXTRA_STATUS = "status";
    public static final String EXTRA_GESTURE = "gesture";
    public static final String EXTRA_AVAILABLE = "available";

    private FingerprintGestureController controller;
    private FingerprintGestureController.FingerprintGestureCallback callback;

    private void sendStatus(String status, String gesture, boolean available) {
        Intent intent = new Intent(ACTION_STATUS);
        intent.setPackage(getPackageName());
        intent.putExtra(EXTRA_STATUS, status);
        intent.putExtra(EXTRA_GESTURE, gesture);
        intent.putExtra(EXTRA_AVAILABLE, available);
        sendBroadcast(intent);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        if (Build.VERSION.SDK_INT < 26) {
            sendStatus("Android tidak mendukung API gestur", "-", false);
            return;
        }

        controller = getFingerprintGestureController();

        if (controller == null) {
            sendStatus("Controller sensor tidak tersedia", "-", false);
            return;
        }

        callback = new FingerprintGestureController.FingerprintGestureCallback() {

            @Override
            public void onGestureDetected(int gesture) {
                String result;

                switch (gesture) {
                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP:
                        result = "USAP ATAS";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN:
                        result = "USAP BAWAH";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT:
                        result = "USAP KIRI";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT:
                        result = "USAP KANAN";
                        break;

                    default:
                        result = "GESTUR TIDAK DIKENAL";
                        break;
                }

                sendStatus("Gestur terdeteksi", result, true);
            }

            @Override
            public void onGestureDetectionAvailabilityChanged(boolean available) {
                sendStatus(
                    available ? "Deteksi gestur tersedia" :
                    "Deteksi gestur tidak tersedia",
                    "-",
                    available
                );
            }
        };

        controller.registerFingerprintGestureCallback(callback, null);

        boolean available = controller.isGestureDetectionAvailable();

        sendStatus(
            available ? "Sensor menyediakan deteksi gestur" :
            "Deteksi gestur belum tersedia",
            "-",
            available
        );
    }

    @Override
    public void onAccessibilityEvent(
        android.view.accessibility.AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        if (controller != null && callback != null) {
            controller.unregisterFingerprintGestureCallback(callback);
        }
        super.onDestroy();
    }
}
