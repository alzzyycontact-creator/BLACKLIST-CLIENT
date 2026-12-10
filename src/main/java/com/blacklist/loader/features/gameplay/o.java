/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KnockbackScale
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.KnockbackScale;
import com.blacklist.render.BlacklistLog;
import net.minecraft.util.math.Vec3d;

public final class o
implements KnockbackScale {
    public static final KnockbackScale E = new o();
    static final long u = 250000000L;
    private long U;
    private boolean v;
    private Vec3d b = Vec3d.ZERO;

    public static Vec3d F(Vec3d vec3d, double d2, double d3) {
        return new Vec3d(vec3d.x * d2, vec3d.y * d3, vec3d.z * d2);
    }

    public static Vec3d H(Vec3d vec3d, Vec3d vec3d2, double d2, double d3) {
        return vec3d.add(o.F(vec3d2.subtract(vec3d), d2, d3));
    }

    public Vec3d apply(Vec3d vec3d, boolean bl, double d2, double d3) {
        Vec3d vec3d2 = o.F(vec3d, d2, d3);
        if (bl && this.v) {
            this.b = this.b.add(vec3d2);
        }
        return vec3d2;
    }

    public void localDamage() {
        this.v = true;
        this.U = System.nanoTime();
        this.b = Vec3d.ZERO;
    }

    public Vec3d localMotion(Vec3d vec3d, Vec3d vec3d2, boolean bl, double d2, double d3) {
        if (!this.v) {
            return vec3d2;
        }
        this.v = false;
        long l5 = System.nanoTime() - this.U;
        Vec3d vec3d3 = this.b;
        this.b = Vec3d.ZERO;
        if (l5 > 250000000L || !bl) {
            return vec3d2;
        }
        Vec3d vec3d4 = o.H(vec3d.subtract(vec3d3), vec3d2, d2, d3);
        BlacklistLog.info((String)"AntiKnockback", (String)"Hit knockback scaled after {} ms: server ({}, {}, {}) -> ({}, {}, {}) at {}/{}", (Object[])new Object[]{l5 / 1000000L, o.p(vec3d2.x), o.p(vec3d2.y), o.p(vec3d2.z), o.p(vec3d4.x), o.p(vec3d4.y), o.p(vec3d4.z), d2, d3});
        return vec3d4;
    }

    private static double p(double d2) {
        return (double)Math.round(d2 * 1000.0) / 1000.0;
    }
}

