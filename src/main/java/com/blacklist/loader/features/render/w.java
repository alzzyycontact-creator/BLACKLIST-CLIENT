/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.finding.FindingLight
 *  com.blacklist.finding.ServerLightCache
 *  com.blacklist.loader.ChunkSurvey$Host
 *  com.blacklist.loader.SusSurvey
 *  com.blacklist.loader.SusSurvey$Host
 *  com.blacklist.render.EspStyle
 */
package com.blacklist.loader.features.render;

import com.blacklist.finding.FindingLight;
import com.blacklist.finding.ServerLightCache;
import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.SusSurvey;
import com.blacklist.loader.features.render.r;
import com.blacklist.loader.features.render.r6;
import com.blacklist.loader.features.render.rd;
import com.blacklist.loader.features.render.w7;
import com.blacklist.loader.features.render.wk;
import com.blacklist.loader.features.render.wl;
import com.blacklist.loader.features.render.wp;
import com.blacklist.loader.features.render.wu;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class w
implements SusSurvey,
wu.x {
    private final wu a = new wu(this);
    private SusSurvey.Host s;
    private r6 O = r6.G;
    private List<w7.h> Z = List.of();
    private final Set<Long> U = new HashSet<Long>();
    private ServerLightCache X;
    private int q;
    private WorldChunk E;

    private void r(ChunkSurvey.Host host) {
        this.s = (SusSurvey.Host)host;
        this.a.Y(host);
    }

    public void enable(ChunkSurvey.Host host) {
        this.r(host);
        this.a.X();
    }

    public void disable(ChunkSurvey.Host host) {
        this.r(host);
        this.a.Q();
    }

    public void reset(ChunkSurvey.Host host, String string) {
        this.r(host);
        this.a.c(string);
    }

    public void alertsChanged() {
        this.a.K();
    }

    public void unload(ChunkSurvey.Host host, ClientWorld clientWorld, WorldChunk worldChunk) {
        this.r(host);
        this.a.m(clientWorld, worldChunk);
    }

    public void tick(ChunkSurvey.Host host) {
        this.r(host);
        this.a.Z();
    }

    public void draw(ChunkSurvey.Host host) {
        this.r(host);
        this.a.z();
    }

    public int size() {
        return this.a.W();
    }

    public void close() {
        this.a.T();
    }

    public static boolean Z(BlockState blockState) {
        return blockState.isOf(Blocks.AMETHYST_CLUSTER) || blockState.isOf(Blocks.SMALL_AMETHYST_BUD) || blockState.isOf(Blocks.MEDIUM_AMETHYST_BUD) || blockState.isOf(Blocks.LARGE_AMETHYST_BUD);
    }

    private boolean z(r.f f2) {
        return switch (f2) {
            default -> throw new MatchException(null, null);
            case Q -> this.s.kelp();
            case a -> this.s.bamboo();
            case H -> this.s.berries();
            case e -> this.s.vines();
            case P -> this.s.dripstone();
        };
    }

    boolean j(BlockState blockState) {
        return w.Z(blockState) || r.v(blockState);
    }

    @Override
    public int V() {
        return Math.min(this.s.minimumScanY(), this.s.maximumScanY());
    }

    @Override
    public int w() {
        return Math.min(60, Math.max(this.s.minimumScanY(), this.s.maximumScanY()));
    }

    @Override
    public void E() {
        this.O = r6.G;
        this.q = Integer.MIN_VALUE;
    }

    @Override
    public void H() {
        this.E();
        this.Z = List.of();
        this.U.clear();
        this.X = null;
        this.E = null;
    }

    @Override
    public void A() {
        this.X = FindingLight.cache((ClientWorld)MinecraftClient.getInstance().world);
        Iterator iterator = this.X.drainDirty().iterator();
        while (iterator.hasNext()) {
            long l5 = (Long)iterator.next();
            this.a.R(l5);
        }
    }

    @Override
    public boolean X(WorldChunk worldChunk, int n2) {
        ChunkPos chunkPos = worldChunk.getPos();
        return this.a.D(worldChunk, n2, this::j) || this.s.amethystLight() && this.X != null && this.X.hasSection(chunkPos.x, (worldChunk.getBottomY() >> 4) + n2, chunkPos.z);
    }

    @Override
    public void b(WorldChunk worldChunk) {
        this.E = worldChunk;
    }

    void g(BlockState blockState, int n2) {
        if (n2 < this.V() || n2 > this.w()) {
            return;
        }
        if (blockState.isOf(Blocks.AMETHYST_CLUSTER)) {
            this.a.N(n2);
        } else if (w.Z(blockState)) {
            this.a.E();
        }
    }

    private BlockState P(BlockPos blockPos) {
        if (blockPos.getY() < this.V() || blockPos.getY() > this.w()) {
            return Blocks.AIR.getDefaultState();
        }
        if (this.E != null && blockPos.getX() >> 4 == this.E.getPos().x && blockPos.getZ() >> 4 == this.E.getPos().z) {
            return this.E.getBlockState(blockPos);
        }
        WorldChunk worldChunk = MinecraftClient.getInstance().world.getChunkManager().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return worldChunk == null ? Blocks.AIR.getDefaultState() : worldChunk.getBlockState(blockPos);
    }

    @Override
    public void U(WorldChunk worldChunk, BlockState blockState, int n2, int n3, int n4) {
        if (n3 < this.V() || n3 > this.w()) {
            return;
        }
        this.g(blockState, n3);
        boolean bl = this.s.amethystLight();
        if (!(r.v(blockState) || bl && this.O.T() < 16)) {
            return;
        }
        BlockPos blockPos2 = new BlockPos(worldChunk.getPos().getStartX() + n2, n3, worldChunk.getPos().getStartZ() + n4);
        if (bl && this.O.T() < 16 && this.X != null && (r.z(blockState, this.X.light(blockPos2.getX(), n3, blockPos2.getZ()), blockPos2, this::P) || wk.R(blockPos2, blockPos -> this.X.light(blockPos.getX(), blockPos.getY(), blockPos.getZ()), this::P))) {
            this.O = this.O.j(new r6(1, 0, 0, 0, 0, 0));
            this.q = n3;
        }
        if (!r.v(blockState)) {
            return;
        }
        r.f f2 = r.M(blockState, blockPos2, this::P);
        if (f2 == null || !this.z(f2)) {
            return;
        }
        this.O = this.O.j(switch (f2) {
            default -> throw new MatchException(null, null);
            case Q -> new r6(0, 1, 0, 0, 0, 0);
            case a -> new r6(0, 0, 1, 0, 0, 0);
            case H -> new r6(0, 0, 0, 1, 0, 0);
            case e -> new r6(0, 0, 0, 0, 1, 0);
            case P -> new r6(0, 0, 0, 0, 0, 1);
        });
        this.q = n3;
    }

    @Override
    public rd.b i() {
        rd.b b3 = this.a.c();
        return new rd.b(b3.n(), b3.O(), 0, this.q == Integer.MIN_VALUE ? b3.m() : this.q, wp.l, this.O, List.of());
    }

    @Override
    public boolean h(rd.b b3) {
        return b3.T(this.s.minimumMatureClusters(), this.s.minimumMaturePercent()) || b3.q().D() >= this.p();
    }

    private int p() {
        return this.s.sensitivity() * 5;
    }

    @Override
    public int B() {
        return this.s.smartMode() ? this.s.mergeRadius() : 0;
    }

    @Override
    public void O() {
        Map<Long, rd.b> map = this.a.N().H();
        HashSet<Long> hashSet = new HashSet<Long>();
        map.forEach((l5, b3) -> {
            if (b3.q().D() > 0 || this.h((rd.b)b3)) {
                hashSet.add((Long)l5);
            }
        });
        ArrayList<w7.h> arrayList = new ArrayList<w7.h>();
        for (w7.h h2 : w7.H(hashSet, this.B())) {
            r6 r62 = r6.G;
            boolean bl = false;
            for (long l9 : h2.M()) {
                rd.b b4 = map.get(l9);
                r62 = r62.j(b4.q());
                bl |= this.h(b4);
            }
            boolean bl2 = bl || r62.D() >= this.p();
            for (long l10 : h2.M()) {
                this.a.w(l10, map.get(l10), bl2);
            }
            if (!bl2) continue;
            arrayList.add(h2);
        }
        this.Z = List.copyOf(arrayList);
    }

    @Override
    public void s() {
        this.U.clear();
    }

    @Override
    public void K(ChunkPos chunkPos, rd.b b3, EspStyle espStyle, int n2) {
        if (!this.s.smartMode() || !this.s.centroidMarker()) {
            return;
        }
        for (w7.h h2 : this.Z) {
            if (!h2.M().contains(chunkPos.toLong())) continue;
            long l5 = (Long)h2.M().stream().min(Long::compare).orElseThrow();
            if (this.U.size() >= 24 || !this.U.add(l5)) break;
            espStyle.label(new Vec3d(h2.A(), b3.m() + 2, h2.O()), "Possible activity \u00b7 " + h2.M().size() + " chunks", n2);
            break;
        }
    }

    @Override
    public String S(rd.b b3) {
        return b3.q().D() > 0 ? b3.q().B() : b3.n() + " mature, " + b3.O() + " buds (" + b3.e() + "% mature)";
    }

    @Override
    public wl o(ChunkPos chunkPos, rd.b b3) {
        return wl.T("Suspicious area", this.S(b3), chunkPos.getStartX(), chunkPos.getStartZ());
    }

    @Override
    public int o() {
        return -3498764;
    }
}

