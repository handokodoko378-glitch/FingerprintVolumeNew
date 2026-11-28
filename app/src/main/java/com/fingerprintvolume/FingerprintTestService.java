
package com.fingerprintvolume;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.FingerprintGestureController;
import android.os.Build;
import android.widget.Toast;

public class FingerprintTestService extends AccessibilityService {

    private FingerprintGestureController controller;
    private FingerprintGestureController.FingerprintGestureCallback callback;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        if (Build.VERSION.SDK_INT < 26) {
            showMessage("Android tidak mendukung API gestur sidik jari");
            return;
        }

        controller = getFingerprintGestureController();

        if (controller == null) {
            showMessage("Controller sensor tidak tersedia");
            return;
        }

        callback = new FingerprintGestureController.FingerprintGestureCallback() {
            @Override
            public void onGestureDetected(int gesture) {
                String result;

                switch (gesture) {
                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP:
                        result = "USAP ATAS TERDETEKSI";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN:
                        result = "USAP BAWAH TERDETEKSI";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT:
                        result = "USAP KIRI TERDETEKSI";
                        break;

                    case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT:
                        result = "USAP KANAN TERDETEKSI";
                        break;

                    default:
                        result = "GESTUR TIDAK DIKENAL";
                }

                showMessage(result);
            }

            @Override
            public void onGestureDetectionAvailabilityChanged(boolean available) {
                showMessage(available
                        ? "Deteksi gestur tersedia"
                        : "Deteksi gestur tidak tersedia saat ini");
            }
        };

        controller.registerFingerprintGestureCallback(callback, null);

        showMessage(controller.isGestureDetectionAvailable()
                ? "Sensor menyediakan deteksi gestur"
                : "Deteksi gestur belum tersedia");
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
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
