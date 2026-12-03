/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.WaterFactory
 *  net.minecraft.world.CollisionView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.FluidBlock
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.EntityShapeContext
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ControlServices;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.WaterSurface;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.CollisionView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FluidBlock;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Jesus
extends Module {
    private static final boolean U = Jesus.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WaterSurface> S;
    private static Jesus s;
    private long p = Long.MIN_VALUE;
    private boolean t;

    public Jesus() {
        super("Jesus", "Lets you walk on water. Hold sneak to swim like normal", Category.MOVEMENT, -1);
        s = this;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        this.p = Long.MIN_VALUE;
        this.t = false;
        BlacklistLog.debug("Jesus", "Enabled: water surfaces only; sneak and long falls retain normal swimming", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.p = Long.MIN_VALUE;
        this.t = false;
        BlacklistLog.debug("Jesus", "Released water support; native collision restored", new Object[0]);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        if (!this.h()) {
            return "Paused; native water movement";
        }
        return this.p != Long.MIN_VALUE && Jesus.mc.world.getTime() - this.p <= 1L ? "Walking on water" : "Approach the water surface from above";
    }

    private boolean h() {
        if (!this.isInGame() || !MovementControl.canMove()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = Jesus.mc.player;
        if (clientPlayerEntity.isSpectator() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.isGliding() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.noClip || clientPlayerEntity.isSleeping() || clientPlayerEntity.hasBlindnessEffect() || clientPlayerEntity.isClimbing() || clientPlayerEntity.isInLava() || clientPlayerEntity.isSneaking() || Jesus.mc.options.sneakKey.isPressed() || clientPlayerEntity.fallDistance > 3.0) {
            return false;
        }
        Fly fly = Fly.getInstance();
        AirStuck airStuck = AirStuck.getInstance();
        return !(fly != null && fly.controlsMotion() || airStuck != null && airStuck.shouldFreeze() || ControlServices.elytraHoldsMotion());
    }

    public static VoxelShape collisionShape(BlockState blockState, CollisionView collisionView, BlockPos blockPos, EntityShapeContext entityShapeContext, VoxelShape voxelShape) {
        Jesus jesus = s;
        if (jesus == null || !jesus.isRuntimeActive()) {
            return voxelShape;
        }
        try {
            VoxelShape voxelShape2;
            if (collisionView != Jesus.getMc().world || entityShapeContext.getEntity() != Jesus.mc.player || !(blockState.getBlock() instanceof FluidBlock) || !voxelShape.isEmpty() || entityShapeContext.isDescending() || !jesus.h()) {
                return voxelShape;
            }
            WaterSurface waterSurface = Jesus.T();
            VoxelShape voxelShape3 = voxelShape2 = waterSurface == null ? null : waterSurface.surface(blockState, collisionView, blockPos, entityShapeContext);
            if (voxelShape2 == null) {
                return voxelShape;
            }
            jesus.p = Jesus.mc.world.getTime();
            if (!jesus.t) {
                jesus.t = true;
                BlacklistLog.debug("Jesus", "Water support active at native fluid height; no forced motion or extra packets", new Object[0]);
            }
            return voxelShape2;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Jesus", "Water collision query failed; disabling and returning native collision", runtimeException);
            jesus.disable();
            return voxelShape;
        }
    }

    private static WaterSurface T() {
        return U ? (S == null ? null : S.get()) : com.blacklist.loader.features.gameplay.c.F;
    }

    public static void useStreamedSurface(Supplier<WaterSurface> supplier) {
        if (!U) {
            throw new IllegalStateException("The streamed Jesus host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
    }
}

