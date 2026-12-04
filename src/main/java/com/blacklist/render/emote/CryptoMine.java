/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.render.emote;

import com.blacklist.render.Poses;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class CryptoMine {
    public static final String ROCK = "crypto_rock";
    public static final String PICKAXE = "diamond_pickaxe";
    public static final int INTRO = 10;
    public static final int PERIOD = 18;
    public static final int IMPACT = 8;
    public static final float STRIKE_X = -0.3672f;
    public static final float STRIKE_Y = 0.37802f;
    public static final float STRIKE_Z = 0.43596f;
    public static final float OUT_X = -0.6f;
    public static final float OUT_Z = -0.8f;
    public static final int COINS_PER_HIT = 8;
    public static final int CHIPS_PER_HIT = 5;
    public static final float COIN_LIFE = 28.0f;
    public static final float CHIP_LIFE = 9.0f;
    public static final float COIN_SCALE = 0.54f;
    private static final float X = 0.03f;
    private static final float y = 0.08f;
    private static final float u = 0.03f;
    private static final float o = 0.42f;
    private static final float I = 0.4f;
    private static final int[] Q = new int[]{0, 0, 0, 0, 2, 2, 1, 3, 4};
    public static final float[] CHIP_MESH = CryptoMine.g(0.046875f, 0.03125f);

    private CryptoMine() {
    }

    public static void placeTool(MatrixStack matrixStack, double d, double d2, double d3, double d4, double d5, double d6, double d7) {
        matrixStack.translate(d / 16.0, d2 / 16.0, d3 / 16.0);
        Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationZYX((float)d6, (float)d5, (float)d4));
        matrixStack.scale((float)d7, (float)d7, (float)d7);
    }

    public static float hitTime(int n) {
        return 18.0f + (float)n * 18.0f;
    }

    public static int latestHit(float f) {
        return f < CryptoMine.hitTime(0) ? -1 : (int)Math.floor((f - CryptoMine.hitTime(0)) / 18.0f);
    }

    public static float sinceHit(float f) {
        int n = CryptoMine.latestHit(f);
        return n < 0 ? -1.0f : f - CryptoMine.hitTime(n);
    }

    public static List<Coin> coins(float f) {
        int n;
        ArrayList<Coin> arrayList = new ArrayList<Coin>();
        int n2 = CryptoMine.latestHit(f);
        if (n2 < 0) {
            return arrayList;
        }
        for (int i = n = Math.max(0, n2 - (int)Math.ceil(1.5555555820465088)); i <= n2; ++i) {
            float f2 = f - CryptoMine.hitTime(i);
            if (f2 >= 28.0f) continue;
            for (int j = 0; j < 8; ++j) {
                arrayList.add(CryptoMine.b(i, j, f2));
            }
        }
        return arrayList;
    }

    private static Coin b(int n, int n2, float f) {
        float f2 = (CryptoMine.roll(n, n2, 0) - 0.5f) * 2.5f;
        float f3 = 0.045f + 0.075f * CryptoMine.roll(n, n2, 1);
        float f4 = 0.19f + 0.12f * CryptoMine.roll(n, n2, 2);
        float f5 = CryptoMine.roll(n, n2, 3) * 2.0f;
        f = Math.max(0.0f, f - f5);
        float[] fArray = CryptoMine.s(0.37802f, f4, 0.08f, f);
        float f6 = fArray[1];
        float f7 = (float)Math.cos(f2);
        float f8 = (float)Math.sin(f2);
        float f9 = -0.6f * f7 - -0.8f * f8;
        float f10 = -0.6f * f8 + -0.8f * f7;
        float f11 = Math.min(1.0f, f / 2.0f);
        float f12 = Math.clamp((26.0f - f - f5) / 5.0f, 0.0f, 1.0f);
        float f13 = 0.55f + 0.6f * CryptoMine.roll(n, n2, 4);
        return new Coin(Q[(int)(CryptoMine.roll(n, n2, 5) * (float)Q.length) % Q.length], -0.3672f + f9 * f3 * f6, fArray[0], 0.43596f + f10 * f3 * f6, f * f13 + CryptoMine.roll(n, n2, 6) * 6.28f, f * f13 * 0.6f + CryptoMine.roll(n, n2, 7) * 6.28f, 0.54f * (0.4f + 0.6f * f11) * f12);
    }

    public static List<Chip> chips(float f) {
        ArrayList<Chip> arrayList = new ArrayList<Chip>();
        int n = CryptoMine.latestHit(f);
        if (n < 0) {
            return arrayList;
        }
        float f2 = f - CryptoMine.hitTime(n);
        if (f2 >= 9.0f) {
            return arrayList;
        }
        for (int i = 0; i < 5; ++i) {
            float f3 = (CryptoMine.roll(n, i + 40, 0) - 0.5f) * 2.2f;
            float f4 = 0.06f + 0.08f * CryptoMine.roll(n, i + 40, 1);
            float f5 = 0.1f + 0.1f * CryptoMine.roll(n, i + 40, 2);
            float[] fArray = CryptoMine.s(0.37802f, f5, 0.03f, f2);
            float f6 = (float)Math.cos(f3);
            float f7 = (float)Math.sin(f3);
            float f8 = -0.6f * f6 - -0.8f * f7;
            float f9 = -0.6f * f7 + -0.8f * f6;
            arrayList.add(new Chip(-0.3672f + f8 * f4 * fArray[1], fArray[0], 0.43596f + f9 * f4 * fArray[1], f2 * (0.7f + CryptoMine.roll(n, i + 40, 3)), (0.05f + 0.05f * CryptoMine.roll(n, i + 40, 4)) * Math.clamp((9.0f - f2) / 3.0f, 0.0f, 1.0f)));
        }
        return arrayList;
    }

    private static float[] s(float f, float f2, float f3, float f4) {
        float f5 = (f2 + (float)Math.sqrt(f2 * f2 + 0.06f * Math.max(0.0f, f - f3))) / 0.03f;
        if (f4 <= f5) {
            return new float[]{f + f2 * f4 - 0.015f * f4 * f4, f4};
        }
        float f6 = f4 - f5;
        float f7 = (0.03f * f5 - f2) * 0.42f;
        float f8 = f3 + Math.max(0.0f, f7 * f6 - 0.015f * f6 * f6);
        return new float[]{f8, f5 + f6 * 0.4f};
    }

    static float roll(int n, int n2, int n3) {
        int n4 = n * 73856093 ^ n2 * 19349663 ^ n3 * 83492791;
        n4 = (n4 ^ n4 >>> 13) * 1274126177;
        n4 ^= n4 >>> 16;
        return (float)(n4 & 0xFFFF) / 65536.0f;
    }

    private static float[] g(float f, float f2) {
        float[][] fArrayArray = new float[][]{{-0.5f, -0.5f, -0.5f}, {0.5f, -0.5f, -0.5f}, {0.5f, 0.5f, -0.5f}, {-0.5f, 0.5f, -0.5f}, {-0.5f, -0.5f, 0.5f}, {0.5f, -0.5f, 0.5f}, {0.5f, 0.5f, 0.5f}, {-0.5f, 0.5f, 0.5f}};
        int[][] nArrayArray = new int[][]{{0, 3, 2, 1}, {4, 5, 6, 7}, {0, 1, 5, 4}, {3, 7, 6, 2}, {0, 4, 7, 3}, {1, 2, 6, 5}};
        float[] fArray = new float[nArrayArray.length * 6 * 5];
        int n = 0;
        for (int[] nArray : nArrayArray) {
            for (int n2 : new int[]{nArray[0], nArray[1], nArray[2], nArray[0], nArray[2], nArray[3]}) {
                fArray[n++] = fArrayArray[n2][0];
                fArray[n++] = fArrayArray[n2][1];
                fArray[n++] = fArrayArray[n2][2];
                fArray[n++] = f;
                fArray[n++] = f2;
            }
        }
        return fArray;
    }

    public record Coin(int kind, float x, float y, float z, float yaw, float pitch, float scale) {
    }

    public record Chip(float x, float y, float z, float spin, float scale) {
    }
}

