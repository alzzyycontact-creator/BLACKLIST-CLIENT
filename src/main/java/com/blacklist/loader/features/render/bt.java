/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BaseSurvey
 *  com.blacklist.loader.BaseSurvey$Host
 *  com.blacklist.loader.ChunkSurvey$Host
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.BaseSurvey;
import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.features.render.gp;
import com.blacklist.loader.features.render.rd;
import com.blacklist.loader.features.render.wl;
import com.blacklist.loader.features.render.wp;
import com.blacklist.loader.features.render.wt;
import com.blacklist.loader.features.render.wu;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class bt
implements BaseSurvey,
wu.x {
    private final wu Z = new wu(this);
    private BaseSurvey.Host x;
    private final wt.h o = new wt.h();
    private final gp L = new gp();
    private ClientWorld J;
    private long T;
    private boolean M;
    private boolean H;
    private final Map<Long, Long> t = new HashMap<Long, Long>();
    private boolean q;
    private int d;
    private int A;
    private boolean s;
    private boolean F;

    private void q(ChunkSurvey.Host host) {
        this.x = (BaseSurvey.Host)host;
        this.Z.Y(host);
    }

    public void enable(ChunkSurvey.Host host) {
        this.q(host);
        this.Z.X();
    }

    public void disable(ChunkSurvey.Host host) {
        this.q(host);
        this.Z.Q();
    }

    public void reset(ChunkSurvey.Host host, String string) {
        this.q(host);
        this.Z.c(string);
    }

    public void alertsChanged() {
        this.Z.K();
    }

    public int size() {
        return this.Z.W();
    }

    public void close() {
        this.Z.T();
    }

    public void unload(ChunkSurvey.Host host, ClientWorld clientWorld, WorldChunk worldChunk) {
        this.q(host);
        this.Z.m(clientWorld, worldChunk);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (clientWorld == this.J) {
            this.L.p(worldChunk.getPos().toLong());
        }
        if (minecraftClient != null && clientWorld == minecraftClient.world) {
            this.t.remove(worldChunk.getPos().toLong());
        }
    }

    public void tick(ChunkSurvey.Host host) {
        this.q(host);
        this.Z.Z();
        if (!this.P(MinecraftClient.getInstance().world)) {
            return;
        }
        ++this.T;
        if (this.T % 20L == 0L) {
            this.L.Y(this.T);
        }
        if (this.T % 200L == 0L) {
            this.T("10 seconds");
        }
    }

    public void draw(ChunkSurvey.Host host) {
        this.q(host);
        this.Z.z();
    }

    public static Box X(ChunkPos chunkPos, rd.b b3) {
        Box box2 = b3.w().e();
        return box2 == null ? null : box2.offset(chunkPos.getStartX(), 0.0, chunkPos.getStartZ()).expand(0.08);
    }

    @Override
    public void K(ChunkPos chunkPos, rd.b b3, EspStyle espStyle, int n2) {
        if (!this.x.baseBoxes()) {
            return;
        }
        Box box2 = bt.X(chunkPos, b3);
        if (box2 != null) {
            espStyle.box(box2, this.x.baseStyle(), n2);
        }
    }

    boolean a(BlockState blockState) {
        return this.G(blockState, 16);
    }

    private boolean G(BlockState blockState, int n2) {
        if (wt.W(blockState)) {
            return this.x.honeyClues();
        }
        wt.i i2 = wt.q(blockState, n2, this.H);
        if (i2 == wt.i.s) {
            return true;
        }
        if (this.x.detection().equals("Conservative")) {
            return false;
        }
        return i2 == wt.i.Z || i2 == wt.i.L || this.x.detection().equals("Broad") && (i2 == wt.i.P || i2 == wt.i.v && this.x.terrainClues());
    }

    @Override
    public boolean X(WorldChunk worldChunk, int n2) {
        ChunkSection chunkSection = worldChunk.getSectionArray()[n2];
        int n3 = worldChunk.getBottomY() + n2 * 16 + 15;
        return !chunkSection.isEmpty() && chunkSection.hasAny(blockState -> this.G((BlockState)blockState, n3));
    }

    @Override
    public int V() {
        return Math.min(this.x.minimumScanY(), this.x.maximumScanY());
    }

    @Override
    public int w() {
        return Math.min(60, Math.max(this.x.minimumScanY(), this.x.maximumScanY()));
    }

    @Override
    public void A() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        this.t.keySet().removeIf(l5 -> {
            ChunkPos chunkPos2 = new ChunkPos((long)l5);
            return Math.abs((long)chunkPos2.x - (long)chunkPos.x) > (long)this.Z.q() || Math.abs((long)chunkPos2.z - (long)chunkPos.z) > (long)this.Z.q() || minecraftClient.world.method_2935().getWorldChunk(chunkPos2.x, chunkPos2.z) == null;
        });
    }

    @Override
    public void b(WorldChunk worldChunk) {
        long l9 = this.t.computeIfAbsent(worldChunk.getPos().toLong(), l5 -> this.Z.e());
        this.q = this.Z.e() - l9 >= 200L;
    }

    @Override
    public void E() {
        this.o.clear();
        this.q = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.H = minecraftClient != null && minecraftClient.world != null && minecraftClient.world.getRegistryKey().equals(World.END);
        this.y();
    }

    private void y() {
        this.d = this.V();
        this.A = this.w();
        this.s = this.x.detection().equals("Broad") && this.x.terrainClues();
        this.F = this.x.honeyClues();
    }

    @Override
    public void U(WorldChunk worldChunk, BlockState blockState, int n2, int n3, int n4) {
        this.E(blockState, n2, n3, n4);
    }

    void X(BlockState blockState, int n2) {
        this.E(blockState, 0, n2, 0);
    }

    void E(BlockState blockState, int n2, int n3, int n4) {
        if (n3 < this.d || n3 > this.A) {
            return;
        }
        wt.i i2 = this.o.G(blockState, n3, this.H);
        if (i2 == wt.i.q) {
            return;
        }
        if (!(i2 != wt.i.s || !wt.W(blockState) || this.F && this.q)) {
            return;
        }
        this.o.j(i2, blockState, n2, n3, n4, this.H, this.s);
    }

    @Override
    public rd.b i() {
        wp wp2 = this.o.U(this.x.detection(), this.x.minimumStorage(), this.x.minimumUtilities(), this.x.minimumEnderChests());
        return new rd.b(0, 0, 0, wp2.k(), wp2);
    }

    @Override
    public boolean h(rd.b b3) {
        return b3.w().K(this.x.detection(), this.x.minimumStorage(), this.x.minimumUtilities(), this.x.minimumEnderChests());
    }

    @Override
    public String S(rd.b b3) {
        return b3.w().R();
    }

    @Override
    public wl o(ChunkPos chunkPos, rd.b b3) {
        return wl.V(chunkPos.getStartX(), chunkPos.getStartZ(), b3.w());
    }

    @Override
    public int o() {
        return -6629451;
    }

    @Override
    public void H() {
        this.o.clear();
        this.t.clear();
        this.q = false;
        this.y();
        if (this.J != null) {
            this.T("scan reset or lifecycle cleanup");
        }
        this.j();
    }

    public void diagnosticChanged(BaseSurvey.Host host) {
        this.q((ChunkSurvey.Host)host);
        if (this.J != null) {
            this.T("setting changed");
        }
        this.j();
    }

    public boolean diagnosticPaused() {
        return this.M;
    }

    public int diagnosticObservations() {
        return this.L.B().tracked();
    }

    private void j() {
        this.L.clear();
        this.J = null;
        this.T = 0L;
        this.M = false;
    }

    private boolean P(ClientWorld clientWorld) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!(this.x.visibilityDiagnostic() && !this.M && this.x.runtimeActive() && this.x.inGame() && minecraftClient.world == clientWorld && minecraftClient.isOnThread())) {
            return false;
        }
        if (this.J != clientWorld) {
            if (this.J != null) {
                this.T("world changed");
            }
            this.j();
            this.J = clientWorld;
            BlacklistLog.info((String)"BaseFinding", (String)"Visibility diagnostic active: received block-entity chunk snapshots and server-verified updates only; no bypass assumed", (Object[])new Object[0]);
        }
        return true;
    }

    private boolean s(BlockPos blockPos) {
        if (blockPos.getY() < this.V() || blockPos.getY() > this.w()) {
            return false;
        }
        ChunkPos chunkPos = MinecraftClient.getInstance().player.getChunkPos();
        return Math.abs((long)(blockPos.getX() >> 4) - (long)chunkPos.x) <= (long)this.Z.q() && Math.abs((long)(blockPos.getZ() >> 4) - (long)chunkPos.z) <= (long)this.Z.q();
    }

    public static boolean h(BlockState blockState, int n2, boolean bl) {
        wt.i i2 = wt.q(blockState, n2, bl);
        return i2 != wt.i.q && i2 != wt.i.v || blockState.isOf(Blocks.field_10260);
    }

    public static boolean H(BlockState blockState) {
        return blockState.isOf(Blocks.field_28888) || blockState.isOf(Blocks.field_10340) || blockState.isOf(Blocks.field_10515) || blockState.isOf(Blocks.field_10471);
    }

    private void Y(BlockPos blockPos, BlockState blockState, gp.p p2) {
        if (!this.s(blockPos)) {
            return;
        }
        if (!this.L.a(this.T)) {
            this.L.x(p2, 1L);
            return;
        }
        this.L.b(blockPos.asLong(), ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4), blockState.toString(), bt.h(blockState, blockPos.getY(), this.J.getRegistryKey().equals(World.END)), bt.H(blockState), p2, this.T);
    }

    public void observeChunk(BaseSurvey.Host host, ClientWorld clientWorld, WorldChunk worldChunk) {
        this.q((ChunkSurvey.Host)host);
        try {
            if (!this.P(clientWorld)) {
                return;
            }
            ChunkPos chunkPos = MinecraftClient.getInstance().player.getChunkPos();
            ChunkPos chunkPos2 = worldChunk.getPos();
            if (Math.abs((long)chunkPos2.x - (long)chunkPos.x) > (long)this.Z.q() || Math.abs((long)chunkPos2.z - (long)chunkPos.z) > (long)this.Z.q()) {
                return;
            }
            this.L.D();
            for (long l5 : this.L.r(chunkPos2.toLong())) {
                BlockPos blockPos = BlockPos.fromLong(l5);
                this.Y(blockPos, worldChunk.getBlockState(blockPos), gp.p.N);
            }
            int n2 = 0;
            for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                if (n2 == 256) {
                    this.L.x(gp.p.N, worldChunk.getBlockEntities().size() - n2);
                    break;
                }
                ++n2;
                if (blockEntity.isRemoved()) continue;
                this.Y(blockEntity.getPos(), blockEntity.getCachedState(), gp.p.N);
            }
        }
        catch (RuntimeException runtimeException) {
            this.J(runtimeException);
        }
    }

    public void observeServerUpdate(BaseSurvey.Host host, ClientWorld clientWorld, BlockPos blockPos, BlockState blockState) {
        this.q((ChunkSurvey.Host)host);
        try {
            if (!this.P(clientWorld)) {
                return;
            }
            if (clientWorld.method_2935().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4) == null) {
                return;
            }
            this.Y(blockPos, blockState, gp.p.X);
        }
        catch (RuntimeException runtimeException) {
            this.J(runtimeException);
        }
    }

    private void J(RuntimeException runtimeException) {
        this.M = true;
        BlacklistLog.once((String)"BaseFinding", (String)"Visibility diagnostic failed; observations paused until reset, native updates and Base Finder remain active", (Throwable)runtimeException);
    }

    private void T(String string) {
        BlacklistLog.info((String)"BaseFinding", (String)"Visibility diagnostic [{}]: {}", (Object[])new Object[]{string, this.L.B()});
        for (gp.n n2 : this.L.Q(8)) {
            BlockPos blockPos = BlockPos.fromLong(n2.e());
            BlacklistLog.info((String)"BaseFinding", (String)"Visibility observation [{}, {}, {}] {} tick {}: {} -> {} ({})", (Object[])new Object[]{blockPos.getX(), blockPos.getY(), blockPos.getZ(), n2.K(), n2.tick(), n2.Y(), n2.E(), n2.s()});
        }
    }
}

