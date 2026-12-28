package com.blacklist.basefinding;

/**
 * A panel a finder draws on the HUD.
 *
 * <p>Three numbers define it: where it is, how big it is, and what to call it. Any finder
 * that wants a panel implements this, and one HUD pass walks every implementer. Keeping the
 * contract this small is what lets a panel be added without touching the HUD itself.
 *
 * <p>Positions are stored in settings rather than in the element so a moved panel stays
 * where the player put it across restarts, and so the same drag code that moves the
 * client's own widgets moves these too.
 */
public interface HudElement {
    /** The panel's left edge, in screen points. */
    BaseSetting.Num hudX();

    /** The panel's top edge, in screen points. */
    BaseSetting.Num hudY();

    /** Drawn width. */
    int hudW();

    /** Drawn height. */
    int hudH();

    /** The title drawn across the top. */
    String hudName();

    /** Optional scale, or null for one to one. */
    default BaseSetting.Num hudScale() {
        return null;
    }

    /** Whether the element applies its own scale instead of the HUD's. */
    default boolean selfScaled() {
        return false;
    }

    /**
     * The left edge, pulled back on screen.
     *
     * <p>A panel dragged past the edge would otherwise be unreachable: the thing needed to
     * drag it back is the panel itself.
     */
    default int drawX() {
        return clampX(this.hudX(), this.hudW());
    }

    /** The top edge, pulled back on screen. */
    default int drawY() {
        return clampY(this.hudY(), this.hudH());
    }

    /** Pulls a stored X back inside the window. */
    static int clampX(BaseSetting.Num x, int width) {
        return Math.max(0, Math.min(x.intValue(), Math.max(0, Projector.width() - width)));
    }

    /** Pulls a stored Y back inside the window. */
    static int clampY(BaseSetting.Num y, int height) {
        return Math.max(0, Math.min(y.intValue(), Math.max(0, Projector.height() - height)));
    }

    /** Puts the panel back at its default position. */
    default void resetPos() {
    }
}
