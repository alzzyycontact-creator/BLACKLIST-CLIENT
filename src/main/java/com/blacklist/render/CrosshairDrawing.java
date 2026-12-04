/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.util.BitSet;

public final class CrosshairDrawing {
    public static final int GRID = 15;
    public static final int CENTER = 7;
    private static final int j = 225;
    private static final int S = 57;
    public static final CrosshairDrawing EMPTY = new CrosshairDrawing(new BitSet(225));
    public static final CrosshairDrawing DEFAULT;
    private final BitSet Y;

    private CrosshairDrawing(BitSet bitSet) {
        this.Y = bitSet;
    }

    private static int r(int n, int n2) {
        if (n < 0 || n2 < 0 || n >= 15 || n2 >= 15) {
            throw new IndexOutOfBoundsException("Cell outside the drawing");
        }
        return n2 * 15 + n;
    }

    public boolean filled(int n, int n2) {
        return this.Y.get(CrosshairDrawing.r(n, n2));
    }

    public boolean isEmpty() {
        return this.Y.isEmpty();
    }

    public int count() {
        return this.Y.cardinality();
    }

    public CrosshairDrawing with(int n, int n2, boolean bl) {
        int n3 = CrosshairDrawing.r(n, n2);
        if (this.Y.get(n3) == bl) {
            return this;
        }
        BitSet bitSet = (BitSet)this.Y.clone();
        bitSet.set(n3, bl);
        return new CrosshairDrawing(bitSet);
    }

    public String encode() {
        StringBuilder stringBuilder = new StringBuilder(57);
        for (int i = 0; i < 57; ++i) {
            int n = 0;
            for (int j = 0; j < 4; ++j) {
                if (!this.Y.get(i * 4 + j)) continue;
                n |= 8 >> j;
            }
            stringBuilder.append(Character.forDigit(n, 16));
        }
        return stringBuilder.toString();
    }

    public static CrosshairDrawing decode(String string) {
        if (string == null || string.length() != 57) {
            throw new IllegalArgumentException("Expected 57 hex digits");
        }
        BitSet bitSet = new BitSet(225);
        for (int i = 0; i < 57; ++i) {
            int n = Character.digit(string.charAt(i), 16);
            if (n < 0) {
                throw new IllegalArgumentException("Expected hex digits");
            }
            for (int j = 0; j < 4; ++j) {
                if ((n & 8 >> j) == 0) continue;
                if (i * 4 + j >= 225) {
                    throw new IllegalArgumentException("Cell outside the drawing");
                }
                bitSet.set(i * 4 + j);
            }
        }
        return new CrosshairDrawing(bitSet);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object object) {
        if (!(object instanceof CrosshairDrawing)) return false;
        CrosshairDrawing crosshairDrawing = (CrosshairDrawing)object;
        if (!this.Y.equals(crosshairDrawing.Y)) return false;
        return true;
    }

    public int hashCode() {
        return this.Y.hashCode();
    }

    static {
        BitSet bitSet = new BitSet(225);
        bitSet.set(CrosshairDrawing.r(7, 7));
        for (int i = 2; i <= 4; ++i) {
            bitSet.set(CrosshairDrawing.r(7 - i, 7));
            bitSet.set(CrosshairDrawing.r(7 + i, 7));
            bitSet.set(CrosshairDrawing.r(7, 7 - i));
            bitSet.set(CrosshairDrawing.r(7, 7 + i));
        }
        DEFAULT = new CrosshairDrawing(bitSet);
    }
}

