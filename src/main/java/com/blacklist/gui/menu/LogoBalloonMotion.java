package com.blacklist.gui.menu;

/** Deterministic, GUI-independent balloon simulation. Coordinates are logical screen pixels. */
public final class LogoBalloonMotion {
    public enum State { FLOATING, HELD, POPPED, RISING }
    private final BalloonLetter letter;
    private State state = State.FLOATING;
    private double x, y, vx, vy, anchorX, anchorY, width, height, screenWidth, screenHeight;
    private double grabX, grabY, pressX, pressY, previousPointerX, previousPointerY;
    private double phase, stateAge, lastClickX, lastClickY;
    private long lastFrame = -1, lastPointer = -1, lastClick = -1;
    private boolean initialized, dragged;
    private int generation;

    public LogoBalloonMotion() { this(BalloonLetter.B); }
    public LogoBalloonMotion(BalloonLetter letter) { this.letter = java.util.Objects.requireNonNull(letter); }
    public BalloonLetter letter() { return letter; }
    public double pickX() { return x + width * (letter.pickU() - .5); }
    public double pickY() { return y + height * (letter.pickV() - .5); }

    public void layout(int viewportWidth, int viewportHeight) {
        double sw = Math.max(120, viewportWidth), sh = Math.max(100, viewportHeight);
        if (initialized && sw == screenWidth && sh == screenHeight) return;
        screenWidth = sw; screenHeight = sh;
        double groupWidth = Math.min(180, Math.max(58, sw * .245));
        width = letter.width(groupWidth);
        height = letter.height(groupWidth);
        anchorX = (sw >= 540 ? sw * .755 : sw * .77) + letter.anchorOffset(groupWidth);
        anchorY = sw >= 540 ? sh * .44 : sh * .26;
        anchorX = clamp(anchorX, width * .6, sw - width * .6);
        anchorY = clamp(anchorY, height * .6, sh - height * .6 - 24);
        resetToAnchor();
        initialized = true;
    }

    public void update(long now, boolean motion) {
        if (!initialized) return;
        double dt = lastFrame < 0 ? 0 : clamp((now - lastFrame) / 1e9, 0, .05);
        lastFrame = now;
        phase += dt;
        if (state == State.POPPED) {
            stateAge += dt;
            if (stateAge >= .55) {
                state = State.RISING; stateAge = 0; vx = vy = 0;
                x = anchorX; y = motion ? screenHeight + height : anchorY;
                generation++;
            }
            return;
        }
        if (state == State.RISING) {
            stateAge += dt;
            double p = Math.min(1, stateAge / (motion ? 1.65 : .2));
            double eased = 1 - Math.pow(1 - p, 3);
            x = anchorX + (motion ? Math.sin(p * Math.PI * 2) * 9 * (1 - p) : 0);
            y = anchorY + (screenHeight + height - anchorY) * (1 - eased);
            if (!motion) y = anchorY;
            if (p == 1) { state = State.FLOATING; x = anchorX; y = anchorY; stateAge = 0; }
            return;
        }
        if (state == State.HELD) return;
        // Fixed small integration steps keep spring motion stable across frame stalls.
        int steps = Math.max(1, (int)Math.ceil(dt * 120));
        double step = dt / steps;
        double targetY = anchorY + (motion ? Math.sin(phase * 1.5 + letter.phaseOffset()) * 3 : 0);
        for (int i = 0; i < steps; i++) {
            vx += ((anchorX - x) * 12 - vx * 4.4) * step;
            vy += ((targetY - y) * 12 - vy * 4.4) * step;
            x += vx * step; y += vy * step;
            confine();
        }
    }

    public boolean contains(double mx, double my) {
        if (!initialized || state == State.POPPED) return false;
        // Inverse of the renderer's rotation and stretch, then a letter-silhouette test.
        double angle = angle();
        double dx = mx - x, dy = my - y;
        double localX = (dx * Math.cos(angle) + dy * Math.sin(angle)) / stretchX();
        double localY = (-dx * Math.sin(angle) + dy * Math.cos(angle)) / stretchY();
        double u = localX / width + .5, v = localY / height + .5;
        return BalloonSilhouette.contains(letter, u, v);
    }

    public boolean press(double mx, double my, long now) {
        if (!contains(mx, my)) return false;
        if (lastClick >= 0 && now - lastClick <= 320_000_000L && Math.hypot(mx - lastClickX, my - lastClickY) < 14) {
            state = State.POPPED; stateAge = 0; vx = vy = 0; lastClick = -1;
            return true;
        }
        state = State.HELD;
        grabX = mx - x; grabY = my - y;
        pressX = previousPointerX = mx; pressY = previousPointerY = my;
        vx = vy = 0; dragged = false; lastPointer = now;
        return true;
    }

    public boolean drag(double mx, double my, long now) {
        if (state != State.HELD) return false;
        double dt = clamp((now - lastPointer) / 1e9, 1.0 / 240, .1);
        vx = clamp((mx - previousPointerX) / dt * .55 + vx * .45, -1100, 1100);
        vy = clamp((my - previousPointerY) / dt * .55 + vy * .45, -1100, 1100);
        x = mx - grabX; y = my - grabY; confine();
        dragged |= Math.hypot(mx - pressX, my - pressY) > 4;
        previousPointerX = mx; previousPointerY = my; lastPointer = now;
        return true;
    }

    public boolean release(long now) {
        if (state != State.HELD) return false;
        state = State.FLOATING;
        if (!dragged) {
            lastClick = now; lastClickX = previousPointerX; lastClickY = previousPointerY;
            vx = vy = 0;
        } else {
            lastClick = -1;
            // A stationary hold should not replay an old flick when finally released.
            if (now - lastPointer > 120_000_000L) vx = vy = 0;
        }
        return true;
    }

    /** Closing/reopening a screen cannot leave a held balloon or accumulate vertical drift. */
    public void resetToAnchor() {
        x = anchorX; y = anchorY; vx = vy = 0;
        state = State.FLOATING; stateAge = 0;
        lastFrame = lastPointer = lastClick = -1;
    }

    private void confine() {
        double minX = width * .45, maxX = screenWidth - minX;
        double minY = height * .5 + 4, maxY = screenHeight - height * .5 - 8;
        if (x < minX || x > maxX) { x = clamp(x, minX, maxX); vx *= -.28; }
        if (y < minY || y > maxY) { y = clamp(y, minY, maxY); vy *= -.28; }
    }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
    public State state() { return state; }
    public boolean held() { return state == State.HELD; }
    public double x() { return x; }
    public double y() { return y; }
    public double width() { return width; }
    public double height() { return height; }
    public double anchorX() { return anchorX; }
    public double anchorY() { return anchorY; }
    public double age() { return stateAge; }
    public double phase() { return phase; }
    public int generation() { return generation; }
    public double angle() { return clamp(vx * .00042, -.36, .36); }
    public double stretchX() { return 1 + Math.min(.12, Math.abs(vx) / 7500); }
    public double stretchY() { return 1 - Math.min(.1, Math.abs(vx) / 9000); }
}
