/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AntiTrapFactory
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.Items
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.loader.TrapDenial;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class AntiTrap
extends PlacementControl.PlacementModule {
    private static AntiTrap W;
    private static final boolean f;
    private static Supplier<TrapDenial> S;
    private final BooleanSetting G = this.flag("Only On Ground", "Wait while jumping or falling, since the trap cells move with you", true);
    private Object o;
    private Object B;
    private Object J;
    private Object r;
    private int p;
    private int j;
    private BlockPos T;

    public AntiTrap() {
        super("AntiTrap", "Places end crystals next to you so people can't trap you", 1);
        W = this;
        this.rotation.onChange(string -> {
            PlacementControl.cancel(this);
            this.e();
        });
    }

    public static AntiTrap getInstance() {
        return W;
    }

    private boolean K(BlockPos blockPos2) {
        TrapDenial trapDenial = AntiTrap.r();
        if (trapDenial == null) {
            return false;
        }
        List<BlockPos> list = trapDenial.feet((PlayerEntity)AntiTrap.mc.player);
        return trapDenial.bases(list).contains(blockPos2) && trapDenial.crystalSpot(AntiTrap.mc.world, blockPos2) && trapDenial.covered(blockPos2, trapDenial.trapCells(list)).stream().anyMatch(blockPos -> trapDenial.open(AntiTrap.mc.world, (BlockPos)blockPos));
    }

    @Override
    protected void aim(float f, float f2) {
        if (!CameraState.canAcquire(CameraState.Owner.ANTITRAP)) {
            return;
        }
        super.aim(f, f2);
        if (RotationController.owns(RotationController.Owner.PLACEMENT)) {
            this.J = AntiTrap.mc.player;
            this.r = AntiTrap.mc.world;
            this.p = AntiTrap.mc.player.age;
            CameraState.acquire(CameraState.Owner.ANTITRAP);
        } else {
            this.e();
        }
    }

    private void e() {
        this.r = null;
        this.J = null;
        CameraState.release(CameraState.Owner.ANTITRAP);
    }

    public boolean wantsFreeView() {
        return !(!this.isRuntimeActive() || !this.rotation.is("Visible") || AntiTrap.mc.player == null || this.J != AntiTrap.mc.player || this.r != AntiTrap.mc.world || AntiTrap.mc.player.age < this.p || AntiTrap.mc.player.age - this.p > 1 || (Boolean)this.pauseUsing.getValue() != false && AntiTrap.mc.player.isUsingItem() || (Boolean)this.pauseMining.getValue() != false && AntiTrap.mc.options.attackKey.isPressed());
    }

    public float modelBodyYaw(float f) {
        if (!this.isRuntimeActive() || CameraState.owner() != CameraState.Owner.ANTITRAP || !RotationController.owns(RotationController.Owner.PLACEMENT)) {
            return f;
        }
        AntiTrap.mc.player.setHeadYaw(AntiTrap.mc.player.getYaw());
        return AntiTrap.mc.player.getYaw();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.T = null;
        BlacklistLog.info("AntiTrap", "Trap denial active; opponents within {} blocks, only on ground={}", this.targetRange.getValue(), this.G.getValue());
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.T = null;
        this.B = null;
        this.o = null;
        this.e();
    }

    @Override
    public void onTick() {
        List<BlockPos> list;
        List<BlockPos> list2;
        List<BlockPos> list3;
        PlacementControl.cancel(this);
        if (this.o != AntiTrap.mc.world || this.B != AntiTrap.mc.player) {
            this.T = null;
            this.o = AntiTrap.mc.world;
            this.B = AntiTrap.mc.player;
        }
        if (!this.previewReady()) {
            return;
        }
        TrapDenial trapDenial = AntiTrap.r();
        if (trapDenial == null) {
            this.T = null;
            this.status("Waiting for the feature to load");
            return;
        }
        PlayerEntity playerEntity = this.target();
        if (playerEntity == null) {
            this.T = null;
            this.status("Waiting for an opponent in range");
            return;
        }
        if (((Boolean)this.G.getValue()).booleanValue() && !AntiTrap.mc.player.isOnGround()) {
            this.status("Waiting until you land");
            return;
        }
        if (PlacementControl.slot(Items.END_CRYSTAL, (Boolean)this.autoSwitch.getValue()) == -1) {
            this.status("End crystals missing from hotbar");
            return;
        }
        if (this.T != null) {
            if (trapDenial.crystalSpot(AntiTrap.mc.world, this.T) && AntiTrap.mc.player.age - this.j < 10) {
                this.status("Waiting for crystal spawn");
                return;
            }
            if (trapDenial.crystalSpot(AntiTrap.mc.world, this.T)) {
                BlacklistLog.info("AntiTrap", "No crystal appeared on {}; retrying", this.T.toShortString());
            }
            this.T = null;
        }
        if ((list3 = (list2 = trapDenial.trapCells(list = trapDenial.feet((PlayerEntity)AntiTrap.mc.player))).stream().filter(blockPos -> trapDenial.open(AntiTrap.mc.world, (BlockPos)blockPos)).toList()).isEmpty()) {
            this.status(list2.stream().anyMatch(PlacementControl::replaceable) ? "Trap cells covered" : "Head cells and roof are already blocked");
            return;
        }
        Vec3d vec3d = AntiTrap.mc.player.getEyePos();
        List<BlockPos> list4 = trapDenial.candidates(AntiTrap.mc.world, list, list3, vec3d);
        if (list4.isEmpty()) {
            this.status(trapDenial.bases(list).stream().anyMatch(blockPos -> trapDenial.crystalSpot(AntiTrap.mc.world, (BlockPos)blockPos)) ? "Crystal bases beside you cover no open trap cell" : "Stand beside obsidian or bedrock so crystals can cover your trap cells");
            return;
        }
        if (!this.ready()) {
            return;
        }
        for (BlockPos blockPos2 : list4) {
            int n = trapDenial.covered(blockPos2, list3).size();
            boolean bl2 = PlacementControl.requestUse(this, blockPos2, Items.END_CRYSTAL, (Double)this.range.getValue(), this.rotation.is("Visible"), (Boolean)this.autoSwitch.getValue(), () -> this.ready() && this.targetValid(playerEntity) && this.K(blockPos2), () -> true, bl -> {
                this.placementCompleted((boolean)bl);
                if (!bl.booleanValue()) {
                    return;
                }
                this.T = blockPos2;
                this.j = AntiTrap.mc.player.age;
                BlacklistLog.info("AntiTrap", "Crystal placed on {} to cover {} open trap cells; nearest opponent {}", blockPos2.toShortString(), n, playerEntity.getName().getString());
            });
            if (!bl2) continue;
            this.status("Preparing crystal placement");
            return;
        }
        this.status("Crystal bases beside you are out of reach or hidden from view");
    }

    private static TrapDenial r() {
        return f ? (S == null ? null : S.get()) : com.blacklist.loader.features.combat.m.J;
    }

    public static void useStreamedDenial(Supplier<TrapDenial> supplier) {
        if (!f) {
            throw new IllegalStateException("The streamed AntiTrap host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
    }

    static {
        f = AntiTrap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

