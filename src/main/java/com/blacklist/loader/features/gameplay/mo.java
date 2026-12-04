/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.loader.DetachedCamera
 *  com.blacklist.loader.DetachedCamera$Host
 *  com.blacklist.mixin.FreecamConnectionAccessor
 *  com.blacklist.mixin.FreecamLevelAccessor
 *  com.blacklist.module.modules.movement.Scaffold
 *  com.blacklist.module.modules.player.Freecam
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.loader.DetachedCamera;
import com.blacklist.loader.features.gameplay.a;
import com.blacklist.mixin.FreecamConnectionAccessor;
import com.blacklist.mixin.FreecamLevelAccessor;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.render.BlacklistLog;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class mo
implements DetachedCamera {
    private final a T = new a();
    private DetachedCamera.Host V;
    private ClientPlayerEntity I;
    private ClientWorld z;
    private a.v c;
    private boolean a;
    private boolean n;

    public void start(DetachedCamera.Host host) {
        this.V = host;
        MinecraftClient minecraftClient = host.client();
        this.I = minecraftClient.player;
        this.z = minecraftClient.world;
        boolean bl = CameraMovement.steersKeys();
        CameraState.acquire((CameraState.Owner)CameraState.Owner.FREECAM);
        this.T.L(bl ? Freecam.mappedKeys() : com.blacklist.loader.features.gameplay.a.b(Freecam.mappedKeys(), this.I.input.playerInput), this.q(), host.keepWalking());
        this.R(true, bl);
        this.M();
        this.J();
        BlacklistLog.info((String)"Freecam", (String)"Detached camera acquired; activation={}, speed={}, smooth={}, carry={}, body keys={}", (Object[])new Object[]{host.activation(), host.speed(), host.smooth(), host.keepWalking(), host.keysMoveBody()});
        BlacklistLog.debug((String)"Freecam", (String)"Terrain visibility starts from loaded columns in view, including across unloaded camera chunks", (Object[])new Object[0]);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void stop(DetachedCamera.Host host) {
        this.V = host;
        MinecraftClient minecraftClient = host.client();
        try {
            if (this.z != null && this.I != null) {
                ChunkPos chunkPos = this.I.getChunkPos();
                this.z.getChunkManager().setChunkMapCenter(chunkPos.x, chunkPos.z);
                this.z.getChunkManager().updateLoadDistance(this.e());
            }
            if (this.I == minecraftClient.player && this.z == minecraftClient.world && this.I != null && this.I.isAlive()) {
                if (this.a && this.I.getAbilities().allowFlying && !this.I.getAbilities().flying) {
                    this.I.getAbilities().flying = this.n;
                }
                this.I.input.playerInput = PlayerInput.DEFAULT;
            }
        }
        finally {
            this.a = false;
            this.I = null;
            this.z = null;
            this.c = null;
            this.T.reset();
            CameraState.release((CameraState.Owner)CameraState.Owner.FREECAM);
            if (minecraftClient.world != null) {
                ((FreecamLevelAccessor)minecraftClient.worldRenderer).blacklistOcclusionGraph().scheduleTerrainUpdate();
            }
            BlacklistLog.info((String)"Freecam", (String)"Released camera, body input and chunk view", (Object[])new Object[0]);
        }
    }

    public void close() {
        if (this.V != null && this.I != null) {
            this.stop(this.V);
        }
    }

    public void tick(DetachedCamera.Host host) {
        this.V = host;
        CameraState.acquire((CameraState.Owner)CameraState.Owner.FREECAM);
        this.R(false, false);
        this.M();
        double d2 = host.guidedSpeed();
        if (d2 > 0.0) {
            CameraState.travel((double)(d2 / 20.0), (double)1.0, (boolean)false);
        } else {
            CameraState.travel((double)this.T.speed(host.speed(), host.resetScroll()), (double)host.vertical(), (boolean)host.smooth());
        }
        this.J();
    }

    public boolean sessionChanged(MinecraftClient minecraftClient) {
        return this.I != null && (this.I != minecraftClient.player || this.z != minecraftClient.world);
    }

    public Vec3d step(float f2, PlayerInput playerInput, double d2, double d3, boolean bl) {
        return com.blacklist.loader.features.gameplay.a.step(f2, playerInput, d2, d3, bl);
    }

    public PlayerInput bodyInput(PlayerInput playerInput, boolean bl) {
        return this.T.bodyInput(playerInput, bl);
    }

    public PlayerInput previewBodyInput(PlayerInput playerInput, boolean bl) {
        return this.T.previewBodyInput(playerInput, bl);
    }

    public Vec2f moveVector(PlayerInput playerInput) {
        return com.blacklist.loader.features.gameplay.a.moveVector(playerInput);
    }

    public boolean scroll(double d2, double d3, boolean bl) {
        return this.T.scroll(d2, d3, bl);
    }

    public double speed(double d2, boolean bl) {
        return this.T.speed(d2, bl);
    }

    public double guidedScroll(double d2, double d3) {
        return com.blacklist.loader.features.gameplay.a.guidedScroll(d2, d3);
    }

    public void resetScroll() {
        this.T.resetScroll();
    }

    public void clearWalking() {
        this.T.clearWalking();
    }

    public void serverAbilities() {
        this.a = false;
    }

    private boolean q() {
        return this.I.isSneaking() && !Scaffold.ledgeSneaking((PlayerEntity)this.I);
    }

    private void R(boolean bl, boolean bl2) {
        if (this.I == null) {
            return;
        }
        float f2 = Scaffold.walkHeading();
        boolean bl3 = bl2 || !Float.isNaN(f2);
        this.T.C(bl3 ? Freecam.mappedKeys() : com.blacklist.loader.features.gameplay.a.b(Freecam.mappedKeys(), this.I.input.playerInput), this.V.keepWalking(), this.V.keysMoveBody(), this.q(), bl3 ? Vec2f.ZERO : new Vec2f(this.I.sidewaysSpeed, this.I.forwardSpeed), this.I.getVelocity(), Float.isNaN(f2) ? this.I.getYaw() : f2, bl);
    }

    private void M() {
        if (this.I != null && this.I.getAbilities().allowFlying) {
            if (!this.a) {
                this.n = this.I.getAbilities().flying;
                this.a = true;
            }
            this.I.getAbilities().flying = false;
        }
    }

    private void J() {
        if (this.z == null || this.I == null) {
            return;
        }
        ChunkPos chunkPos = this.I.getChunkPos();
        a.v v2 = com.blacklist.loader.features.gameplay.a.K(CameraState.position((float)1.0f), chunkPos.x, chunkPos.z, this.V.chunks(), this.e());
        ClientChunkManager clientChunkManager = this.z.getChunkManager();
        clientChunkManager.setChunkMapCenter(v2.L(), v2.j());
        clientChunkManager.updateLoadDistance(v2.T());
        if (!v2.equals(this.c)) {
            ((FreecamLevelAccessor)this.V.client().worldRenderer).blacklistOcclusionGraph().scheduleTerrainUpdate();
            this.c = v2;
        }
    }

    private int e() {
        return this.I == null ? this.V.client().options.getClampedViewDistance() : ((FreecamConnectionAccessor)this.I.networkHandler).blacklistServerChunkRadius();
    }
}

