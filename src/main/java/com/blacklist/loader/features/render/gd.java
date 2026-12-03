/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.LightSurvey
 *  com.blacklist.loader.LightSurvey$Host
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.LightSurvey;
import com.blacklist.loader.features.render.bz;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class gd
implements LightSurvey {
    private final Map<Long, List<bz.x>> t = new HashMap<Long, List<bz.x>>();
    private List<n> B = List.of();
    private ClientWorld K;
    private ChunkPos a;
    private int p;
    private int L;
    private int T;
    private List<ChunkPos> k = List.of();
    private byte[] O;
    private int y;
    private int D;
    private boolean e;
    private final BlockPos.Mutable S = new BlockPos.Mutable();
    private static final int J = 32768;

    public void reset() {
        this.t.clear();
        this.B = List.of();
        this.k = List.of();
        this.O = null;
        this.a = null;
        this.p = 0;
        this.T = 0;
        this.L = 0;
        this.e = true;
    }

    public void start(ClientWorld clientWorld) {
        this.reset();
        this.K = clientWorld;
    }

    public void stop() {
        this.reset();
        this.K = null;
    }

    public int litChunks() {
        return this.B.size();
    }

    public int trackedChunks() {
        return this.t.size();
    }

    public void unload(ClientWorld clientWorld, WorldChunk worldChunk) {
        if (clientWorld != this.K) {
            return;
        }
        this.t.remove(worldChunk.getPos().toLong());
        this.a();
    }

    private void h(LightSurvey.Host host, ChunkPos chunkPos) {
        this.a = chunkPos;
        this.y = Math.max(-64, this.K.getBottomY());
        this.D = Math.min(host.maximumY(), this.K.getTopYInclusive());
        int n2 = host.radius();
        ArrayList<ChunkPos> arrayList = new ArrayList<ChunkPos>();
        this.t.keySet().removeIf(l5 -> {
            ChunkPos chunkPos2d = new ChunkPos((long)l5);
            return Math.abs((long)chunkPos2d.x - (long)this.a.x) > (long)n2 || Math.abs((long)chunkPos2d.z - (long)this.a.z) > (long)n2 || this.K.getChunkManager().getWorldChunk(chunkPos2d.x, chunkPos2d.z) == null;
        });
        for (int i2 = -n2; i2 <= n2; ++i2) {
            for (int i3 = -n2; i3 <= n2; ++i3) {
                ChunkPos chunkPos3 = new ChunkPos(chunkPos.x + i2, chunkPos.z + i3);
                if (this.K.getChunkManager().getWorldChunk(chunkPos3.x, chunkPos3.z) == null) continue;
                arrayList.add(chunkPos3);
            }
        }
        arrayList.sort(Comparator.comparingLong(chunkPos2 -> (long)(chunkPos2.x - chunkPos.x) * (long)(chunkPos2.x - chunkPos.x) + (long)(chunkPos2.z - chunkPos.z) * (long)(chunkPos2.z - chunkPos.z)));
        this.k = List.copyOf(arrayList);
        this.T = 0;
        this.L = 0;
        this.O = null;
        this.e = false;
        this.a();
    }

    public void tick(LightSurvey.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.K != minecraftClient.world) {
            this.reset();
            this.K = minecraftClient.world;
        }
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        if (++this.p % 16 == 0) {
            this.e = true;
        }
        if (!chunkPos.equals(this.a)) {
            this.k = List.of();
            this.O = null;
            this.h(host, chunkPos);
        } else if (this.L >= this.k.size() && this.e) {
            this.h(host, chunkPos);
        }
        boolean bl = false;
        int n2 = 32768;
        while (n2 > 0 && this.L < this.k.size()) {
            ChunkPos chunkPos2 = this.k.get(this.L);
            if (this.D < this.y || this.K.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) == null) {
                this.t.remove(chunkPos2.toLong());
                ++this.L;
                this.T = 0;
                this.O = null;
                bl = true;
                continue;
            }
            if (this.O == null) {
                this.O = new byte[(this.D - this.y + 1) * 256];
            }
            int n3 = Math.min(this.O.length, this.T + n2);
            n2 -= n3 - this.T;
            while (this.T < n3) {
                this.S.set(chunkPos2.getStartX() + (this.T & 0xF), this.y + (this.T >> 8), chunkPos2.getStartZ() + (this.T >> 4 & 0xF));
                int n4 = this.K.getLightLevel(LightType.BLOCK, this.S);
                if (n4 > 0 && bz.E(n4, this.K.getLightLevel(LightType.SKY, this.S))) {
                    this.O[this.T] = (byte)n4;
                }
                ++this.T;
            }
            if (this.T != this.O.length) continue;
            List<bz.x> list = bz.P(this.O, chunkPos2.x, chunkPos2.z, this.y);
            if (list.isEmpty()) {
                this.t.remove(chunkPos2.toLong());
            } else {
                this.t.put(chunkPos2.toLong(), list);
            }
            ++this.L;
            this.T = 0;
            this.O = null;
            bl = true;
        }
        if (bl) {
            this.a();
        }
    }

    private void a() {
        if (this.a == null) {
            this.B = List.of();
            return;
        }
        this.B = this.t.entrySet().stream().sorted(Comparator.comparingDouble((Map.Entry<Long, List<bz.x>> entry) -> {
            ChunkPos chunkPos = new ChunkPos((Long)entry.getKey());
            double d2 = (double)chunkPos.x - (double)this.a.x;
            double d3 = (double)chunkPos.z - (double)this.a.z;
            return d2 * d2 + d3 * d3;
        }).thenComparingLong(Map.Entry::getKey)).map(entry -> new n((Long)entry.getKey(), (List)entry.getValue())).toList();
    }

    public void draw(LightSurvey.Host host) {
        block6: {
            if (this.K != MinecraftClient.getInstance().world || host.alpha() <= 0.0) {
                return;
            }
            try {
                int n2 = 0;
                int n3 = host.renderLimit();
                int n4 = (int)host.alpha();
                for (n n5 : this.B) {
                    ChunkPos chunkPos2d = new ChunkPos(n5.F());
                    if (this.K.getChunkManager().getWorldChunk(chunkPos2d.x, chunkPos2d.z) == null) continue;
                    for (bz.x x2 : n5.v()) {
                        if (n2++ < n3) {
                            int n6 = bz.M(x2.m(), n4);
                            GizmoDrawing.box(new Box(x2.o(), x2.P(), x2.I(), x2.o() + x2.y(), x2.P() + 1, x2.I() + 1), DrawStyle.filled(n6)).ignoreOcclusion();
                            continue;
                        }
                        break block6;
                    }
                }
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.once((String)"BaseFinding", (String)"Light Debug render failed; scan continues", (Throwable)runtimeException);
            }
        }
    }

    private static final class n {
        private final long D;
        private final List<bz.x> H;

        private n(long l5, List<bz.x> list) {
            this.D = l5;
            this.H = list;
        }




        public long F() {
            return this.D;
        }

        public List<bz.x> v() {
            return this.H;
        }
    }
}

