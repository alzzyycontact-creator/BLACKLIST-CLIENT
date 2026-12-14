package com.blacklist.basefinding;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Text and colour helpers for the finders' world labels.
 *
 * <p>A tag is the little dark pill a finder puts over a block: a rounded background, an
 * accent dot, and the text. It exists so five finders do not each invent their own label
 * style and end up looking like five different clients.
 */
public final class Look {
    private static final int TAG_BACKGROUND = 0xE6101116;
    private static final int TAG_EDGE = 0x30FFFFFF;

    /** Panel fill, matching the tag background so the two read as one material. */
    public static final int BG = 0xE6101116;
    /** Panel edge, a hair lighter than the fill. */
    public static final int EDGE = 0x30FFFFFF;
    /** The accent used for dots and the active edge of a panel. */
    public static final int ACCENT = 0xFFB388FF;

    private Look() {
    }

    /**
     * How wide a tag will be for this text.
     *
     * <p>Callers need this before drawing to decide whether several labels overlap, and
     * measuring twice would be wasteful on the frame path.
     */
    public static int tagWidth(String text) {
        return text.length() * 6 + 14;
    }

    /** A rounded rectangle, or the nearest thing this client's drawing calls can make. */
    public static void rrect(DrawContext context, int x1, int y1, int x2, int y2, int colour) {
        Ui.round(context, x1, y1, x2, y2, colour);
    }

    /**
     * A horizontal progress bar: a track, then the filled part.
     *
     * <p>The fraction is clamped here rather than at every call site, because a bar drawn
     * past its own width reads as a bug in whatever is being measured.
     */
    public static void bar(DrawContext context, int x1, int y1, int x2, int y2, double fraction,
            int colour) {
        double t = Math.max(0.0, Math.min(1.0, fraction));
        Ui.round(context, x1, y1, x2, y2, 0x40FFFFFF);
        int filled = x1 + (int) ((x2 - x1) * t);
        if (filled > x1) {
            Ui.round(context, x1, y1, filled, y2, colour);
        }
    }

    /** A plain panel background with an edge, used behind the larger lists. */
    public static void plate(DrawContext context, int x1, int y1, int x2, int y2) {
        Ui.panel(context, x1, y1, x2, y2, Ui.radius, BG, EDGE, 0);
    }

    /** A panel with an accent stripe, used behind the finders' summaries. */
    public static void panel(DrawContext context, int x1, int y1, int x2, int y2, int accent) {
        Ui.panel(context, x1, y1, x2, y2, Ui.radius, BG, EDGE, withAlpha(accent, 96));
        Ui.corners(context, x1 + 2, y1 + 3, x1 + 4, y2 - 3, 1,
                0xFF000000 | (accent & 0x00FFFFFF), true, true, true, true);
    }

    /** The same colour at a fraction of its alpha. */
    public static int withAlpha(int colour, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (colour & 0x00FFFFFF);
    }

    /**
     * A label centred on a screen point.
     *
     * <p>Returns the width so the caller can space several labels apart without measuring
     * the text a second time.
     */
    public static int tag(DrawContext context, TextRenderer font, String text, int centreX,
            int centreY, int accent) {
        int width = font.getWidth(text) + 14;
        int height = 13;
        int left = centreX - width / 2;
        int top = centreY - height / 2;
        context.fill(left, top, left + width, top + height, TAG_BACKGROUND);
        context.fill(left, top, left + width, top + 1, TAG_EDGE);
        context.fill(left, top + height - 1, left + width, top + height, TAG_EDGE);
        // The accent dot marks which finder owns the label; with several on at once, colour
        // is the only thing that says whose box this is.
        context.fill(left + 4, top + height / 2 - 2, left + 8, top + height / 2 + 2,
                0xFF000000 | (accent & 0x00FFFFFF));
        context.drawText(font, text, left + 10, top + 3, 0xFFEDEFF5, false);
        return width;
    }

    /**
     * A label that is pushed back onto the screen when its point is near an edge.
     *
     * <p>Without this, a tag for something just off the left of the view is drawn half
     * outside the frame and becomes unreadable exactly when the player is looking at the
     * thing it belongs to.
     */
    public static int tagClamped(DrawContext context, TextRenderer font, String text,
            int centreX, int centreY, int accent) {
        int width = font.getWidth(text) + 14;
        int half = width / 2;
        int clamped = Math.max(half + 2, Math.min(context.getScaledWindowWidth() - half - 2, centreX));
        return tag(context, font, text, clamped, centreY, accent);
    }
}
