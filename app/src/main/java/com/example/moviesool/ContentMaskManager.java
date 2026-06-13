package com.example.moviesool;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * ContentMaskManager – controls whether adult/bad scenes are blurred/masked.
 * Uses SharedPreferences so the setting persists between sessions.
 */
public class ContentMaskManager {

    private static final String PREFS_NAME = "moviesool_prefs";
    private static final String KEY_MASK_ENABLED = "content_mask_enabled";
    private static final String KEY_MASK_LEVEL   = "content_mask_level";   // 0=off,1=blur,2=blackout
    private static final String KEY_SAFE_MODE    = "safe_mode_enabled";

    /** Mask level constants */
    public static final int LEVEL_OFF      = 0;
    public static final int LEVEL_BLUR     = 1;
    public static final int LEVEL_BLACKOUT = 2;

    private final SharedPreferences prefs;

    public ContentMaskManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ── Mask enabled toggle ────────────────────────────────────────────────────

    public boolean isMaskEnabled() {
        return prefs.getBoolean(KEY_MASK_ENABLED, false);
    }

    public void setMaskEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_MASK_ENABLED, enabled).apply();
    }

    // ── Mask level ─────────────────────────────────────────────────────────────

    public int getMaskLevel() {
        return prefs.getInt(KEY_MASK_LEVEL, LEVEL_BLUR);
    }

    public void setMaskLevel(int level) {
        prefs.edit().putInt(KEY_MASK_LEVEL, level).apply();
    }

    public String getMaskLevelLabel() {
        switch (getMaskLevel()) {
            case LEVEL_BLUR:     return "Blur";
            case LEVEL_BLACKOUT: return "Blackout";
            default:             return "Off";
        }
    }

    // ── Safe Mode (hides 18+ / R-rated movies entirely) ───────────────────────

    public boolean isSafeModeEnabled() {
        return prefs.getBoolean(KEY_SAFE_MODE, false);
    }

    public void setSafeModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SAFE_MODE, enabled).apply();
    }

    // ── Helper: should this movie be filtered out? ─────────────────────────────

    /**
     * Returns true if the movie should be completely hidden (safe mode + adult flag).
     * @param isAdult true when TMDB marks the movie as adult content
     */
    public boolean shouldHideMovie(boolean isAdult) {
        return isSafeModeEnabled() && isAdult;
    }

    /**
     * Returns true when the movie poster/image should be masked.
     * (mask enabled + adult content)
     */
    public boolean shouldMaskImage(boolean isAdult) {
        return isMaskEnabled() && isAdult;
    }
}
