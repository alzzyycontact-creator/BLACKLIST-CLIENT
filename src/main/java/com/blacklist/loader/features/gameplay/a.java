/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class a {
    private PlayerInput b = PlayerInput.DEFAULT;
    private int e;
    private double X = 1.0;
    public static final double o = 1.0;
    public static final double B = 40.0;

    public static Vec3d step(float f2, PlayerInput playerInput, double d2, double d3, boolean bl) {
        double d4 = a.O(playerInput.comp_3159(), playerInput.comp_3160());
        double d5 = a.O(playerInput.comp_3161(), playerInput.comp_3162());
        double d6 = a.O(playerInput.comp_3163(), playerInput.sneak());
        double d7 = Math.toRadians(f2);
        double d8 = d2 * (bl ? 0.5 : 1.0);
        return new Vec3d((-Math.sin(d7) * d4 + Math.cos(d7) * d5) * d8, d6 * d8 * d3, (Math.cos(d7) * d4 + Math.sin(d7) * d5) * d8);
    }

    public void L(PlayerInput playerInput, boolean bl, boolean bl2) {
        this.reset();
        PlayerInput playerInput2 = this.b = bl2 ? playerInput : PlayerInput.DEFAULT;
        if (bl) {
            this.b = a.b(this.b, new PlayerInput(false, false, false, false, false, true, false));
        }
        this.e = 40;
    }

    public void C(PlayerInput playerInput, boolean bl, boolean bl2, boolean bl3, Vec2f vec2f, Vec3d vec3d, float f2, boolean bl4) {
        if (!bl4) {
            if (this.e <= 0) {
                return;
            }
            --this.e;
        }
        if (bl && bl2) {
            this.b = a.b(this.b, playerInput);
        }
        if (bl3) {
            this.b = a.b(this.b, new PlayerInput(false, false, false, false, false, true, false));
        }
        if (!bl) {
            return;
        }
        this.b = a.b(this.b, new PlayerInput((double)vec2f.y > 0.02, (double)vec2f.y < -0.02, (double)vec2f.x > 0.02, (double)vec2f.x < -0.02, false, false, false));
        if (bl4 && (this.b.comp_3159() || this.b.comp_3160() || this.b.comp_3161() || this.b.comp_3162())) {
            return;
        }
        if (vec3d.horizontalLengthSquared() < 1.0E-8) {
            return;
        }
        double d2 = Math.toRadians(f2);
        double d3 = -vec3d.x * Math.sin(d2) + vec3d.z * Math.cos(d2);
        double d4 = -vec3d.z * Math.sin(d2) - vec3d.x * Math.cos(d2);
        boolean bl5 = Math.abs(d3) >= Math.abs(d4);
        this.b = a.b(this.b, new PlayerInput(bl5 && d3 > 0.01, bl5 && d3 < -0.01, !bl5 && d4 > 0.01, !bl5 && d4 < -0.01, false, false, false));
    }

    public PlayerInput previewBodyInput(PlayerInput playerInput, boolean bl) {
        return bl ? a.b(this.b, new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), false, playerInput.sneak(), playerInput.comp_3165())) : this.b;
    }

    public PlayerInput bodyInput(PlayerInput playerInput, boolean bl) {
        PlayerInput playerInput2 = this.previewBodyInput(playerInput, bl);
        if (bl) {
            this.b = new PlayerInput(this.b.comp_3159() && !playerInput.comp_3160(), this.b.comp_3160() && !playerInput.comp_3159(), this.b.comp_3161() && !playerInput.comp_3162(), this.b.comp_3162() && !playerInput.comp_3161(), this.b.comp_3163(), this.b.sneak(), this.b.comp_3165());
        }
        return playerInput2;
    }

    public static Vec2f moveVector(PlayerInput playerInput) {
        return new Vec2f(a.O(playerInput.comp_3161(), playerInput.comp_3162()), a.O(playerInput.comp_3159(), playerInput.comp_3160())).normalize();
    }

    public boolean scroll(double d2, double d3, boolean bl) {
        if (!Double.isFinite(d2) || d2 == 0.0) {
            return false;
        }
        if (bl) {
            this.X = Math.clamp(this.X * (d2 > 0.0 ? 1.2 : 0.8333333333333334), 0.1 / d3, 50.0 / d3);
        }
        return true;
    }

    public double speed(double d2, boolean bl) {
        return bl ? Math.clamp(d2 * this.X, 0.1, 50.0) : d2;
    }

    public static double guidedScroll(double d2, double d3) {
        return Math.clamp(d2 * (d3 > 0.0 ? 1.2 : 0.8333333333333334), 1.0, 40.0);
    }

    public void resetScroll() {
        this.X = 1.0;
    }

    public void clearWalking() {
        this.b = PlayerInput.DEFAULT;
        this.e = 0;
    }

    public void reset() {
        this.clearWalking();
        this.resetScroll();
    }

    public static v K(Vec3d vec3d, int n2, int n3, int n4, int n5) {
        int n6 = MathHelper.floor(vec3d.x) >> 4;
        int n7 = MathHelper.floor(vec3d.z) >> 4;
        int n8 = Math.max(Math.abs(n6 - n2), Math.abs(n7 - n3));
        int n9 = Math.clamp((long)n4, 2, 32);
        int n10 = Math.max(2, n5);
        int n11 = Math.max(n10, Math.clamp((long)Math.max(n9, n8 / 2 + 3), 2, 32));
        int n12 = n8 > n9 ? n2 + (n6 - n2) / 2 : n6;
        int n13 = n8 > n9 ? n3 + (n7 - n3) / 2 : n7;
        int n14 = n11 - n10;
        return new v(Math.clamp((long)n12, n2 - n14, n2 + n14), Math.clamp((long)n13, n3 - n14, n3 + n14), n11);
    }

    private static float O(boolean bl, boolean bl2) {
        return (bl ? 1 : 0) - (bl2 ? 1 : 0);
    }

    public static PlayerInput b(PlayerInput playerInput, PlayerInput playerInput2) {
        return new PlayerInput(playerInput.comp_3159() || playerInput2.comp_3159(), playerInput.comp_3160() || playerInput2.comp_3160(), playerInput.comp_3161() || playerInput2.comp_3161(), playerInput.comp_3162() || playerInput2.comp_3162(), playerInput.comp_3163() || playerInput2.comp_3163(), playerInput.sneak() || playerInput2.sneak(), playerInput.comp_3165() || playerInput2.comp_3165());
    }

    public static final class v {
        private final int r;
        private final int L;
        private final int v;

        public v(int n2, int n3, int n4) {
            this.r = n2;
            this.L = n3;
            this.v = n4;
        }




        public int L() {
            return this.r;
        }

        public int j() {
            return this.L;
        }

        public int T() {
            return this.v;
        }
    }
}

