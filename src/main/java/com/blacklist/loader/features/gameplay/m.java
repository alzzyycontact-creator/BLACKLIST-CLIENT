/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.BucketLanding
 *  com.blacklist.loader.BucketLanding$Host
 *  com.blacklist.mixin.CombatMinecraftAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.loader.BucketLanding;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class m
implements BucketLanding {
    public static final float X = 89.5f;
    public static final double U = -0.6;
    public static final int m = 3;
    public static final int c = 40;
    private Module Z;
    private MinecraftClient b;
    private NumberSetting P;
    private BooleanSetting g;
    private CombatHotbarReturn w;
    private e E = com.blacklist.loader.features.gameplay.m.e.A;
    private ClientPlayerEntity eV;
    private ClientWorld R;
    private float l;
    private int a;
    private String W = "Ready";

    public static boolean p(boolean bl, boolean bl2, double d2, double d3, double d4) {
        return !bl && !bl2 && d2 >= d4 && d3 < -0.6;
    }

    public static boolean k(boolean bl, boolean bl2, int n2) {
        return (bl || bl2) && n2 >= 3;
    }

    public void attach(BucketLanding.Host host) {
        if (this.Z != null) {
            return;
        }
        this.Z = host.module();
        this.b = MinecraftClient.getInstance();
        this.P = host.fallDistance();
        this.g = host.pickUp();
        this.w = new CombatHotbarReturn(this.Z);
    }

    public String status() {
        return this.W;
    }

    public void enable() {
        this.o();
        this.eV = this.b.player;
        this.R = this.b.world;
        this.W = "Ready";
        BlacklistLog.info((String)"AutoMLG", (String)"Enabled; fall distance {} blocks, pick up={}", (Object[])new Object[]{((Double)this.P.getValue()).intValue(), this.g.getValue()});
    }

    public void disable() {
        if (this.Z == null) {
            return;
        }
        InteractionController.cancel((Module)this.Z);
        if (this.E != com.blacklist.loader.features.gameplay.m.e.A && this.eV != null && this.eV == this.b.player) {
            this.w.drop(this.b, true);
            this.eV.setPitch(this.l);
        }
        this.o();
        this.eV = null;
        this.R = null;
    }

    private void o() {
        InteractionController.cancel((Module)this.Z);
        this.E = com.blacklist.loader.features.gameplay.m.e.A;
        this.a = 0;
    }

    private boolean T() {
        CameraState.Owner owner = CameraState.owner();
        return !InteractionController.allowed() || this.b.currentScreen != null || owner != CameraState.Owner.NONE;
    }

    public void tick() {
        if (this.eV != this.b.player || this.R != this.b.world) {
            this.w.drop(this.b, false);
            this.o();
            this.eV = this.b.player;
            this.R = this.b.world;
        }
        if (this.T()) {
            if (this.E != com.blacklist.loader.features.gameplay.m.e.A) {
                this.W = "Paused";
            }
            return;
        }
        switch (this.E.ordinal()) {
            case 0: {
                this.V();
                break;
            }
            case 1: {
                this.l();
                break;
            }
            case 2: {
                this.m();
                break;
            }
            case 3: {
                this.s();
            }
        }
    }

    private void V() {
        PlayerAbilities playerAbilities = this.eV.getAbilities();
        if (playerAbilities.flying || playerAbilities.invulnerable || this.eV.isGliding() || this.eV.hasVehicle() || !com.blacklist.loader.features.gameplay.m.p(this.eV.isOnGround(), this.eV.isTouchingWater(), this.eV.fallDistance, this.eV.getVelocity().y, (Double)this.P.getValue())) {
            return;
        }
        if (PlacementControl.slot((Item)Items.WATER_BUCKET, (boolean)true) == -1) {
            this.W = "No water bucket in hotbar or hands";
            return;
        }
        if (this.R.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, this.eV.getBlockPos()).booleanValue()) {
            this.W = "Water evaporates here";
            return;
        }
        this.l = this.eV.getPitch();
        this.a = 0;
        this.E = com.blacklist.loader.features.gameplay.m.e.j;
        this.W = "Falling";
        this.X(Items.WATER_BUCKET);
        BlacklistLog.debug((String)"AutoMLG", (String)"Armed after {} blocks at {} blocks per tick", (Object[])new Object[]{String.format(Locale.ROOT, "%.1f", this.eV.fallDistance), String.format(Locale.ROOT, "%.2f", this.eV.getVelocity().y)});
        this.l();
    }

    private void l() {
        if (this.eV.isOnGround() || this.eV.isTouchingWater() || this.eV.fallDistance <= 0.0) {
            this.E = com.blacklist.loader.features.gameplay.m.e.f;
            this.s();
            return;
        }
        this.y();
        this.W = "Falling";
        if (this.c(this.eV.getYaw(), 89.5f) == null) {
            return;
        }
        InteractionController.requestUse((Module)this.Z, this::x, this::G);
    }

    private void m() {
        this.y();
        ++this.a;
        if (this.a > 40) {
            this.W = "Pick up timed out";
            this.E = com.blacklist.loader.features.gameplay.m.e.f;
            return;
        }
        if (!com.blacklist.loader.features.gameplay.m.k(this.eV.isOnGround(), this.eV.isTouchingWater(), this.a)) {
            return;
        }
        InteractionController.requestUse((Module)this.Z, this::B, () -> this.E == com.blacklist.loader.features.gameplay.m.e.N && this.s(Items.BUCKET));
    }

    private void s() {
        int n2 = this.eV.getInventory().getSelectedSlot();
        this.w.drop(this.b, true);
        if (this.b.interactionManager != null && n2 != this.eV.getInventory().getSelectedSlot()) {
            ((LungeGameModeAccessor)this.b.interactionManager).blacklistSyncCarriedItem();
        }
        RotationController.request((Module)this.Z, (RotationController.Owner)RotationController.Owner.AUTOMLG, (float)this.eV.getYaw(), (float)this.l, (double)1.0);
        this.o();
        this.W = "Ready";
    }

    private void y() {
        RotationController.request((Module)this.Z, (RotationController.Owner)RotationController.Owner.AUTOMLG, (float)this.eV.getYaw(), (float)89.5f, (double)1.0);
    }

    private Vec3d c(float f2, float f3) {
        Vec3d vec3d;
        Vec3d vec3d2 = this.eV.getEyePos();
        BlockHitResult blockHitResult = this.R.raycast(new RaycastContext(vec3d2, vec3d = vec3d2.add(Vec3d.fromPolar(f3, f2).multiply(this.eV.getBlockInteractionRange())), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.eV));
        return blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult.getPos() : null;
    }

    private boolean G() {
        return this.E == com.blacklist.loader.features.gameplay.m.e.j && !this.eV.isOnGround() && !this.eV.isTouchingWater() && Math.abs(this.eV.getPitch() - 89.5f) < 0.5f && !this.eV.isUsingItem() && this.s(Items.WATER_BUCKET) && this.c(this.eV.getYaw(), this.eV.getPitch()) != null;
    }

    private boolean s(Item item) {
        int n2 = PlacementControl.slot((Item)item, (boolean)true);
        return n2 == -2 || n2 >= 0 && (n2 == this.eV.getInventory().getSelectedSlot() || CombatHotbarReturn.available((Module)this.Z));
    }

    private Hand X(Item item) {
        int n2 = PlacementControl.slot((Item)item, (boolean)true);
        if (n2 == -2) {
            return Hand.OFF_HAND;
        }
        if (n2 < 0) {
            return null;
        }
        if (n2 != this.eV.getInventory().getSelectedSlot() && !this.w.take(this.eV, n2)) {
            return null;
        }
        return Hand.MAIN_HAND;
    }

    private boolean L(Item item) {
        Hand hand = this.X(item);
        if (hand == null) {
            return false;
        }
        boolean bl = this.b.interactionManager.interactItem(this.eV, hand).isAccepted();
        if (bl) {
            Swings.use((LivingEntity)this.eV, (Hand)hand);
            ((CombatMinecraftAccessor)this.b).blacklistUseDelay(4);
        }
        return bl;
    }

    private void x() {
        if (!this.G()) {
            return;
        }
        if (!this.L(Items.WATER_BUCKET)) {
            this.W = "Water placement rejected";
            return;
        }
        this.E = (Boolean)this.g.getValue() != false ? com.blacklist.loader.features.gameplay.m.e.N : com.blacklist.loader.features.gameplay.m.e.f;
        this.a = 0;
        this.W = "Water placed";
        BlacklistLog.debug((String)"AutoMLG", (String)"Water placed after {} blocks", (Object[])new Object[]{String.format(Locale.ROOT, "%.1f", this.eV.fallDistance)});
    }

    private void B() {
        boolean bl = this.L(Items.BUCKET);
        this.W = bl ? "Water picked up" : "Pick up rejected";
        this.E = com.blacklist.loader.features.gameplay.m.e.f;
        BlacklistLog.debug((String)"AutoMLG", (String)"Pick up {}", (Object[])new Object[]{bl ? "requested" : "rejected locally"});
    }

    public static enum e {

        A,
        j,
        N,
        f;

    }
}

