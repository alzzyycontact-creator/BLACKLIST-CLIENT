/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.wp;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;

public final class wt {
    private static final Set<Block> v = Set.of(Blocks.field_10327, Blocks.field_23152, Blocks.field_10485, Blocks.field_46797, Blocks.field_10282, Blocks.field_10502);
    private static final Set<Block> L = Set.of(Blocks.field_10034, Blocks.field_10380, Blocks.field_16328, Blocks.field_10312, Blocks.field_10200, Blocks.field_10228);
    private static final Set<Block> z = Set.of(Blocks.field_9980, Blocks.field_10181, Blocks.field_16333, Blocks.field_16334, Blocks.field_10535, Blocks.field_10105, Blocks.field_10414, Blocks.field_10333, Blocks.field_16329, Blocks.field_10083, Blocks.field_16335, Blocks.field_16337, Blocks.field_16336, Blocks.field_16331, Blocks.field_17563);
    private static final Set<Block> G = Set.of(Blocks.field_10033, Blocks.field_10285, Blocks.field_27115, Blocks.field_10085, Blocks.field_10205, Blocks.field_10201, Blocks.field_10234, Blocks.field_22108, Blocks.field_10002, Blocks.field_28892, Blocks.field_28900, Blocks.field_28896);

    public static boolean W(BlockState blockState) {
        return (blockState.isOf(Blocks.field_20422) || blockState.isOf(Blocks.field_20421)) && blockState.get(Properties.HONEY_LEVEL) == 5;
    }

    public static i q(BlockState blockState, int n2, boolean bl) {
        Block block = blockState.getBlock();
        if (block instanceof ShulkerBoxBlock || v.contains(block) || wt.W(blockState)) {
            return i.s;
        }
        if (blockState.isOf(Blocks.field_10443)) {
            return bl ? i.Z : i.s;
        }
        if (L.contains(block)) {
            return i.Z;
        }
        if (z.contains(block)) {
            return i.L;
        }
        if (G.contains(block) || block instanceof StainedGlassBlock || block instanceof StainedGlassPaneBlock) {
            return i.P;
        }
        if (blockState.isOf(Blocks.field_28888) && blockState.get(Properties.AXIS) != Direction$Axis.field_11052) {
            return i.v;
        }
        if (blockState.isOf(Blocks.field_29031) || n2 >= 16 && blockState.isOf(Blocks.field_28888)) {
            return i.v;
        }
        return i.q;
    }

    public static enum i {

        q,
        Z,
        L,
        P,
        v,
        s;

    }

    public static final class h {
        private final Map<Integer, r> N = new HashMap<Integer, r>();
        private final s X = new s();
        private r G;
        private int W;

        public void clear() {
            this.N.clear();
            this.G = null;
        }

        public int l() {
            return this.N.size();
        }

        public i G(BlockState blockState, int n2, boolean bl) {
            return this.X.Z(blockState, n2, bl);
        }

        public void z(BlockState blockState, int n2, boolean bl, boolean bl2) {
            this.S(blockState, 0, n2, 0, bl, bl2);
        }

        public void S(BlockState blockState, int n2, int n3, int n4, boolean bl, boolean bl2) {
            this.j(this.X.Z(blockState, n3, bl), blockState, n2, n3, n4, bl, bl2);
        }

        public void j(i i2, BlockState blockState, int n2, int n3, int n4, boolean bl, boolean bl2) {
            r r10;
            if (i2 == i.q || i2 == i.v && !bl2) {
                return;
            }
            int n5 = n3 >> 4;
            r r11 = r10 = this.G != null && this.W == n5 ? this.G : this.N.get(n5);
            if (r10 == null) {
                r10 = new r(n3);
                this.N.put(n5, r10);
            }
            this.G = r10;
            this.W = n5;
            if (blockState.isOf(Blocks.field_10443) && !bl) {
                ++r10.e;
            }
            if (i2 != i.v) {
                r10.c(n2, n3, n4);
            }
            switch (i2.ordinal()) {
                case 1: {
                    ++r10.G;
                    break;
                }
                case 2: {
                    ++r10.B;
                    break;
                }
                case 3: {
                    ++r10.N;
                    break;
                }
                case 4: {
                    ++r10.f;
                    break;
                }
                case 5: {
                    ++r10.z;
                    if (!r10.u.isEmpty()) break;
                    r10.u = blockState.getBlock().getName().getString();
                    r10.o = n3;
                    break;
                }
            }
        }

        public wp k(String string, int n2, int n3) {
            return this.U(string, n2, n3, 1);
        }

        public wp U(String string, int n2, int n3, int n4) {
            wp wp2 = wp.l;
            for (r r10 : this.N.values()) {
                wp wp3 = r10.j();
                boolean bl = wp3.K(string, n2, n3, n4);
                boolean bl2 = wp2.K(string, n2, n3, n4);
                if ((!bl || bl2) && (bl != bl2 || wp3.Q() <= wp2.Q() && (wp3.Q() != wp2.Q() || wp3.k() >= wp2.k()))) continue;
                wp2 = wp3;
            }
            return wp2;
        }

        private static final class r {
            int G;
            int B;
            int N;
            int f;
            int z;
            int o;
            int e;
            String u = "";
            int V = 16;
            int C = Integer.MAX_VALUE;
            int E = 16;
            int s;
            int A = Integer.MIN_VALUE;
            int k;

            r(int n2) {
                this.o = n2;
            }

            void c(int n2, int n3, int n4) {
                this.V = Math.min(this.V, n2);
                this.C = Math.min(this.C, n3);
                this.E = Math.min(this.E, n4);
                this.s = Math.max(this.s, n2 + 1);
                this.A = Math.max(this.A, n3 + 1);
                this.k = Math.max(this.k, n4 + 1);
            }

            wp j() {
                Box box = this.C == Integer.MAX_VALUE ? null : new Box(this.V, this.C, this.E, this.s, this.A, this.k);
                return new wp(this.G, this.B, this.N, this.f, this.z, this.o, this.u, box, this.e);
            }
        }
    }

    public static final class s {
        private static final i[] m = i.values();
        private static final int O = 256;
        private final BlockState[] w = new BlockState[256];
        private final byte[] x = new byte[256];
        private final byte[] W = new byte[256];
        private boolean H;

        public i Z(BlockState blockState, int n2, boolean bl) {
            int n3;
            if (bl != this.H) {
                this.clear();
                this.H = bl;
            }
            if (this.w[n3 = System.identityHashCode(blockState) & 0xFF] != blockState) {
                this.x[n3] = (byte)wt.q(blockState, 15, bl).ordinal();
                this.W[n3] = (byte)wt.q(blockState, 16, bl).ordinal();
                this.w[n3] = blockState;
            }
            return m[n2 >= 16 ? this.W[n3] : this.x[n3]];
        }

        public void clear() {
            Arrays.fill(this.w, null);
        }
    }
}

