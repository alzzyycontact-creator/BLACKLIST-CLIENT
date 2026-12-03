/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ChunkSurvey$Host
 *  com.blacklist.loader.SpawnerSurvey
 *  com.blacklist.loader.SpawnerSurvey$Host
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.SpawnerSurvey;
import com.blacklist.loader.features.render.r6;
import com.blacklist.loader.features.render.rd;
import com.blacklist.loader.features.render.wl;
import com.blacklist.loader.features.render.wp;
import com.blacklist.loader.features.render.wu;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.spawner.TrialSpawnerLogic;

public final class bh
implements SpawnerSurvey,
wu.x {
    public static final int e = 64;
    public static final int P = 256;
    public static final int T = 24;
    public static final int i = 16;
    private final wu V = new wu(this);
    private SpawnerSurvey.Host K;
    private final List<rd.z> r = new ArrayList<rd.z>();
    private int q;
    private int j;
    private int M;

    private void a(ChunkSurvey.Host host) {
        this.K = (SpawnerSurvey.Host)host;
        this.V.Y(host);
    }

    public void enable(ChunkSurvey.Host host) {
        this.a(host);
        this.V.X();
    }

    public void disable(ChunkSurvey.Host host) {
        this.a(host);
        this.V.Q();
    }

    public void reset(ChunkSurvey.Host host, String string) {
        this.a(host);
        this.V.c(string);
    }

    public void alertsChanged() {
        this.V.K();
    }

    public void unload(ChunkSurvey.Host host, ClientWorld clientWorld, WorldChunk worldChunk) {
        this.a(host);
        this.V.m(clientWorld, worldChunk);
    }

    public void tick(ChunkSurvey.Host host) {
        this.a(host);
        this.V.Z();
    }

    public void draw(ChunkSurvey.Host host) {
        this.a(host);
        this.V.z();
    }

    public int size() {
        return this.V.W();
    }

    public void close() {
        this.V.T();
    }

    public static boolean M(BlockState blockState) {
        return blockState.isOf(Blocks.SPAWNER);
    }

    boolean v(BlockState blockState) {
        return bh.M(blockState) || this.K.trialSpawners() && blockState.isOf(Blocks.TRIAL_SPAWNER);
    }

    @Override
    public boolean X(WorldChunk worldChunk, int n2) {
        return this.V.D(worldChunk, n2, this::v);
    }

    @Override
    public void E() {
        this.r.clear();
    }

    @Override
    public void H() {
        this.r.clear();
    }

    void M(BlockState blockState, int n2) {
        if (this.v(blockState)) {
            this.V.B(n2);
        }
    }

    @Override
    public void U(WorldChunk worldChunk, BlockState blockState, int n2, int n3, int n4) {
        if (!this.v(blockState)) {
            return;
        }
        this.V.B(n3);
        if (this.r.size() >= 64) {
            return;
        }
        BlockPos blockPos = new BlockPos(worldChunk.getPos().getStartX() + n2, n3, worldChunk.getPos().getStartZ() + n4);
        boolean bl = blockState.isOf(Blocks.TRIAL_SPAWNER);
        Object object = bl ? "Trial Spawner" : "Spawner";
        try {
            BlockEntity blockEntity = worldChunk.getBlockEntity(blockPos);
            Entity entity = null;
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                MobSpawnerBlockEntity mobSpawnerBlockEntity = (MobSpawnerBlockEntity)blockEntity;
                entity = mobSpawnerBlockEntity.getLogic().getRenderedEntity(MinecraftClient.getInstance().world, blockPos);
            } else if (blockEntity instanceof TrialSpawnerBlockEntity) {
                TrialSpawnerBlockEntity trialSpawnerBlockEntity = (TrialSpawnerBlockEntity)blockEntity;
                TrialSpawnerLogic trialSpawnerLogic = trialSpawnerBlockEntity.getSpawner();
                entity = trialSpawnerLogic.getData().setDisplayEntity(trialSpawnerLogic, MinecraftClient.getInstance().world, trialSpawnerBlockEntity.getSpawnerState());
            }
            if (entity != null) {
                object = entity.getType().getName().getString() + (bl ? " Trial Spawner" : " Spawner");
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"BaseFinding", (String)"Spawner mob label unavailable; retaining generic name and exact position", (Throwable)runtimeException);
        }
        this.r.add(new rd.z(n2, n3, n4, bl, (String)object));
    }

    @Override
    public rd.b i() {
        rd.b b3 = this.V.c();
        return new rd.b(0, 0, b3.T(), b3.m(), wp.l, r6.G, this.r);
    }

    @Override
    public boolean h(rd.b b3) {
        return b3.T() > 0;
    }

    @Override
    public String S(rd.b b3) {
        String string;
        String string2 = string = b3.T() == 1 ? "" : "s";
        if (!b3.h().isEmpty()) {
            rd.z z2 = b3.h().getFirst();
            return z2.Q() + " \u00b7 " + b3.T() + " block" + string + " \u00b7 Y:" + z2.U();
        }
        return b3.T() + " spawner block" + string + "; first at Y:" + b3.m();
    }

    @Override
    public wl o(ChunkPos chunkPos, rd.b b3) {
        return wl.H(chunkPos.getStartX(), chunkPos.getStartZ(), b3);
    }

    @Override
    public void s() {
        this.M = 0;
        this.j = 0;
        this.q = 0;
    }

    @Override
    public void K(ChunkPos chunkPos, rd.b b3, EspStyle espStyle, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        for (rd.z z2 : b3.h()) {
            if (this.q >= 256) break;
            BlockPos blockPos = new BlockPos(chunkPos.getStartX() + z2.S(), z2.U(), chunkPos.getStartZ() + z2.p());
            BlockState blockState = minecraftClient.world.getBlockState(blockPos);
            if (z2.a() ? !this.K.trialSpawners() || !blockState.isOf(Blocks.TRIAL_SPAWNER) : !bh.M(blockState)) continue;
            ++this.q;
            Vec3d vec3d = Vec3d.ofCenter(blockPos);
            if (this.K.spawnerBoxes()) {
                espStyle.box(new Box(blockPos).expand(0.03), "Box", n2);
            }
            if (this.K.spawnerLabels() && this.j++ < 24) {
                espStyle.label(vec3d.add(0.0, 1.0, 0.0), z2.Q() + " \u00b7 " + Math.round(vec3d.distanceTo(minecraftClient.player.getEntityPos())) + "m \u00b7 " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ(), n2);
            }
            if (this.K.spawnerTracers()) {
                espStyle.line(minecraftClient.gameRenderer.getCamera().getCameraPos(), vec3d, n2);
            }
            if (!this.K.rangeRings() || this.M++ >= 16) continue;
            for (int i2 = 0; i2 < 48; ++i2) {
                double d2 = (double)i2 * Math.PI * 2.0 / 48.0;
                double d3 = (double)(i2 + 1) * Math.PI * 2.0 / 48.0;
                espStyle.line(vec3d.add(Math.cos(d2) * 16.0, 0.0, Math.sin(d2) * 16.0), vec3d.add(Math.cos(d3) * 16.0, 0.0, Math.sin(d3) * 16.0), n2);
            }
        }
    }

    @Override
    public int o() {
        return -943189;
    }
}

