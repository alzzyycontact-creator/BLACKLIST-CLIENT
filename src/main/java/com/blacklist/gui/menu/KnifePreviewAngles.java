package com.blacklist.gui.menu;

/** Shared presentation angles for the Sword Skins preview. */
public final class KnifePreviewAngles {
    private static final float[] PRESETS = {-30.0f, 90.0f, 210.0f};
    private static int nextIndex;

    private KnifePreviewAngles() {}

    /** Each newly opened preview starts from a different side of the model. */
    public static float initial() {
        float angle = PRESETS[nextIndex];
        nextIndex = (nextIndex + 1) % PRESETS.length;
        return angle;
    }

    /** Advance to the next distinct front/side/back presentation angle. */
    public static float next(float current) {
        int nearest = 0;
        float best = Float.POSITIVE_INFINITY;
        for (int i = 0; i < PRESETS.length; i++) {
            float distance = angularDistance(current, PRESETS[i]);
            if (distance < best) {
                best = distance;
                nearest = i;
            }
        }
        return PRESETS[(nearest + 1) % PRESETS.length];
    }

    private static float angularDistance(float a, float b) {
        float difference = Math.abs((a - b) % 360.0f);
        return Math.min(difference, 360.0f - difference);
    }
}
