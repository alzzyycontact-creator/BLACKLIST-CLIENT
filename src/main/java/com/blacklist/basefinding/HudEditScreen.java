package com.blacklist.basefinding;

/**
 * Whether the player is rearranging HUD panels.
 *
 * <p>Panels draw a guide border and a placeholder while they are being placed, and nothing
 * while the game is being played. The client has no separate editor screen for these, so
 * the honest answer is "no" and the panels always draw their real content; this exists so
 * the ported call sites keep their meaning instead of being deleted.
 */
public final class HudEditScreen {
    private HudEditScreen() {
    }

    public static boolean editing() {
        return false;
    }
}
