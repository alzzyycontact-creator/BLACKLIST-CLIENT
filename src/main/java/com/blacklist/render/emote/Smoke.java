/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.render.emote;

import com.blacklist.render.Poses;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.HitProp;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class Smoke {
    public static final int LENGTH = 64;
    public static final int RAISE_END = 10;
    public static final int DRAW_END = 27;
    public static final int LOWER_END = 35;
    public static final int PUT_AWAY_START = 46;
    public static final int PUT_AWAY_END = 58;
    public static final int EXHALE_START = 33;
    public static final int EXHALE_END = 46;
    public static final int LEAK_START = 27;
    public static final int LEAK_END = 28;
    public static final int WISP_EVERY = 2;
    public static final int WISP_END = 54;
    public static final float WISP_LIFE = 34.0f;
    public static final float MOUTH_X = 0.0f;
    public static final float MOUTH_Y = -1.8f;
    public static final float MOUTH_Z = -4.0f;
    public static final float PLAYER_SCALE = 0.9375f;
    public static final float CROUCH_DROP = 0.37109375f;
    static final int FRAME = 9;

    private Smoke() {
    }

    public static float exhale(int n) {
        if (n < 33 || n > 46) {
            return 0.0f;
        }
        if (n <= 35) {
            return 0.55f + 0.45f * (float)(n - 33) / 2.0f;
        }
        return 1.0f - 0.55f * (float)(n - 33 - 2) / 11.0f;
    }

    static MatrixStack stagePose() {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.scale(-0.9375f, -0.9375f, 0.9375f);
        matrixStack.translate(0.0f, -1.501f, 0.0f);
        return matrixStack;
    }

    private static void o(MatrixStack matrixStack, float[] fArray, EmoteAnimation.Part part, float f, float f2, float f3) {
        int n = part.ordinal() * 10;
        matrixStack.translate(Smoke.y(fArray[n], f) / 16.0f, Smoke.y(fArray[n + 1], f2) / 16.0f, Smoke.y(fArray[n + 2], f3) / 16.0f);
        Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationZYX(Smoke.y(fArray[n + 5], 0.0f), Smoke.y(fArray[n + 4], 0.0f), Smoke.y(fArray[n + 3], 0.0f)));
    }

    private static float y(float f, float f2) {
        return Float.isNaN(f) ? f2 : f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Vector3f propPoint(MatrixStack matrixStack, float[] fArray, HitProp hitProp, float f) {
        matrixStack.push();
        try {
            Smoke.o(matrixStack, fArray, EmoteAnimation.Part.RIGHT_ARM, -5.0f, 2.0f, 0.0f);
            float f2 = Smoke.y(fArray[EmoteAnimation.Part.RIGHT_ARM.ordinal() * 10 + 6], 0.0f);
            matrixStack.translate(0.0f, 0.25f, 0.0f);
            Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationX(f2));
            matrixStack.translate(0.0f, -0.25f, 0.0f);
            int n = EmoteAnimation.Part.PROP.ordinal() * 10;
            hitProp.place(matrixStack, Smoke.y(fArray[n + 3], 0.0f), Smoke.y(fArray[n + 4], 0.0f), Smoke.y(fArray[n + 5], 0.0f), Smoke.y(fArray[n + 7], 1.0f));
            Vector3f vector3f = matrixStack.peek().getPositionMatrix().transformPosition(new Vector3f(0.0f, 0.0f, f / 16.0f));
            return vector3f;
        }
        finally {
            matrixStack.pop();
        }
    }

    public static Quaternionf facing(float f) {
        return new Quaternionf().rotationY((float)Math.toRadians(180.0f - f));
    }

    static float random(int n, int n2) {
        double d = Math.sin((double)n * 12.9898 + (double)n2 * 78.233) * 43758.5453;
        return (float)(d - Math.floor(d));
    }

    public static List<Puff> puffs(Track track, float f, int n, boolean bl) {
        ArrayList<Puff> arrayList = new ArrayList<Puff>();
        HitProp.Style style = track.emitters.prop.style;
        int n2 = Math.min(Math.min((int)Math.floor(f), n), track.L - 1);
        float f2 = Math.max(style.life(), 34.0f);
        for (int i = n2; i >= 0 && f - (float)i < f2; --i) {
            boolean bl2;
            float f3 = f - (float)i;
            float f4 = Smoke.exhale(i);
            boolean bl3 = bl2 = i >= 27 && i <= 28;
            if (f4 > 0.0f || bl2) {
                for (int j = 0; j < style.perTick(); ++j) {
                    arrayList.add(Smoke.o(track, i, j, f3, bl2 ? style.leak() : f4, bl2 ? style.leakLife() : style.life(), bl2));
                }
            }
            if (!bl || !style.wisp() || i < 6 || i > 54 || i % 2 != 0 || !(f3 < 34.0f)) continue;
            arrayList.add(Smoke.B(track, i, f3));
        }
        arrayList.removeIf(puff -> puff.alpha() <= 0.0f);
        return arrayList;
    }

    private static Puff o(Track track, int n, int n2, float f, float f2, float f3, boolean bl) {
        if (f >= f3) {
            return new Puff(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, false);
        }
        HitProp.Style style = track.emitters.prop.style;
        Emitters emitters = track.emitters;
        int n3 = Emitters.z(n);
        int n4 = n2 * 20;
        Vector3f vector3f = new Vector3f(emitters.direction[n3], emitters.direction[n3 + 1], emitters.direction[n3 + 2]);
        vector3f.add((Smoke.random(n, 1 + n4) - 0.5f) * 0.25f, (Smoke.random(n, 2 + n4) - 0.5f) * 0.15f, (Smoke.random(n, 3 + n4) - 0.5f) * 0.25f).normalize();
        vector3f = track.f(Math.min(n, track.L - 1), vector3f);
        float f4 = 0.11f;
        float f5 = (1.0f - (float)Math.exp(-f4 * f)) / f4;
        float f6 = bl ? 0.03f * f5 : (style.speed() + 0.025f * Smoke.random(n, 4 + n4)) * f2 * f5;
        float f7 = 0.0035f * f + 9.0E-5f * f * f;
        float f8 = f / 16.0f;
        Vector3f vector3f2 = track.place(n, new Vector3f(emitters.mouth[n3], emitters.mouth[n3 + 1], emitters.mouth[n3 + 2]));
        int n5 = Math.min(n, track.L - 1) * 9;
        float f9 = 0.35f * (1.0f - (float)Math.exp(-0.25f * f)) / 0.25f;
        float f10 = vector3f2.x + vector3f.x * f6 + track.s[n5 + 6] * f9 + (float)Math.sin(f * 0.21f + Smoke.random(n, 5 + n4) * 6.283f) * 0.03f * f8;
        float f11 = vector3f2.y + vector3f.y * f6 + f7 + track.s[n5 + 7] * f9 * 0.5f;
        float f12 = vector3f2.z + vector3f.z * f6 + track.s[n5 + 8] * f9 + (float)Math.cos(f * 0.17f + Smoke.random(n, 6 + n4) * 6.283f) * 0.025f * f8;
        float f13 = track.s[n5 + 4];
        float f14 = Math.min(style.size() + style.grow() * f, style.maxSize()) * (0.8f + 0.4f * Smoke.random(n, 7 + n4)) * f13;
        float f15 = Math.min(1.0f, f / 1.5f) * (float)Math.pow(Math.max(0.0f, 1.0f - f / f3), 1.5) * style.alpha() * (0.5f + 0.5f * f2);
        float f16 = Smoke.random(n, 8 + n4) * 6.283f + f * 0.03f * (Smoke.random(n, 9 + n4) - 0.5f);
        return new Puff(f10, f11, f12, f14, f15, f16, false);
    }

    private static Puff B(Track track, int n, float f) {
        int n2 = Emitters.z(n);
        Emitters emitters = track.emitters;
        Vector3f vector3f = track.place(n, new Vector3f(emitters.tip[n2], emitters.tip[n2 + 1], emitters.tip[n2 + 2]));
        float f2 = f / 8.0f;
        float f3 = vector3f.x + (float)Math.sin(f * 0.3f + (float)n * 0.7f) * 0.012f * f2;
        float f4 = vector3f.y + 0.012f * f + 1.0E-4f * f * f;
        float f5 = vector3f.z + (float)Math.cos(f * 0.25f + (float)n) * 0.012f * f2;
        float f6 = track.s[Math.min(n, track.L - 1) * 9 + 4];
        float f7 = (0.022f + 0.0045f * f) * f6;
        float f8 = Math.min(1.0f, f / 2.0f) * (float)Math.pow(Math.max(0.0f, 1.0f - f / 34.0f), 1.4) * 0.32f;
        return new Puff(f3, f4, f5, f7, f8, Smoke.random(n, 10) * 6.283f + f * 0.02f, true);
    }

    public static final class Track {
        public final Emitters emitters;
        public final double anchorX;
        public final double anchorY;
        public final double anchorZ;
        private final float[] s = new float[585];
        private int L;

        public Track(Emitters emitters, double d, double d2, double d3) {
            this.emitters = emitters;
            this.anchorX = d;
            this.anchorY = d2;
            this.anchorZ = d3;
        }

        public void record(int n, double d, double d2, double d3, float f, float f2, boolean bl, double d4, double d5, double d6) {
            if (n != this.L || n > 64) {
                return;
            }
            int n2 = n * 9;
            this.s[n2] = (float)(d - this.anchorX);
            this.s[n2 + 1] = (float)(d2 - this.anchorY);
            this.s[n2 + 2] = (float)(d3 - this.anchorZ);
            this.s[n2 + 3] = f;
            this.s[n2 + 4] = f2;
            this.s[n2 + 5] = bl ? 0.37109375f * f2 : 0.0f;
            this.s[n2 + 6] = (float)d4;
            this.s[n2 + 7] = (float)d5;
            this.s[n2 + 8] = (float)d6;
            ++this.L;
        }

        public int recorded() {
            return this.L;
        }

        public Vector3f place(int n, Vector3f vector3f) {
            int n2 = Math.clamp((long)n, 0, Math.max(0, this.L - 1)) * 9;
            Vector3f vector3f2 = Smoke.facing(this.s[n2 + 3]).transform(new Vector3f((Vector3fc)vector3f).mul(this.s[n2 + 4]));
            return vector3f2.add(this.s[n2], this.s[n2 + 1] - this.s[n2 + 5], this.s[n2 + 2]);
        }

        private Vector3f f(int n, Vector3f vector3f) {
            return Smoke.facing(this.s[n * 9 + 3]).transform(new Vector3f((Vector3fc)vector3f));
        }
    }

    public static final class Emitters {
        final float[] mouth;
        final float[] direction;
        final float[] tip;
        public final HitProp prop;

        private Emitters(HitProp hitProp, int n) {
            this.prop = hitProp;
            this.mouth = new float[n * 3];
            this.direction = new float[n * 3];
            this.tip = new float[n * 3];
        }

        public static Emitters of(EmoteAnimation emoteAnimation, HitProp hitProp) {
            int n = 65;
            Emitters emitters = new Emitters(hitProp, n);
            float[] fArray = new float[EmoteAnimation.VALUES];
            for (int i = 0; i < n; ++i) {
                emoteAnimation.sample(i, 0.0f, fArray);
                MatrixStack matrixStack = Smoke.stagePose();
                matrixStack.push();
                Smoke.o(matrixStack, fArray, EmoteAnimation.Part.HEAD, 0.0f, 0.0f, 0.0f);
                Vector3f vector3f = matrixStack.peek().getPositionMatrix().transformPosition(new Vector3f(0.0f, -0.1125f, -0.26875f));
                Vector3f vector3f2 = matrixStack.peek().getNormalMatrix().transform(new Vector3f(0.0f, -0.15f, -1.0f)).normalize();
                matrixStack.pop();
                Emitters.E(emitters.mouth, i, vector3f);
                Emitters.E(emitters.direction, i, vector3f2);
                Emitters.E(emitters.tip, i, Smoke.propPoint(matrixStack, fArray, hitProp, -(hitProp == HitProp.YART ? 3.3f : 1.0f)));
            }
            return emitters;
        }

        private static void E(float[] fArray, int n, Vector3f vector3f) {
            fArray[n * 3] = vector3f.x;
            fArray[n * 3 + 1] = vector3f.y;
            fArray[n * 3 + 2] = vector3f.z;
        }

        private static int z(int n) {
            return Math.clamp((long)n, 0, 64) * 3;
        }

        public Vector3f tip(float f) {
            int n = (int)Math.floor(Math.max(0.0f, f));
            float f2 = Math.max(0.0f, f) - (float)n;
            int n2 = Emitters.z(n);
            int n3 = Emitters.z(n + 1);
            return new Vector3f(this.tip[n2] + (this.tip[n3] - this.tip[n2]) * f2, this.tip[n2 + 1] + (this.tip[n3 + 1] - this.tip[n2 + 1]) * f2, this.tip[n2 + 2] + (this.tip[n3 + 2] - this.tip[n2 + 2]) * f2);
        }

        public Vector3f lips(int n) {
            int n2 = Emitters.z(n);
            return new Vector3f(this.mouth[n2], this.mouth[n2 + 1], this.mouth[n2 + 2]);
        }
    }

    public record Puff(float x, float y, float z, float size, float alpha, float angle, boolean tip) {
    }
}

