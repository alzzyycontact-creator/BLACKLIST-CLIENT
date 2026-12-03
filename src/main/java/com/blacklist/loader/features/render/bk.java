/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PassageScan
 *  com.blacklist.loader.PassageScan$Host
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.PassageScan;
import com.blacklist.loader.features.render.t;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class bk
implements PassageScan {
    public static final int h = 8192;
    public static final int s = 2048;
    public static final int v = 65536;
    private static final int J = 8192;
    private final Map<Long, Map<BlockPos, Integer>> c = new HashMap<Long, Map<BlockPos, Integer>>();
    private final Set<Long> f = new HashSet<Long>();
    private final ArrayDeque<Long> G = new ArrayDeque();
    private final Map<Long, t.p> g = new HashMap<Long, t.p>();
    private final Set<Long> z = new HashSet<Long>();
    private Map<BlockPos, Integer> Z;
    private List<k> U = List.of();
    private ClientWorld T;
    private WorldChunk e;
    private long M;
    private int O;
    private int S;
    private int N;
    private int tV;
    private boolean n;

    public void start(ClientWorld clientWorld) {
        this.s();
        this.T = clientWorld;
    }

    public void stop() {
        this.s();
        this.T = null;
    }

    public int passages() {
        return this.tV;
    }

    public void chunkLoaded(ClientWorld clientWorld, WorldChunk worldChunk) {
        if (this.T == clientWorld) {
            this.r(worldChunk.getPos());
        }
    }

    public void chunkUnloaded(PassageScan.Host host, ClientWorld clientWorld, WorldChunk worldChunk, boolean bl) {
        if (this.T != clientWorld) {
            return;
        }
        if (!bl) {
            this.s();
            this.T = null;
            return;
        }
        long l5 = worldChunk.getPos().toLong();
        this.O(l5);
        this.f.remove(l5);
        this.G.remove(l5);
        if (this.e != null && this.M == l5) {
            this.i();
        }
        this.r(worldChunk.getPos());
        this.Z(host);
    }

    private void s() {
        this.c.clear();
        this.f.clear();
        this.G.clear();
        this.g.clear();
        this.z.clear();
        this.U = List.of();
        this.N = 0;
        this.t = 0;
        this.n = false;
        this.i();
    }

    private void i() {
        this.e = null;
        this.Z = null;
        this.O = 0;
    }

    private void O(long l5) {
        Map<BlockPos, Integer> map = this.c.remove(l5);
        if (map != null) {
            this.t -= map.size();
        }
    }

    private static int W() {
        return Math.clamp((long)MinecraftClient.getInstance().options.getViewDistance().getValue().intValue(), 1, 32);
    }

    private static boolean K(ChunkPos chunkPos) {
        ChunkPos chunkPos2 = MinecraftClient.getInstance().player.getChunkPos();
        int n2 = bk.W();
        return Math.abs((long)chunkPos.x - (long)chunkPos2.x) <= (long)n2 && Math.abs((long)chunkPos.z - (long)chunkPos2.z) <= (long)n2;
    }

    private void R(long l5) {
        ChunkPos chunkPos = new ChunkPos(l5);
        if (!bk.K(chunkPos) || this.T.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) == null) {
            return;
        }
        if (this.f.add(l5)) {
            this.G.addLast(l5);
        }
    }

    private void r(ChunkPos chunkPos) {
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                long l5 = ChunkPos.toLong(chunkPos.x + i2, chunkPos.z + i3);
                if (this.e != null && this.M == l5) {
                    this.i();
                }
                this.O(l5);
                this.R(l5);
            }
        }
    }

    public void blockUpdate(ClientWorld clientWorld, BlockPos blockPos) {
        if (this.T != clientWorld) {
            return;
        }
        if (this.z.size() < 4096) {
            this.z.add(ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4));
        } else {
            this.c.clear();
            this.t = 0;
            this.N = 0;
        }
    }

    private t.p h(BlockPos blockPos) {
        if (this.T.isOutOfHeightLimit(blockPos)) {
            return t.p.d;
        }
        t.p p2 = this.g.get(blockPos.asLong());
        if (p2 != null) {
            return p2;
        }
        WorldChunk worldChunk = this.T.getChunkManager().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        if (worldChunk == null) {
            return t.p.d;
        }
        ++this.S;
        VoxelShape voxelShape = worldChunk.getBlockState(blockPos).getCollisionShape(this.T, blockPos);
        t.p p3 = voxelShape.equals(VoxelShapes.fullCube()) ? t.p.j : t.p.F;
        this.g.put(blockPos.asLong(), p3);
        return p3;
    }

    public void tick(PassageScan.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.T != minecraftClient.world) {
            this.s();
            this.T = minecraftClient.world;
        }
        if (this.N++ % 20 == 0) {
            this.f();
        }
        if (!this.z.isEmpty()) {
            for (long l5 : this.z) {
                this.r(new ChunkPos(l5));
            }
            this.z.clear();
            this.Z(host);
        }
        this.g.clear();
        this.S = 0;
        boolean bl = false;
        for (int i2 = 0; i2 < 2048 && this.S < 8064; ++i2) {
            int n2;
            if (this.e == null) {
                Long l9 = this.G.pollFirst();
                if (l9 == null) break;
                this.f.remove(l9);
                ChunkPos chunkPos = new ChunkPos(l9);
                this.e = this.T.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z);
                if (this.e == null || !bk.K(chunkPos)) {
                    this.e = null;
                    continue;
                }
                this.M = l9;
                this.Z = new HashMap<BlockPos, Integer>();
                this.O = 0;
            }
            if (this.O >= 256 * (n2 = this.T.getHeight())) {
                this.O(this.M);
                this.c.put(this.M, this.Z);
                this.t += this.Z.size();
                this.i();
                bl = true;
                continue;
            }
            int n3 = this.O++;
            int n4 = this.T.getBottomY() + n3 % n2;
            int n5 = this.e.getSectionIndex(n4);
            if (this.e.getSectionArray()[n5].isEmpty()) {
                this.O += Math.min(16 - (n4 & 0xF), n2 - n3 % n2);
                continue;
            }
            int n6 = n3 / n2;
            BlockPos blockPos = new BlockPos(this.e.getPos().getStartX() + n6 / 16, n4, this.e.getPos().getStartZ() + n6 % 16);
            int n7 = com.blacklist.loader.features.render.t.k(blockPos, this.T.getTopYInclusive(), this::h);
            if (n7 < 0) continue;
            if (this.Z.size() < 8192 && this.t + this.Z.size() < 65536) {
                this.Z.put(blockPos, n7);
                continue;
            }
            if (this.n) continue;
            this.n = true;
            BlacklistLog.info((String)"BaseFinding", (String)"Holes ESP dense-result ceiling reached; nearest retained markers remain visible", (Object[])new Object[0]);
        }
        this.g.clear();
        if (bl || this.N % 20 == 0) {
            this.Z(host);
        }
    }

    private void f() {
        Iterator object = new ArrayList<Long>(this.c.keySet()).iterator();
        while (object.hasNext()) {
            long l9 = object.next();
            ChunkPos chunkPos = new ChunkPos(l9);
            if (bk.K(chunkPos) && this.T.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) != null) continue;
            this.O(l9);
        }
        if (!(this.e == null || bk.K(this.e.getPos()) && this.T.getChunkManager().getWorldChunk(this.e.getPos().x, this.e.getPos().z) == this.e)) {
            this.i();
        }
        this.G.removeIf(l5 -> {
            boolean bl;
            ChunkPos chunkPos = new ChunkPos((long)l5);
            boolean bl2 = bl = !bk.K(chunkPos) || this.T.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) == null;
            if (bl) {
                this.f.remove(l5);
            }
            return bl;
        });
        object = MinecraftClient.getInstance().player.getChunkPos();
        int n2 = bk.W();
        ArrayList<Long> arrayList = new ArrayList<Long>();
        for (int i2 = ((ChunkPos)object).x - n2; i2 <= ((ChunkPos)object).x + n2; ++i2) {
            for (int i3 = ((ChunkPos)object).z - n2; i3 <= ((ChunkPos)object).z + n2; ++i3) {
                long l10 = ChunkPos.toLong(i2, i3);
                if (this.c.containsKey(l10) || this.e != null && this.M == l10 || this.T.getChunkManager().getWorldChunk(i2, i3) == null || this.f.contains(l10)) continue;
                arrayList.add(l10);
            }
        }
        arrayList.sort(Comparator.comparingDouble(arg_0 -> bk.d((ChunkPos)object, arg_0)));
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            long l11 = (Long)iterator.next();
            this.R(l11);
        }
    }

    public void markersChanged(PassageScan.Host host) {
        this.Z(host);
    }

    private void Z(PassageScan.Host host) {
        if (this.T == null || MinecraftClient.getInstance().player == null) {
            this.U = List.of();
            return;
        }
        Vec3d vec3d = MinecraftClient.getInstance().player.getEntityPos();
        this.U = this.c.values().stream().flatMap(map -> map.entrySet().stream()).map(entry -> new k((BlockPos)entry.getKey(), (Integer)entry.getValue())).sorted(Comparator.comparingDouble(k2 -> k2.M().getSquaredDistance(vec3d))).limit(host.markerLimit()).toList();
    }

    public void draw(PassageScan.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.T != minecraftClient.world) {
            return;
        }
        int n2 = Math.clamp((long)host.opacity(), 0, 255);
        if (n2 == 0) {
            return;
        }
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        int n3 = bk.W();
        for (k k2 : this.U) {
            if (Math.abs((long)(k2.M().getX() >> 4) - (long)chunkPos.x) > (long)n3 || Math.abs((long)(k2.M().getZ() >> 4) - (long)chunkPos.z) > (long)n3) continue;
            int n4 = k2.K() == 0 ? host.singleColor() : host.wideColor();
            GizmoDrawing.box(com.blacklist.loader.features.render.t.R(k2.M(), k2.K()), DrawStyle.filled(n2 << 24 | n4 & 0xFFFFFF)).ignoreOcclusion();
        }
    }

    private static /* synthetic */ double d(ChunkPos chunkPos, Long l5) {
        ChunkPos chunkPos2 = new ChunkPos(l5);
        return Math.pow(chunkPos2.x - chunkPos.x, 2.0) + Math.pow(chunkPos2.z - chunkPos.z, 2.0);
    }

    private static final class k {
        private final BlockPos D;
        private final int t;

        private k(BlockPos blockPos, int n2) {
            this.D = blockPos;
            this.t = n2;
        }




        public BlockPos M() {
            return this.D;
        }

        public int K() {
            return this.tV;
        }
    }
}

