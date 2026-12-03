/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.RodThrow
 *  com.blacklist.loader.RodThrow$Host
 *  com.blacklist.mixin.CombatMinecraftAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.loader.RodThrow;
import com.blacklist.loader.features.combat.so;
import com.blacklist.loader.features.combat.sp;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class sh
implements RodThrow {
    private static final int e = 20;
    private static final long O = 250000000L;
    private static final int I = 20;
    private static final double x = 0.5;
    private RodThrow.Host K;
    private Module q;
    private MinecraftClient J;
    private ModeSetting y;
    private NumberSetting k;
    private NumberSetting n;
    private NumberSetting v;
    private CombatHotbarReturn C;
    private final so l = new so();
    private final so.u V = new so.u();
    private String g;
    private long f;
    private ClientPlayerEntity Y;
    private ClientWorld w;
    private PlayerEntity a;
    private PlayerEntity B;
    private FishingBobberEntity Z;
    private ItemStack F = ItemStack.EMPTY;
    private int D = -1;
    private int t = -1;
    private int o;
    private String u = "Enable Kill Aura";

    public void attach(RodThrow.Host host) {
        if (this.K != null) {
            return;
        }
        this.K = host;
        this.q = host.module();
        this.J = MinecraftClient.getInstance();
        this.y = host.mode();
        this.k = host.range();
        this.n = host.delay();
        this.v = host.timeout();
        this.C = new CombatHotbarReturn(this.q);
    }

    public String status() {
        return this.u;
    }

    public void manualSelection() {
        if (this.K == null || !this.q.isRuntimeActive()) {
            return;
        }
        this.H("Manual slot selection", false);
        this.l.L(System.nanoTime());
    }

    public boolean holdingRod() {
        return this.K != null && this.q.isRuntimeActive() && this.l.active() && this.C.holdingSelection();
    }

    public void yieldForAttack() {
        if (this.holdingRod()) {
            this.H("Your attack", true);
        }
    }

    public double trackingRange() {
        return this.K == null || !this.q.isRuntimeActive() || this.Y == null || this.g() < 0 ? 0.0 : (Double)this.k.getValue();
    }

    public Vec3d auraAim(LivingEntity livingEntity) {
        return this.K == null ? null : this.t(livingEntity);
    }

    public void modeChanged() {
        if (this.K != null) {
            this.H("Mode changed", true);
        }
    }

    public void enable() {
        if (this.K == null) {
            return;
        }
        this.Y = this.J.player;
        this.w = this.J.world;
        this.l.clear();
        this.V.clear();
        this.a();
        this.u = "Ready";
        this.g = null;
        BlacklistLog.info((String)"RodSwap", (String)"Auto Rod enabled; mode={}, range={}, delay={}ms, timeout={}ms", (Object[])new Object[]{this.y.getValue(), this.k.getValue(), ((Double)this.n.getValue()).longValue(), ((Double)this.v.getValue()).longValue()});
    }

    public void disable() {
        if (this.K == null) {
            return;
        }
        this.H("Disabled or disconnected", true);
        this.a();
        this.Y = null;
        this.w = null;
    }

    private boolean e() {
        MinecraftClient minecraftClient = this.J;
        return this.Y != null && this.Y == minecraftClient.player && this.w != null && this.w == minecraftClient.world && (CombatPortSupport.canAct((MinecraftClient)minecraftClient) || CombatPortSupport.canAct((MinecraftClient)minecraftClient, (CameraState.Owner)CameraState.Owner.AURA)) && !this.Y.isSpectator() && this.Y.isAlive();
    }

    private boolean t() {
        for (KeyBinding keyBinding : this.J.options.hotbarKeys) {
            if (!CombatPortSupport.clicks((KeyBinding)keyBinding)) continue;
            return true;
        }
        return false;
    }

    private boolean U() {
        if (this.Y == null || this.D < 0 || this.D >= 9) {
            return false;
        }
        ItemStack itemStack = this.Y.getInventory().getStack(this.D);
        return !itemStack.isOf(Items.field_8378) && ItemStack.areItemsAndComponentsEqual(this.F, itemStack);
    }

    private boolean X(int n2) {
        if (this.Y == null || this.w == null || n2 < 0 || n2 >= 9) {
            return false;
        }
        ItemStack itemStack = this.Y.getInventory().getStack(n2);
        return itemStack.isOf(Items.field_8378) && !itemStack.willBreakNextUse() && itemStack.isItemEnabled(this.w.getEnabledFeatures()) && !this.Y.getItemCooldownManager().isCoolingDown(itemStack);
    }

    private int g() {
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!this.X(i2)) continue;
            return i2;
        }
        return -1;
    }

    private boolean m(Entity entity2) {
        PlayerEntity playerEntity;
        return entity2 instanceof PlayerEntity && CombatPortSupport.enemy((ClientPlayerEntity)this.Y, (Entity)(playerEntity = (PlayerEntity)entity2)) && !this.Y.isTeammate(playerEntity) && playerEntity.canHit();
    }

    private static Vec3d h(Entity entity2) {
        return entity2.getEntityPos().subtract(entity2.lastX, entity2.lastY, entity2.lastZ);
    }

    private double x(PlayerEntity playerEntity) {
        return InteractionGeometry.distance((Vec3d)this.Y.getEyePos(), (Box)playerEntity.getBoundingBox());
    }

    private Entity T() {
        sp.s s10 = sp.c(this.Y.getEyePos(), this.Y.getYaw(), this.Y.getPitch());
        List<Entity> list = this.w.getOtherEntities(this.Y, this.Y.getBoundingBox().expand((Double)this.k.getValue() + 4.0), entity2 -> entity2.isAlive() && !entity2.isSpectator() && entity2.canBeHitByProjectile() && entity2 != this.Y.getVehicle());
        for (int i2 = 0; i2 < 20; ++i2) {
            Vec3d vec3d;
            Vec3d vec3d2 = s10.P();
            BlockHitResult blockHitResult = this.w.raycast(new RaycastContext(vec3d2, vec3d = s10.f(), RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1347, this.Y));
            double d2 = blockHitResult.getType() == HitResult$Type.field_1333 ? Double.POSITIVE_INFINITY : vec3d2.squaredDistanceTo(blockHitResult.getPos());
            Entity entity3 = null;
            for (Entity entity4 : list) {
                Box box = entity4.getBoundingBox().offset(sp.H(sh.h(entity4), i2)).expand(sp.F(i2));
                double d3 = sp.r(vec3d2, vec3d, box);
                if (!(d3 < d2)) continue;
                d2 = d3;
                entity3 = entity4;
            }
            if (entity3 != null || blockHitResult.getType() != HitResult$Type.field_1333) {
                return entity3;
            }
            s10 = s10.m();
        }
        return null;
    }

    private String w(PlayerEntity playerEntity) {
        if (playerEntity.isSpectator() || playerEntity.isCreative()) {
            return "creative or spectator";
        }
        if (this.Y.networkHandler.getPlayerListEntry(playerEntity.getUuid()) == null) {
            return "no player-list entry";
        }
        if (this.Y.isTeammate(playerEntity) || !this.Y.shouldDamagePlayer(playerEntity)) {
            return "teammate";
        }
        if (!playerEntity.canHit() || !playerEntity.isAttackable()) {
            return "not attackable";
        }
        return "friend";
    }

    private void Y(String string) {
        long l5 = System.nanoTime();
        if (string.equals(this.g) || this.g != null && l5 - this.f < 1000000000L) {
            return;
        }
        this.g = string;
        this.f = l5;
        BlacklistLog.info((String)"RodSwap", (String)"Waiting: {}", (Object[])new Object[]{string});
    }

    private String l(long l5) {
        if (this.Y.getMainHandStack().isOf(Items.field_8378)) {
            return "Hold your weapon, not the rod";
        }
        if (this.Y.getOffHandStack().isOf(Items.field_8378)) {
            return "Move the offhand rod to the hotbar";
        }
        if (this.Y.fishHook != null) {
            return "Existing bobber";
        }
        if (this.g() < 0) {
            return "No usable rod in hotbar";
        }
        if (!this.l.Y(l5) || this.t()) {
            return "Manual slot selection";
        }
        if (this.Y.isTouchingWater()) {
            return "In water";
        }
        if (!CombatPortSupport.handsFree((MinecraftClient)this.J, (ClientPlayerEntity)this.Y) || CombatPortSupport.clickPending((MinecraftClient)this.J) || CombatPortSupport.rightClickComing((MinecraftClient)this.J)) {
            return "Your hands are busy";
        }
        if (!CombatHotbarReturn.available((Module)this.q)) {
            return "Another module owns the hotbar";
        }
        if (InteractionController.criticalPending()) {
            return "Critical hit pending";
        }
        return null;
    }

    private boolean y(long l5) {
        return this.q.isRuntimeActive() && this.e() && !this.l.active() && this.l(l5) == null && RotationController.owns((RotationController.Owner)RotationController.Owner.AURA) && !CombatPortSupport.actedThisTick((ClientPlayerEntity)this.Y) && ((CombatMinecraftAccessor)this.J).blacklistUseDelay() <= 0;
    }

    private Vec3d t(LivingEntity livingEntity) {
        PlayerEntity playerEntity;
        block9: {
            block8: {
                if (!this.q.isRuntimeActive() || this.l.active() || !(livingEntity instanceof PlayerEntity)) break block8;
                playerEntity = (PlayerEntity)livingEntity;
                if (this.e()) break block9;
            }
            this.a();
            return null;
        }
        long l5 = System.nanoTime();
        String string = this.q(playerEntity, l5);
        if (string != null) {
            this.a();
            if (!string.isEmpty()) {
                this.Y(string);
            }
            return null;
        }
        sp.m m10 = this.n(playerEntity);
        if (m10 == null) {
            this.a();
            this.Y("No rod arc reaches " + playerEntity.getName().getString());
            return null;
        }
        if (this.B != playerEntity) {
            this.B = playerEntity;
            this.o = 0;
        }
        if (++this.o > 20) {
            BlacklistLog.info((String)"RodSwap", (String)"Throw at {} did not line up within {} ticks; retrying shortly", (Object[])new Object[]{playerEntity.getName().getString(), 20});
            this.V.h(l5, 250000000L);
            this.a();
            return null;
        }
        this.u = "Aiming";
        Vec3d vec3d = this.Y.getEyePos();
        double d2 = Math.max(1.0, vec3d.distanceTo(playerEntity.getBoundingBox().getCenter()));
        return vec3d.add(Vec3d.fromPolar(m10.p(), m10.u()).multiply(d2));
    }

    private String q(PlayerEntity playerEntity, long l5) {
        if (!this.V.v(l5)) {
            this.u = "Delay";
            return "";
        }
        if (!this.m(playerEntity)) {
            return "Kill Aura target " + playerEntity.getName().getString() + " ignored: " + this.w(playerEntity);
        }
        Aura aura = Aura.getInstance();
        if (aura == null) {
            return "";
        }
        double d2 = this.x(playerEntity);
        if (d2 <= aura.meleeRange() + 0.5) {
            this.u = "Inside sword reach";
            return "";
        }
        if (d2 > (Double)this.k.getValue()) {
            this.u = "Beyond Range";
            return "";
        }
        String string = this.l(l5);
        if (string != null) {
            this.u = string;
        }
        return string;
    }

    private sp.m n(PlayerEntity playerEntity) {
        Vec3d vec3d = this.Y.getEyePos();
        Vec3d vec3d2 = playerEntity.getBoundingBox().getCenter();
        Vec3d vec3d3 = sh.h(playerEntity);
        sp.m m10 = sp.f(vec3d, vec3d2, 20);
        for (int i2 = 0; i2 < 2 && m10 != null; ++i2) {
            m10 = sp.f(vec3d, vec3d2.add(sp.H(vec3d3, m10.T())), 20);
        }
        return m10;
    }

    private void a() {
        this.B = null;
        this.o = 0;
    }

    public void beforeInput() {
        if (this.K == null || !this.q.isRuntimeActive()) {
            return;
        }
        if (this.Y != this.J.player || this.w != this.J.world) {
            this.H("World changed", false);
            this.V.clear();
            this.a();
            this.Y = this.J.player;
            this.w = this.J.world;
        }
        if (!this.e()) {
            this.H("Paused", true);
            return;
        }
        if (this.t()) {
            this.H("Manual slot selection", false);
            this.l.L(System.nanoTime());
            return;
        }
        if (!this.l.active()) {
            return;
        }
        if (!this.C.holdingSelection()) {
            this.H("Slot ownership changed", false);
            this.l.L(System.nanoTime());
            return;
        }
        if (!this.U() || !this.X(this.t) || !CombatHotbarReturn.available((Module)this.q) || !CombatPortSupport.handsFree((MinecraftClient)this.J, (ClientPlayerEntity)this.Y) || CombatPortSupport.rightClickComing((MinecraftClient)this.J) || CombatPortSupport.clickPending((MinecraftClient)this.J) || this.J.options.attackKey.isPressed() && this.J.crosshairTarget != null && this.J.crosshairTarget.getType() == HitResult$Type.field_1332) {
            this.H("Your input takes priority", true);
            return;
        }
        if (!this.m(this.a)) {
            this.H("Target unavailable", true);
            return;
        }
        FishingBobberEntity fishingBobberEntity = this.Y.fishHook;
        if (fishingBobberEntity != null && (fishingBobberEntity.getPlayerOwner() != this.Y || fishingBobberEntity.getEntityWorld() != this.w || fishingBobberEntity.isRemoved())) {
            this.H("Bobber unavailable", true);
            return;
        }
        if (this.Z != null && fishingBobberEntity != null && fishingBobberEntity != this.Z) {
            this.H("Bobber replaced", true);
            return;
        }
        if (fishingBobberEntity != null && this.Z == null) {
            this.Z = fishingBobberEntity;
            BlacklistLog.debug((String)"RodSwap", (String)"Owned bobber observed; entity={}", (Object[])new Object[]{this.Z.getId()});
        }
        Entity entity2 = fishingBobberEntity == null ? null : fishingBobberEntity.getHookedEntity();
        boolean bl = fishingBobberEntity != null && fishingBobberEntity.age > 2 && fishingBobberEntity.getEntityPos().subtract(this.a.getBoundingBox().getCenter()).dotProduct(fishingBobberEntity.getVelocity()) > 0.0 && fishingBobberEntity.squaredDistanceTo(this.a) > 2.25;
        so.r r10 = this.l.J(System.nanoTime(), fishingBobberEntity != null, entity2 == this.a, entity2 != null && entity2 != this.a, fishingBobberEntity != null && fishingBobberEntity.isOnGround(), bl);
        if (r10 == so.r.M) {
            this.H(entity2 == this.a ? "Hit" : "Missed or timed out", true);
        } else if (r10 == so.r.x) {
            this.u = "Player hooked";
        }
    }

    public void tick() {
        if (this.K == null) {
            return;
        }
        if (!this.e()) {
            this.H("Paused", true);
            return;
        }
        if (this.l.active()) {
            if (this.l.K() == so.z.E) {
                InteractionController.requestUse((Module)this.q, this::D, this::y);
            }
            return;
        }
        Aura aura = Aura.getInstance();
        if (aura == null || !aura.isRuntimeActive()) {
            this.a();
            this.u = "Enable Kill Aura";
            return;
        }
        LivingEntity livingEntity = aura.getTarget();
        if (!(livingEntity instanceof PlayerEntity)) {
            this.a();
            if (!this.u.equals("Delay")) {
                this.u = "No player target";
            }
            return;
        }
        PlayerEntity playerEntity = (PlayerEntity)livingEntity;
        if (this.B != playerEntity) {
            return;
        }
        long l5 = System.nanoTime();
        if (!this.y(l5)) {
            String string = this.l(l5);
            this.u = string == null ? "Aiming" : string;
            return;
        }
        if (this.T() != playerEntity) {
            this.u = "Aiming";
            return;
        }
        int n2 = this.g();
        InteractionController.requestUse((Module)this.q, () -> this.M(playerEntity, n2), () -> this.y(System.nanoTime()) && this.X(n2) && this.m(playerEntity) && this.B == playerEntity && aura.getTarget() == playerEntity && this.T() == playerEntity);
    }

    private void M(PlayerEntity playerEntity, int n2) {
        this.D = this.Y.getInventory().getSelectedSlot();
        this.F = this.Y.getMainHandStack().copy();
        this.t = n2;
        this.a();
        if (!this.C.take(this.Y, n2)) {
            this.V.h(System.nanoTime(), 250000000L);
            this.H("Hotbar busy", false);
            return;
        }
        this.a = playerEntity;
        this.Z = null;
        this.l.P(System.nanoTime(), ((Double)this.v.getValue()).longValue() * 1000000L, this.y.is("Hook and Reel"));
        boolean bl = this.J.interactionManager.interactItem(this.Y, Hand.field_5808).isAccepted();
        if (!bl) {
            this.H("Throw rejected locally", true);
            return;
        }
        Swings.use((LivingEntity)this.Y, (Hand)Hand.field_5808);
        ((CombatMinecraftAccessor)this.J).blacklistUseDelay(4);
        this.u = "Thrown";
        this.g = null;
        BlacklistLog.info((String)"RodSwap", (String)"Throw; mode={}, rodSlot={}, returnSlot={}, target={}, distance={}, yaw={}, pitch={}", (Object[])new Object[]{this.y.getValue(), n2 + 1, this.D + 1, this.a.getName().getString(), String.format("%.2f", this.x(this.a)), String.format("%.1f", Float.valueOf(this.Y.getYaw())), String.format("%.1f", Float.valueOf(this.Y.getPitch()))});
    }

    private boolean y() {
        return this.q.isRuntimeActive() && this.e() && this.l.K() == so.z.E && this.C.holdingSelection() && this.U() && this.X(this.t) && CombatHotbarReturn.available((Module)this.q) && CombatPortSupport.handsFree((MinecraftClient)this.J, (ClientPlayerEntity)this.Y) && !CombatPortSupport.rightClickComing((MinecraftClient)this.J) && !CombatPortSupport.clickPending((MinecraftClient)this.J) && !CombatPortSupport.actedThisTick((ClientPlayerEntity)this.Y) && ((CombatMinecraftAccessor)this.J).blacklistUseDelay() <= 0 && this.Z != null && this.Y.fishHook == this.Z && this.Z.getHookedEntity() == this.a && this.m(this.a);
    }

    private void D() {
        if (!this.y()) {
            return;
        }
        this.l.p();
        if (!this.J.interactionManager.interactItem(this.Y, Hand.field_5808).isAccepted()) {
            this.H("Reel rejected locally", true);
            return;
        }
        Swings.use((LivingEntity)this.Y, (Hand)Hand.field_5808);
        ((CombatMinecraftAccessor)this.J).blacklistUseDelay(4);
        this.u = "Reeled";
        BlacklistLog.debug((String)"RodSwap", (String)"Reel requested for confirmed target {}; awaiting bobber removal", (Object[])new Object[]{this.a.getId()});
    }

    private void H(String string, boolean bl) {
        InteractionController.cancel((Module)this.q);
        boolean bl2 = this.l.active() || this.C.owned();
        so.z z2 = this.l.K();
        boolean bl3 = this.Y != null && this.Y == this.J.player && this.w == this.J.world && this.Y.isAlive();
        int n2 = bl3 ? this.Y.getInventory().getSelectedSlot() : -1;
        this.C.drop(this.J, bl && bl3 && this.U());
        if (bl3 && this.J.interactionManager != null && n2 != this.Y.getInventory().getSelectedSlot()) {
            ((LungeGameModeAccessor)this.J.interactionManager).blacklistSyncCarriedItem();
        }
        if (bl2) {
            this.V.R(System.nanoTime(), ((Double)this.n.getValue()).longValue() * 1000000L);
        }
        this.l.clear();
        this.a = null;
        this.Z = null;
        this.F = ItemStack.EMPTY;
        this.D = -1;
        this.t = -1;
        this.u = string;
        if (bl2) {
            BlacklistLog.info((String)"RodSwap", (String)"Throw ended: {} at {}; weapon slot restored={}", (Object[])new Object[]{string, z2, bl3 && n2 != this.Y.getInventory().getSelectedSlot()});
        }
    }
}

