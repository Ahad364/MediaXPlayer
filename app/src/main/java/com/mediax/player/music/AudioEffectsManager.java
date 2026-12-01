package com.mediax.player.music;

import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;

import androidx.annotation.NonNull;

import com.mediax.player.data.PreferenceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hardware-backed Android Equalizer & BassBoost controller bound to ExoPlayer's audioSessionId.
 * Never fabricates effects if the device audio HAL declines control.
 */
public class AudioEffectsManager {

    private final PreferenceManager prefs;
    private Equalizer equalizer;
    private BassBoost bassBoost;
    private int attachedSessionId = 0;

    public AudioEffectsManager(@NonNull PreferenceManager prefs) {
        this.prefs = prefs;
    }

    public synchronized void attachToSession(int audioSessionId) {
        if (audioSessionId == 0 || audioSessionId == attachedSessionId) return;
        release();
        attachedSessionId = audioSessionId;
        try {
            equalizer = new Equalizer(0, audioSessionId);
            applySavedEqualizer();
        } catch (Throwable ignored) {
            equalizer = null;
        }
        try {
            bassBoost = new BassBoost(0, audioSessionId);
            applySavedBassBoost();
        } catch (Throwable ignored) {
            bassBoost = null;
        }
    }

    public synchronized void applySavedEffects() {
        applySavedEqualizer();
        applySavedBassBoost();
    }

    private void applySavedEqualizer() {
        if (equalizer == null) return;
        try {
            boolean enabled = prefs.isEqEnabled();
            equalizer.setEnabled(enabled);
            String csv = prefs.getEqBandsCsv();
            if (!csv.isEmpty()) {
                String[] parts = csv.split(",");
                short bands = equalizer.getNumberOfBands();
                for (short i = 0; i < bands && i < parts.length; i++) {
                    short lvl = Short.parseShort(parts[i].trim());
                    equalizer.setBandLevel(i, lvl);
                }
            } else {
                int preset = prefs.getEqPresetIndex();
                if (preset >= 0 && preset < equalizer.getNumberOfPresets()) {
                    equalizer.usePreset((short) preset);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void applySavedBassBoost() {
        if (bassBoost == null) return;
        try {
            int strength = prefs.getBassBoostStrength();
            bassBoost.setEnabled(strength > 0);
            if (bassBoost.getStrengthSupported()) {
                bassBoost.setStrength((short) Math.max(0, Math.min(1000, strength)));
            }
        } catch (Throwable ignored) {
        }
    }

    public synchronized boolean isEqualizerSupported() {
        return equalizer != null;
    }

    public synchronized boolean isBassBoostSupported() {
        return bassBoost != null && bassBoost.getStrengthSupported();
    }

    public synchronized int getNumberOfBands() {
        return equalizer != null ? equalizer.getNumberOfBands() : 0;
    }

    @NonNull
    public synchronized short[] getBandLevelRange() {
        if (equalizer == null) return new short[]{-1500, 1500};
        try {
            return equalizer.getBandLevelRange();
        } catch (Throwable t) {
            return new short[]{-1500, 1500};
        }
    }

    public synchronized int getCenterFreqHz(short band) {
        if (equalizer == null) return 0;
        try {
            return equalizer.getCenterFreq(band) / 1000;
        } catch (Throwable t) {
            return 0;
        }
    }

    public synchronized short getBandLevel(short band) {
        if (equalizer == null) return 0;
        try {
            return equalizer.getBandLevel(band);
        } catch (Throwable t) {
            return 0;
        }
    }

    public synchronized void setBandLevel(short band, short levelMb) {
        if (equalizer == null) return;
        try {
            equalizer.setBandLevel(band, levelMb);
            saveCurrentBandsToPrefs();
        } catch (Throwable ignored) {
        }
    }

    @NonNull
    public synchronized List<String> getPresetNames() {
        if (equalizer == null) return Collections.emptyList();
        try {
            short count = equalizer.getNumberOfPresets();
            List<String> names = new ArrayList<>(count);
            for (short i = 0; i < count; i++) {
                names.add(equalizer.getPresetName(i));
            }
            return names;
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    public synchronized void usePreset(int presetIndex) {
        prefs.setEqPresetIndex(presetIndex);
        prefs.setEqBandsCsv("");
        if (equalizer == null) return;
        try {
            if (presetIndex >= 0 && presetIndex < equalizer.getNumberOfPresets()) {
                equalizer.usePreset((short) presetIndex);
            }
        } catch (Throwable ignored) {
        }
    }

    private void saveCurrentBandsToPrefs() {
        if (equalizer == null) return;
        short bands = equalizer.getNumberOfBands();
        StringBuilder sb = new StringBuilder();
        for (short i = 0; i < bands; i++) {
            if (i > 0) sb.append(",");
            sb.append(equalizer.getBandLevel(i));
        }
        prefs.setEqBandsCsv(sb.toString());
    }

    public synchronized void release() {
        if (equalizer != null) {
            try { equalizer.release(); } catch (Throwable ignored) {}
            equalizer = null;
        }
        if (bassBoost != null) {
            try { bassBoost.release(); } catch (Throwable ignored) {}
            bassBoost = null;
        }
        attachedSessionId = 0;
    }
}
