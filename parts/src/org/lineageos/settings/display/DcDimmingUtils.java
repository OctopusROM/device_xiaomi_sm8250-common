/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.content.Context;
import android.content.Intent;

import androidx.preference.PreferenceManager;

import org.lineageos.settings.utils.FileUtils;

public final class DcDimmingUtils {
    public static final String KEY = "dc_dimming_enable";
    public static final String AUTO_KEY = "dc_dimming_auto";
    public static final String NODE =
            "/sys/devices/platform/soc/soc:qcom,dsi-display-primary/msm_fb_ea_enable";

    private DcDimmingUtils() {
    }

    public static boolean isAvailable() {
        return FileUtils.isFileWritable(NODE);
    }

    public static boolean isEnabled() {
        return "1".equals(FileUtils.readOneLine(NODE));
    }

    public static boolean setEnabled(boolean enabled) {
        return FileUtils.writeLine(NODE, enabled ? "1" : "0") && isEnabled() == enabled;
    }

    public static boolean isAutoEnabled(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(AUTO_KEY, false);
    }

    public static boolean setManualEnabled(Context context, boolean enabled) {
        if (!setEnabled(enabled)) {
            return false;
        }
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(KEY, enabled).putBoolean(AUTO_KEY, false).apply();
        context.stopService(new Intent(context, DcDimmingService.class));
        return true;
    }

    public static void setAutoEnabled(Context context, boolean enabled) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(AUTO_KEY, enabled).apply();
        updateService(context);
    }

    public static void updateService(Context context) {
        Intent intent = new Intent(context, DcDimmingService.class);
        if (isAvailable() && isAutoEnabled(context)) {
            context.startService(intent);
        } else {
            context.stopService(intent);
            if (isAvailable()) {
                setEnabled(PreferenceManager.getDefaultSharedPreferences(context)
                        .getBoolean(KEY, false));
            }
        }
    }
}
