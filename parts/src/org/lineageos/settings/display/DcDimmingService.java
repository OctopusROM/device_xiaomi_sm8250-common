/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.app.Service;
import android.content.Intent;
import android.hardware.display.BrightnessInfo;
import android.hardware.display.DisplayManager;
import android.os.IBinder;
import android.view.Display;

import com.android.settingslib.display.BrightnessUtils;

public class DcDimmingService extends Service implements DisplayManager.DisplayListener {
    private DisplayManager mDisplayManager;

    @Override
    public void onCreate() {
        super.onCreate();
        mDisplayManager = getSystemService(DisplayManager.class);
        mDisplayManager.registerDisplayListener(getMainExecutor(),
                DisplayManager.EVENT_TYPE_DISPLAY_BRIGHTNESS
                        | DisplayManager.EVENT_TYPE_DISPLAY_STATE, this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!DcDimmingUtils.isAvailable() || !DcDimmingUtils.isAutoEnabled(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        updateDcDimming();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mDisplayManager.unregisterDisplayListener(this);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDisplayAdded(int displayId) {
    }

    @Override
    public void onDisplayRemoved(int displayId) {
    }

    @Override
    public void onDisplayChanged(int displayId) {
        if (displayId == Display.DEFAULT_DISPLAY) {
            updateDcDimming();
        }
    }

    private void updateDcDimming() {
        if (!DcDimmingUtils.isAutoEnabled(this) || !DcDimmingUtils.isAvailable()) {
            return;
        }
        Display display = mDisplayManager.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null || display.getState() != Display.STATE_ON) {
            return;
        }
        BrightnessInfo info = display.getBrightnessInfo();
        if (info == null || !Float.isFinite(info.adjustedBrightness)
                || info.adjustedBrightness < 0
                || info.brightnessMaximum <= info.brightnessMinimum) {
            return;
        }
        int brightness = BrightnessUtils.convertLinearToGammaFloat(info.adjustedBrightness,
                info.brightnessMinimum, info.brightnessMaximum);
        // Use slider brightness, with hysteresis to avoid toggling near the threshold.
        boolean enabled;
        if (brightness <= BrightnessUtils.GAMMA_SPACE_MAX / 5) {
            enabled = true;
        } else if (brightness >= BrightnessUtils.GAMMA_SPACE_MAX / 4) {
            enabled = false;
        } else {
            return;
        }
        if (DcDimmingUtils.isEnabled() != enabled) {
            DcDimmingUtils.setEnabled(enabled);
        }
    }
}
