package com.blacklist.gui.menu;

/** Screen-space pointer to native model-local angles. Preview camera reverses yaw.
 * Compensate the displayed body's yaw so left/right mean screen left/right. */
public final class PreviewLook {
    private PreviewLook() { }
    public static float yaw(double deltaX, float bodyYawDegrees) {
        return (float)Math.clamp(Math.toRadians(bodyYawDegrees) - Math.atan2(deltaX, 140) * .75, -.9, .9);
    }
    public static float pitch(double deltaY) {
        return (float)Math.clamp(Math.atan2(deltaY, 160) * .42, -.35, .35);
    }
}
