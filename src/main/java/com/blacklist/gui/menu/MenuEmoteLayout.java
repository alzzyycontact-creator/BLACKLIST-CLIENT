package com.blacklist.gui.menu;

/** Fit a preview, including large props, into the space beside the navigation. */
public final class MenuEmoteLayout {
    private MenuEmoteLayout() {}
    public record Fit(int centerX, int left, int top, int right, int bottom, float scale) {}

    public static Fit fit(int viewportWidth, int viewportHeight, int navigationRight,
                          int naturalCenter, int naturalTop, int naturalBottom,
                          float naturalScale, double halfSpan, double extraRise) {
        int leftLimit = Math.min(viewportWidth - 1, Math.max(0, navigationRight + 8));
        int rightLimit = Math.max(leftLimit + 1, viewportWidth - 8);
        int bottomLimit = Math.max(1, viewportHeight - (viewportHeight >= 300 ? 58 : 38));
        int topLimit = Math.min(bottomLimit - 1, 8);
        int bottom = Math.clamp((long)naturalBottom, topLimit + 1, bottomLimit);
        double span = Math.max(.85, halfSpan);
        int availableWidth = rightLimit - leftLimit;
        float scale = (float)Math.min(naturalScale, Math.min((availableWidth - 8.0) / (2.0 * span + .25),
                (bottom - topLimit - 8.0) / (2.35 + extraRise)));
        scale = Math.max(1f, scale);
        int width = Math.min(availableWidth, Math.max(1, (int)Math.ceil(2 * (span + .12) * scale)));
        int center = Math.clamp((long)naturalCenter, leftLimit + width / 2, rightLimit - (width + 1) / 2);
        // Keep the character's home anchor, rather than snapping it to the screen footer.
        return new Fit(center, center - width / 2, topLimit, center - width / 2 + width, bottom, scale);
    }
}
