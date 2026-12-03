/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.OreMarkers
 *  com.blacklist.loader.OreMarkers$Settings
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.OreMarkers;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class r9
implements OreMarkers {
    private static final int c = 32;
    private final List<z> F = new ArrayList<z>();
    private final PriorityQueue<z> f = new PriorityQueue<z>(Comparator.comparingDouble(z::a).reversed());
    private boolean i;
    private BlockPos H;
    private int U;
    private int P;
    private int S;
    private ClientWorld b;

    public void reset() {
        this.F.clear();
        this.f.clear();
        this.H = null;
        this.b = null;
        this.S = 0;
        this.P = 0;
        this.i = false;
    }

    public void scan(OreMarkers.Settings settings, Set<Block> set) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n2 = ((Double)settings.range().getValue()).intValue();
        BlockPos blockPos = minecraftClient.player.getBlockPos();
        if (this.b != minecraftClient.world || this.H == null || this.U != n2 || this.H.getSquaredDistance(blockPos) > 64.0) {
            this.reset();
            this.b = minecraftClient.world;
            this.H = blockPos;
            this.U = n2;
        }
        if (this.S > 0) {
            --this.S;
            return;
        }
        int n3 = n2 * 2 + 1;
        int n4 = n3 * n3 * n3;
        BlockPos$Mutable mutable = new BlockPos$Mutable();
        int n5 = 0;
        while (n5 < 8192 && this.P < n4) {
            int n6;
            int n7;
            int n8 = this.P % n3;
            int n9 = this.P / n3 % n3;
            int n10 = this.P / (n3 * n3);
            int n11 = r9.d(n10);
            if (n11 * n11 + (n7 = r9.d(n8)) * n7 + (n6 = r9.d(n9)) * n6 <= n2 * n2) {
                Block block;
                mutable.set(this.H.getX() + n11, this.H.getY() + n7, this.H.getZ() + n6);
                WorldChunk worldChunk = minecraftClient.world.method_2935().getWorldChunk(mutable.getX() >> 4, mutable.getZ() >> 4);
                if (worldChunk != null && mutable.getY() >= minecraftClient.world.getBottomY() && mutable.getY() <= minecraftClient.world.getTopYInclusive() && set.contains(block = worldChunk.getBlockState(mutable).getBlock())) {
                    int n12 = 0xFF000000 | (Integer)settings.colors().get(block);
                    this.f.add(new z(mutable.toImmutable(), block, n12, mutable.getSquaredDistance(this.H), 0));
                    while (this.f.size() > ((Double)settings.maxOres().getValue()).intValue()) {
                        this.f.poll();
                    }
                }
            }
            ++n5;
            ++this.P;
        }
        if (!this.i || this.P >= n4) {
            this.F.clear();
            this.F.addAll(this.f);
            this.F.sort(Comparator.comparingDouble(z::a));
            this.a(settings.groups());
        }
        if (this.P >= n4) {
            this.i = true;
            this.P = 0;
            this.f.clear();
            this.S = 10;
        }
    }

    private void a(Map<Block, String> map) {
        HashMap<BlockPos, Integer> hashMap = new HashMap<BlockPos, Integer>(this.F.size() * 2);
        for (int i2 = 0; i2 < this.F.size(); ++i2) {
            hashMap.put(this.F.get(i2).s(), i2);
        }
        boolean[] blArray = new boolean[this.F.size()];
        ArrayDeque<Integer> arrayDeque = new ArrayDeque<Integer>();
        for (int i3 = 0; i3 < this.F.size(); ++i3) {
            if (blArray[i3]) continue;
            blArray[i3] = true;
            z z2 = this.F.get(i3);
            String string = r9.Q(map, z2.I());
            int n2 = 0;
            arrayDeque.add(i3);
            while (!arrayDeque.isEmpty()) {
                BlockPos blockPos = this.F.get((Integer)arrayDeque.poll()).s();
                ++n2;
                for (int i4 = -1; i4 <= 1; ++i4) {
                    for (int i5 = -1; i5 <= 1; ++i5) {
                        for (int i6 = -1; i6 <= 1; ++i6) {
                            Integer n3 = (Integer)hashMap.get(blockPos.method_10069(i4, i5, i6));
                            if (n3 == null || blArray[n3] || !r9.Q(map, this.F.get(n3).I()).equals(string)) continue;
                            blArray[n3.intValue()] = true;
                            arrayDeque.add(n3);
                        }
                    }
                }
            }
            this.F.set(i3, z2.S(n2));
        }
    }

    private static String Q(Map<Block, String> map, Block block) {
        String string = map.get(block);
        return "Base Blocks".equals(string) ? block.getName().getString() : string;
    }

    private static int d(int n2) {
        return n2 == 0 ? 0 : (n2 % 2 == 1 ? (n2 + 1) / 2 : -n2 / 2);
    }

    public void render(OreMarkers.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.b != minecraftClient.world) {
            return;
        }
        EspStyle espStyle = settings.style();
        try {
            int n2 = 0;
            int n3 = 0;
            double d2 = (Double)settings.range().getValue();
            Vec3d vec3d = minecraftClient.player.getEntityPos();
            for (z z2 : this.F) {
                Vec3d vec3d2;
                double d3;
                BlockPos blockPos = z2.s();
                WorldChunk worldChunk = minecraftClient.world.method_2935().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                if (worldChunk == null || worldChunk.getBlockState(blockPos).getBlock() != z2.I() || (d3 = vec3d.distanceTo(vec3d2 = Vec3d.ofCenter(blockPos))) >= d2) continue;
                if (n2++ < ((Double)settings.maxOres().getValue()).intValue()) {
                    int n4 = (Boolean)settings.oreColors().getValue() != false ? ColorUtil.fade((int)z2.e(), (double)EspStyle.fade((double)d3, (double)d2)) : espStyle.color(z2.e(), d3, d2, 1.0, blockPos.hashCode());
                    espStyle.box(new Box(blockPos).expand(0.003), (String)settings.overlayStyle().getValue(), n4);
                    if (!((Boolean)settings.labels().getValue()).booleanValue() || z2.K() <= 0 || n3 >= 32 || n4 >>> 24 == 0) continue;
                    ++n3;
                    String string = r9.Q(settings.groups(), z2.I()) + (String)(z2.K() > 1 ? " x" + z2.K() : "") + " \u00b7 " + Math.round(d3) + "m";
                    espStyle.label(vec3d2.add(0.0, 0.85, 0.0), string, n4);
                    continue;
                }
                break;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Ore overlay failed", (Throwable)runtimeException);
        }
    }

    private static final class z {
        private final BlockPos n;
        private final Block Q;
        private final int C;
        private final double u;
        private final int F;

        private z(BlockPos blockPos, Block block, int n2, double d2, int n3) {
            this.n = blockPos;
            this.Q = block;
            this.C = n2;
            this.u = d2;
            this.F = n3;
        }

        z S(int n2) {
            return new z(this.n, this.Q, this.C, this.u, n2);
        }




        public BlockPos s() {
            return this.n;
        }

        public Block I() {
            return this.Q;
        }

        public int e() {
            return this.C;
        }

        public double a() {
            return this.u;
        }

        public int K() {
            return this.F;
        }
    }
}

