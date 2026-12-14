package com.blacklist.basefinding;

/**
 * A drag-able panel position.
 *
 * <p>Finders that draw a panel do not each invent a place to put it. This holds two saved
 * numbers and a fallback: until the player has moved the panel, it sits where the finder
 * suggests, and once they have, it stays exactly where they left it.
 *
 * <p>The size is remembered per call rather than per instance because a panel like the base
 * score one grows and shrinks with its own content; clamping against a stale width would
 * let a grown panel hang off the edge.
 */
public final class HudPanel implements HudElement {
    private final String label;
    private final BaseSetting.Num x;
    private final BaseSetting.Num y;
    private int width = 60;
    private int height = 14;
    private int lastX;
    private int lastY;

    public HudPanel(BaseModule owner, String label) {
        this.label = label;
        this.x = owner.setting(new BaseSetting.Num(label + " X", -1.0, -1.0, 4000.0, 1.0));
        this.y = owner.setting(new BaseSetting.Num(label + " Y", -1.0, -1.0, 4000.0, 1.0));
    }

    /** Whether the player has ever moved this panel. */
    public boolean moved() {
        return this.x.value() >= 0.0 && this.y.value() >= 0.0;
    }

    /**
     * Resolves the position for this frame and returns itself.
     *
     * <p>Both the stored position and the suggested one are clamped, so a panel is never
     * drawn outside the window even if the resolution shrank between sessions.
     */
    public HudPanel place(int autoX, int autoY, int width, int height) {
        this.width = width;
        this.height = height;
        int maxX = Math.max(0, Projector.width() - this.width);
        int maxY = Math.max(0, Projector.height() - this.height);
        this.lastX = Math.max(0, Math.min(this.moved() ? this.x.intValue() : autoX, maxX));
        this.lastY = Math.max(0, Math.min(this.moved() ? this.y.intValue() : autoY, maxY));
        return this;
    }

    public int x() {
        return this.lastX;
    }

    public int y() {
        return this.lastY;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public String label() {
        return this.label;
    }

    /** Moves the panel, used by the drag handler. */
    public void moveTo(int px, int py) {
        this.x.set(Math.max(0, Math.min(px, Math.max(0, Projector.width() - this.width))));
        this.y.set(Math.max(0, Math.min(py, Math.max(0, Projector.height() - this.height))));
    }

    /** Puts the panel back to its suggested position. */
    @Override
    public void resetPos() {
        this.x.set(-1.0);
        this.y.set(-1.0);
    }

    @Override
    public BaseSetting.Num hudX() {
        return this.x;
    }

    @Override
    public BaseSetting.Num hudY() {
        return this.y;
    }

    @Override
    public int hudW() {
        return this.width;
    }

    @Override
    public int hudH() {
        return this.height;
    }

    @Override
    public String hudName() {
        return this.label;
    }
}
