/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class t {
    public static final int w = 4;

    public static boolean u(BlockPos blockPos, int n2, q q2) {
        int n3 = n2 == 1 ? 1 : 0;
        int n4 = n2 == 2 ? 1 : 0;
        int n5 = n2 == 0 ? 1 : 3;
        for (int i2 = 0; i2 < n5; ++i2) {
            BlockPos blockPos2 = blockPos.method_10069(n3 * i2, 0, n4 * i2);
            if (q2.y(blockPos2) != p.F) {
                return false;
            }
            if (n2 != 2 && (q2.y(blockPos2.north()) != p.j || q2.y(blockPos2.south()) != p.j)) {
                return false;
            }
            if (n2 == 1 || q2.y(blockPos2.east()) == p.j && q2.y(blockPos2.west()) == p.j) continue;
            return false;
        }
        return n2 == 0 || q2.y(blockPos.method_10069(-n3, 0, -n4)) == p.j && q2.y(blockPos.method_10069(n3 * 3, 0, n4 * 3)) == p.j;
    }

    public static int k(BlockPos blockPos, int n2, q q2) {
        if (blockPos.getY() > n2 - 3 || q2.y(blockPos) != p.F) {
            return -1;
        }
        for (int i2 = 0; i2 < 3; ++i2) {
            boolean bl = true;
            for (int i3 = 0; i3 < 4; ++i3) {
                if (t.u(blockPos.up(i3), i2, q2)) continue;
                bl = false;
                break;
            }
            if (!bl) continue;
            return i2;
        }
        return -1;
    }

    public static Box R(BlockPos blockPos, int n2) {
        return new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + (n2 == 1 ? 3 : 1), blockPos.getY() + 4, blockPos.getZ() + (n2 == 2 ? 3 : 1));
    }

    private t() {
    }

    @FunctionalInterface
    public static interface q {
        public p y(BlockPos var1);
    }

    public static enum p {

        F,
        j,
        d;

    }
}

