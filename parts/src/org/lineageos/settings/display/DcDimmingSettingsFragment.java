/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

import org.lineageos.settings.R;

public class DcDimmingSettingsFragment extends SettingsBasePreferenceFragment
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    private SwitchPreferenceCompat mDcDimming;
    private SwitchPreferenceCompat mAutoDcDimming;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.dc_dimming_settings, rootKey);
        mDcDimming = findPreference(DcDimmingUtils.KEY);
        mDcDimming.setPersistent(false);
        mDcDimming.setOnPreferenceChangeListener(this::onDcDimmingChanged);
        mAutoDcDimming = findPreference(DcDimmingUtils.AUTO_KEY);
        mAutoDcDimming.setPersistent(false);
        mAutoDcDimming.setOnPreferenceChangeListener((preference, newValue) -> {
            DcDimmingUtils.setAutoEnabled(requireContext(), (Boolean) newValue);
            updatePreferences();
            return true;
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        PreferenceManager.getDefaultSharedPreferences(requireContext())
                .registerOnSharedPreferenceChangeListener(this);
        DcDimmingUtils.updateService(requireContext());
        updatePreferences();
    }

    @Override
    public void onPause() {
        PreferenceManager.getDefaultSharedPreferences(requireContext())
                .unregisterOnSharedPreferenceChangeListener(this);
        super.onPause();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        if (DcDimmingUtils.KEY.equals(key) || DcDimmingUtils.AUTO_KEY.equals(key)) {
            updatePreferences();
        }
    }

    private void updatePreferences() {
        boolean available = DcDimmingUtils.isAvailable();
        boolean auto = DcDimmingUtils.isAutoEnabled(requireContext());
        mAutoDcDimming.setEnabled(available);
        mAutoDcDimming.setChecked(auto);
        mAutoDcDimming.setSummary(available
                ? R.string.dc_dimming_auto_summary : R.string.dc_dimming_unavailable);
        mDcDimming.setEnabled(available && !auto);
        if (available) {
            mDcDimming.setChecked(auto
                    ? PreferenceManager.getDefaultSharedPreferences(requireContext())
                            .getBoolean(DcDimmingUtils.KEY, false)
                    : DcDimmingUtils.isEnabled());
        }
        mDcDimming.setSummary(!available ? R.string.dc_dimming_unavailable
                : auto ? R.string.dc_dimming_auto_manual_summary : R.string.dc_dimming_summary);
    }

    private boolean onDcDimmingChanged(Preference preference, Object newValue) {
        return DcDimmingUtils.setManualEnabled(requireContext(), (Boolean) newValue);
    }
}
