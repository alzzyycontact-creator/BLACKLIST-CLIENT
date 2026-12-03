/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

public final class i {
    public static boolean qualifies(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, float f2, boolean bl7) {
        return bl && bl2 && bl3 && bl4 && !bl5 && !bl6 && Float.isFinite(f2) && f2 > 0.9f && bl7;
    }

    public static PlayerInput release(PlayerInput playerInput) {
        return new PlayerInput(false, playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163(), playerInput.sneak(), false);
    }

    public static Vec2f vector(PlayerInput playerInput) {
        return new Vec2f((playerInput.comp_3161() ? 1 : 0) - (playerInput.comp_3162() ? 1 : 0), (playerInput.comp_3159() ? 1 : 0) - (playerInput.comp_3160() ? 1 : 0)).normalize();
    }

    private i() {
    }

    public static final class c {
        private int a;
        private int u = Integer.MIN_VALUE;
        private boolean i;

        public void arm(int n2) {
            if (this.a == 0 && !this.i) {
                this.a = Math.clamp((long)n2, 1, 3);
            }
        }

        public boolean poll(int n2, boolean bl) {
            if (!bl) {
                this.clear();
                return false;
            }
            if (n2 != this.u) {
                this.u = n2;
                boolean bl2 = this.i = this.a > 0;
                if (this.i) {
                    --this.a;
                }
            }
            return this.i;
        }

        public boolean suppressing(int n2) {
            return this.i && this.u == n2;
        }

        public boolean pending() {
            return this.a > 0 || this.i;
        }

        public void clear() {
            this.a = 0;
            this.i = false;
            this.u = Integer.MIN_VALUE;
        }
    }

    public static final class j {
        private Object X;
        private Object q;
        private boolean F;
        private boolean k;

        public void n(Object object, Object object2, boolean bl) {
            this.X = object;
            this.q = object2;
            this.F = bl;
            this.k = false;
        }

        public void Q(Object object, Object object2) {
            if (this.X == object && this.q == object2) {
                this.k = true;
            }
        }

        public boolean A(Object object, Object object2) {
            boolean bl = this.F && this.k && this.X == object && this.q == object2;
            this.clear();
            return bl;
        }

        public void clear() {
            this.q = null;
            this.X = null;
            this.k = false;
            this.F = false;
        }
    }
}

