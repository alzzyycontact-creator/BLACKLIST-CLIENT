/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.DrainFactory
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.Items
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.WaterDrain;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;

public final class AutoDrain
extends Module {
    public static final long OWN_WATER_MS = 120000L;
    private static final int B = 512;
    private static final Map<BlockPos, Long> T = new HashMap<BlockPos, Long>();
    private final NumberSetting Y = this.addSetting(new NumberSetting("Range", "Furthest water to scoop, capped by your reach", 4.5, 2.0, 6.0, 0.5));
    private final NumberSetting U = this.addSetting(new NumberSetting("Delay", "Ticks to wait between scoops", 2.0, 0.0, 20.0, 1.0));
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Waterlogged", "Also drain water inside stairs, slabs and other waterlogged blocks", false));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Ignore My Water", "Leave water you emptied yourself in the last two minutes", true));
    private final WaterDrain.Host l = new WaterDrain.Host(){

        @Override
        public Module module() {
            return AutoDrain.this;
        }

        @Override
        public NumberSetting range() {
            return AutoDrain.this.Y;
        }

        @Override
        public NumberSetting delay() {
            return AutoDrain.this.U;
        }

        @Override
        public BooleanSetting waterlogged() {
            return AutoDrain.this.w;
        }

        @Override
        public BooleanSetting ignoreOwn() {
            return AutoDrain.this.K;
        }

        @Override
        public Long ownWater(BlockPos blockPos) {
            return T.get(blockPos);
        }

        @Override
        public void pruneOwnWater(long l) {
            T.values().removeIf(l2 -> l - l2 >= 120000L);
        }

        @Override
        public void clearOwnWater() {
            T.clear();
        }
    };
    private static final boolean p = AutoDrain.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WaterDrain> D;
    private static Supplier<WaterDrain> t;
    private WaterDrain f;
    private WaterDrain S;
    private boolean N;

    public AutoDrain() {
        super("Auto Drain", "Picks up nearby still water with your empty buckets", Category.PLAYER, -1);
    }

    public static void noteUse(PlayerEntity playerEntity, Hand hand) {
        Vec3d vec3d;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (playerEntity != minecraftClient.player || minecraftClient.world == null || !playerEntity.getStackInHand(hand).isOf(Items.field_8705)) {
            return;
        }
        Vec3d vec3d2 = playerEntity.getEyePos();
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d = vec3d2.add(playerEntity.getRotationVector().multiply(playerEntity.getBlockInteractionRange())), RaycastContext.ShapeType.field_17559, RaycastContext.FluidHandling.field_1348, (Entity)playerEntity));
        if (blockHitResult.getType() != HitResult.Type.field_1332) {
            return;
        }
        long l = System.currentTimeMillis();
        if (T.size() >= 512) {
            T.clear();
        }
        T.put(blockHitResult.getBlockPos().toImmutable(), l);
        T.put(blockHitResult.getBlockPos().method_10093(blockHitResult.getSide()).toImmutable(), l);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        if (!this.isEnabled()) {
            return "";
        }
        WaterDrain waterDrain = this.s();
        if (waterDrain == null) {
            return "Waiting for the feature to load";
        }
        return waterDrain.status();
    }

    @Override
    public void onEnable() {
        this.N = false;
        WaterDrain waterDrain = this.N(this.y());
        if (waterDrain == null) {
            return;
        }
        this.N = true;
        waterDrain.enable();
    }

    @Override
    public void onDisable() {
        WaterDrain waterDrain = this.s();
        if (waterDrain != null) {
            waterDrain.disable();
        }
        this.N = false;
    }

    @Override
    public void onTick() {
        WaterDrain waterDrain = this.c();
        if (waterDrain != null) {
            waterDrain.tick();
        }
    }

    private WaterDrain c() {
        WaterDrain waterDrain = this.N(this.y());
        if (waterDrain != null && !this.N && this.isRuntimeActive()) {
            this.N = true;
            waterDrain.enable();
        }
        return waterDrain;
    }

    private WaterDrain s() {
        if (!p) {
            return this.N(this.h());
        }
        WaterDrain waterDrain = t == null ? null : t.get();
        return waterDrain != null && waterDrain == this.S ? waterDrain : null;
    }

    private WaterDrain y() {
        return p ? (D == null ? null : D.get()) : this.h();
    }

    private WaterDrain h() {
        if (this.f == null) {
            this.f = null;
        }
        return this.f;
    }

    private WaterDrain N(WaterDrain waterDrain) {
        if (waterDrain != this.S) {
            this.S = waterDrain;
            this.N = false;
            if (waterDrain != null) {
                waterDrain.attach(this.l);
                if (p) {
                    BlacklistLog.info("AutoDrain", "Delivered run attached", new Object[0]);
                }
            }
        }
        return waterDrain;
    }

    public static void useStreamedDrain(Supplier<WaterDrain> supplier, Supplier<WaterDrain> supplier2) {
        if (!p) {
            throw new IllegalStateException("The streamed Auto Drain host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
        t = Objects.requireNonNull(supplier2);
    }
}

