/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.kill;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Predicate;

public final class KillAttribution {
    public static final int MAXIMUM = 64;
    public static final double WINDOW = 3.0;
    private final IdentityHashMap<Object, Double> s = new IdentityHashMap();
    private final IdentityHashMap<Object, Double> f = new IdentityHashMap();
    private final IdentityHashMap<Object, Double> attacks = new IdentityHashMap();

    /** A local swing only counts if a damage packet also arrives promptly. */
    public void attack(Object target, double time) {
        expire(time, object -> true);
        if (attacks.size() >= MAXIMUM && !attacks.containsKey(target)) G(attacks);
        attacks.put(target, time);
    }

    public void damage(Object target, Object attacker, Object local, double time) {
        Double swing = attacks.remove(target);
        boolean ours = attacker == local || attacker == null && swing != null && time >= swing && time - swing <= 1.0;
        damage(target, ours, time);
    }

    public void damage(Object object2, boolean bl, double d) {
        this.expire(d, object -> true);
        if (!bl) {
            this.s.remove(object2);
            return;
        }
        if (this.s.size() >= 64 && !this.s.containsKey(object2)) {
            KillAttribution.G(this.s);
        }
        this.s.put(object2, d);
    }

    public boolean death(Object object2, double d) {
        this.expire(d, object -> true);
        Double d2 = this.s.remove(object2);
        if (this.f.containsKey(object2)) {
            return false;
        }
        if (this.f.size() >= 64) {
            KillAttribution.G(this.f);
        }
        this.f.put(object2, d);
        return d2 != null && d >= d2 && d - d2 <= 3.0;
    }

    public void protectedFromDeath(Object object) {
        this.s.remove(object);
    }

    public void expire(double d, Predicate<Object> predicate) {
        this.attacks.entrySet().removeIf(entry -> d < entry.getValue() || d - entry.getValue() > 1.0 || !predicate.test(entry.getKey()));
        this.s.entrySet().removeIf(entry -> d < (Double)entry.getValue() || d - (Double)entry.getValue() > 3.0 || !predicate.test(entry.getKey()));
        this.f.entrySet().removeIf(entry -> d < (Double)entry.getValue() || d - (Double)entry.getValue() > 12.0 || !predicate.test(entry.getKey()));
    }

    public int tracked() {
        return this.s.size();
    }

    public int deduplicated() {
        return this.f.size();
    }

    public void clear() {
        this.s.clear();
        this.f.clear();
        this.attacks.clear();
    }

    private static void G(IdentityHashMap<Object, Double> identityHashMap) {
        Object object = null;
        double d = Double.POSITIVE_INFINITY;
        for (Map.Entry<Object, Double> entry : identityHashMap.entrySet()) {
            if (!(entry.getValue() < d)) continue;
            object = entry.getKey();
            d = entry.getValue();
        }
        identityHashMap.remove(object);
    }
}

