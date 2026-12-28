package com.blacklist.loader;

/** Pure local-dummy damage rules, independent of world/network/rendering code. */
public final class TrainingDummyLife {
    public record Hit(float health, float absorption, boolean popTotem, boolean died) {}
    private TrainingDummyLife() {}

    public static Hit hit(float health, float absorption, float damage, boolean immortal, boolean totem) {
        float absorbed = Math.min(Math.max(0, absorption), Math.max(0, damage));
        float remaining = Math.max(0, damage) - absorbed;
        float next = health - remaining;
        if (next > 0) return new Hit(next, Math.max(0, absorption - absorbed), false, false);
        if (totem) return new Hit(4, 12, true, false);
        return immortal ? new Hit(.5f, 0, false, false) : new Hit(0, 0, false, true);
    }
}
