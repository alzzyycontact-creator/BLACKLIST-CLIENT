package com.blacklist.render;

/**
 * The field-of-view multiplier the camera is currently using.
 *
 * <p>Anything that projects a world position onto the screen has to divide by this, or it
 * draws in the wrong place the moment the player zooms. The alternative is reading the
 * zoom module from every caller, which couples the whole render layer to one module; this
 * keeps a single number that zoom updates and everybody else reads.
 *
 * <p>One is the default, so a client with no zoom behaves exactly as if this did not exist.
 */
public final class ZoomFactor {
    /** The live multiplier, always greater than zero. */
    private static volatile float factor = 1.0f;

    private ZoomFactor() {
    }

    public static float factor() {
        return factor;
    }

    /**
     * Set by the zoom module while it is active.
     *
     * <p>Zero and negatives are rejected rather than clamped: a projection divides by this,
     * and silently turning a bad value into one would hide the bug at the point it happens.
     */
    public static void set(float value) {
        if (value <= 0.0f) {
            throw new IllegalArgumentException("Zoom factor must be positive: " + value);
        }
        factor = value;
    }

    /** Puts the multiplier back to normal; the zoom module calls this when it switches off. */
    public static void reset() {
        factor = 1.0f;
    }
}
