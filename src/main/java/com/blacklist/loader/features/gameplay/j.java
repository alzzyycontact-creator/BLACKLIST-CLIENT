/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.loader.ElytraSwapCycle
 *  com.blacklist.loader.ElytraSwapCycle$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.movement.ElytraHelper
 *  com.blacklist.module.modules.movement.ElytraMotion
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.ElytraControl;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.loader.ElytraSwapCycle;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.ElytraHelper;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.render.BlacklistLog;
import java.util.function.ToIntFunction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public final class j
implements ElytraSwapCycle {
    public static final double L = 1.2;
    public static final double V = 1.5;
    private static final int Y = 40;
    private static final int G = 5;
    private static final int F = 10;
    private static final int H = 5;
    private ElytraSwapCycle.Host f;
    private ElytraControl c;
    private CombatHotbarReturn K;
    private ClientPlayerEntity D;
    private ClientWorld x;
    private ItemStack P;
    private Vec3d U;
    private Vec3d W = Vec3d.ZERO;
    private k R = k.J;
    private boolean E;
    private long C;
    private long v = -1L;
    private long M;
    private long e;
    private long T = -1L;
    private int p = -1;

    public void attach(ElytraSwapCycle.Host host) {
        this.f = host;
        this.c = new ElytraControl(host.module());
        this.K = new CombatHotbarReturn(host.module());
    }

    private static MinecraftClient p() {
        return MinecraftClient.getInstance();
    }

    public String phaseStatus() {
        return this.R == k.D ? "Elytra on" : (this.R == k.E ? "Equipping" : null);
    }

    public void enable() {
        this.F();
        this.D = null;
        this.x = null;
        this.f.status("");
        BlacklistLog.info((String)"ElytraSwap", (String)"Enabled; swap range={}, start gliding={}, swap on landing={}, hotbar only={}", (Object[])new Object[]{this.f.swapRange(), this.f.startGliding(), this.f.swapOnLanding(), this.f.hotbarOnly()});
    }

    public void disable() {
        if (this.f == null) {
            return;
        }
        InteractionController.cancel((Module)this.f.module());
        if (this.K.owned()) {
            this.K.drop(j.p(), true);
        }
        if (this.R != k.J) {
            BlacklistLog.info((String)"ElytraSwap", (String)"Disabled during a swap; equipment left as worn", (Object[])new Object[0]);
        }
        this.F();
        this.D = null;
        this.x = null;
    }

    private void F() {
        this.R = k.J;
        this.p = -1;
        this.v = -1L;
        this.T = -1L;
        this.U = null;
        this.W = Vec3d.ZERO;
        this.E = false;
        ElytraControl.releaseChest((Module)this.f.module());
        this.c.reset();
    }

    public void tick() {
        MinecraftClient minecraftClient = j.p();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity != this.D || minecraftClient.world != this.x) {
            if (this.R != k.J) {
                BlacklistLog.info((String)"ElytraSwap", (String)"World changed; swap state released", (Object[])new Object[0]);
            }
            this.F();
            this.D = clientPlayerEntity;
            this.x = minecraftClient.world;
        }
        ++this.C;
        if (this.f.claimedByOther()) {
            if (this.R != k.J) {
                BlacklistLog.info((String)"ElytraSwap", (String)"Elytra Pilot took the flight; swap state released", (Object[])new Object[0]);
                this.F();
            }
            return;
        }
        boolean bl = this.T(clientPlayerEntity);
        this.b(clientPlayerEntity);
        if (bl && this.C <= this.v) {
            this.v = -1L;
            this.F(clientPlayerEntity);
        }
        if (this.R == k.E) {
            this.P();
        } else if (this.R == k.D) {
            this.i(clientPlayerEntity);
        }
    }

    private boolean T(ClientPlayerEntity clientPlayerEntity) {
        Vec3d vec3d = clientPlayerEntity.getEntityPos();
        boolean bl = this.U != null && j.G(vec3d.subtract(this.U), this.W);
        this.U = vec3d;
        this.W = clientPlayerEntity.getVelocity();
        return bl;
    }

    private void b(ClientPlayerEntity clientPlayerEntity) {
        boolean bl;
        if (this.P == null) {
            this.P = new ItemStack(Items.field_8634);
        }
        if ((bl = clientPlayerEntity.getItemCooldownManager().isCoolingDown(this.P)) && !this.E) {
            this.v = Math.max(this.v, this.C + 40L);
        }
        this.E = bl;
        for (Entity entity : j.p().world.getEntities()) {
            EnderPearlEntity enderPearlEntity;
            if (!(entity instanceof EnderPearlEntity) || (enderPearlEntity = (EnderPearlEntity)entity).isRemoved() || enderPearlEntity.getOwner() != clientPlayerEntity) continue;
            this.v = Math.max(this.v, this.C + 5L);
            return;
        }
    }

    private void F(ClientPlayerEntity clientPlayerEntity) {
        if (this.R != k.J) {
            return;
        }
        if (clientPlayerEntity.isOnGround() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.hasVehicle() || !j.p().world.isSpaceEmpty(clientPlayerEntity, clientPlayerEntity.getBoundingBox().stretch(0.0, -1.5, 0.0))) {
            BlacklistLog.debug((String)"ElytraSwap", (String)"Pearl teleport ended near the ground or in water; no swap", (Object[])new Object[0]);
            return;
        }
        if (this.m(clientPlayerEntity)) {
            BlacklistLog.info((String)"ElytraSwap", (String)"Caught next to an opponent; keeping the chestplate on", (Object[])new Object[0]);
            return;
        }
        this.f.status("");
        if (j.d(clientPlayerEntity)) {
            this.p = -1;
            this.r();
            BlacklistLog.info((String)"ElytraSwap", (String)"Caught with the elytra already on", (Object[])new Object[0]);
            return;
        }
        this.R = k.E;
        this.M = this.C + 10L;
        BlacklistLog.info((String)"ElytraSwap", (String)"Pearl catch seen at y {}; equipping the elytra", (Object[])new Object[]{Math.round(clientPlayerEntity.getY())});
    }

    private void P() {
        if (this.C > this.M) {
            this.B("Could not equip the elytra in time");
            return;
        }
        InteractionController.requestUse((Module)this.f.module(), this::R, () -> this.R == k.E && this.D());
    }

    private void i(ClientPlayerEntity clientPlayerEntity) {
        boolean bl;
        if (!j.d(clientPlayerEntity)) {
            BlacklistLog.info((String)"ElytraSwap", (String)"Elytra was taken off by something else; swap state released", (Object[])new Object[0]);
            this.e();
            return;
        }
        boolean bl2 = this.m(clientPlayerEntity);
        boolean bl3 = bl = this.f.swapOnLanding() && clientPlayerEntity.isOnGround();
        if (bl2 || bl) {
            if (this.t() < 0) {
                this.f.status("No chestplate");
                return;
            }
            InteractionController.requestUse((Module)this.f.module(), () -> this.p(bl2 ? "opponent in range" : "landed"), () -> this.R == k.D && this.D());
            return;
        }
        if (this.f.startGliding() && this.C > this.e && this.C <= this.T && !clientPlayerEntity.isGliding() && !clientPlayerEntity.isOnGround() && InteractionController.allowed() && this.c.startGlideNow()) {
            this.T = -1L;
        }
    }

    private void r() {
        this.R = k.D;
        this.e = this.C;
        this.T = this.C + 5L;
        ElytraControl.holdChest((Module)this.f.module());
    }

    private void e() {
        this.R = k.J;
        this.p = -1;
        this.T = -1L;
        ElytraControl.releaseChest((Module)this.f.module());
    }

    private void B(String string) {
        this.e();
        this.f.status(string);
        BlacklistLog.info((String)"ElytraSwap", (String)"Elytra not equipped: {}", (Object[])new Object[]{string});
    }

    private void R() {
        boolean bl;
        int n2 = this.f(j::u);
        if (n2 < 0) {
            this.B(this.f.hotbarOnly() ? "No elytra in hotbar" : "No elytra");
            return;
        }
        ClientPlayerEntity clientPlayerEntity = j.p().player;
        boolean bl2 = bl = j.N(clientPlayerEntity.getEquippedStack(EquipmentSlot.field_6174)) > 0;
        if (!this.E(n2) || !j.d(clientPlayerEntity)) {
            return;
        }
        this.p = bl ? n2 : -1;
        this.r();
        BlacklistLog.info((String)"ElytraSwap", (String)"Elytra equipped from inventory slot {}; chestplate kept there: {}", (Object[])new Object[]{n2, bl});
    }

    private void p(String string) {
        int n2 = this.t();
        if (n2 < 0) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = j.p().player;
        if (!this.E(n2) || j.d(clientPlayerEntity)) {
            return;
        }
        this.e();
        BlacklistLog.info((String)"ElytraSwap", (String)"Chestplate back on from inventory slot {}: {}", (Object[])new Object[]{n2, string});
    }

    private int t() {
        if (this.p >= 0 && j.N(j.p().player.getInventory().getStack(this.p)) > 0) {
            return this.p;
        }
        return this.f(j::N);
    }

    private int f(ToIntFunction<ItemStack> toIntFunction) {
        return ElytraControl.bestSlot((ClientPlayerEntity)j.p().player, toIntFunction, (boolean)this.f.hotbarOnly());
    }

    private boolean E(int n2) {
        if (n2 < 9) {
            return this.U(n2);
        }
        if (!this.m()) {
            return false;
        }
        ElytraMotion.exchangeChest((int)n2);
        return true;
    }

    private boolean U(int n2) {
        MinecraftClient minecraftClient = j.p();
        return ElytraControl.wearFromHotbar((MinecraftClient)minecraftClient, (ClientPlayerEntity)minecraftClient.player, (CombatHotbarReturn)this.K, (int)n2, (int)-1);
    }

    private boolean D() {
        MinecraftClient minecraftClient = j.p();
        return this.f.active() && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player == this.D && InteractionController.allowed() && !minecraftClient.player.isUsingItem() && !Aura.blocksUse();
    }

    private boolean m() {
        MinecraftClient minecraftClient = j.p();
        return minecraftClient.player.currentScreenHandler == minecraftClient.player.playerScreenHandler && minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    private static boolean d(ClientPlayerEntity clientPlayerEntity) {
        return ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity);
    }

    private boolean m(ClientPlayerEntity clientPlayerEntity) {
        LivingEntity livingEntity = ElytraHelper.currentTarget();
        if (livingEntity != null && this.d(clientPlayerEntity, livingEntity)) {
            return true;
        }
        for (AbstractClientPlayerEntity abstractClientPlayerEntity : j.p().world.getPlayers()) {
            if (abstractClientPlayerEntity == clientPlayerEntity || !CombatPortSupport.enemy((ClientPlayerEntity)clientPlayerEntity, (Entity)abstractClientPlayerEntity) || !this.d(clientPlayerEntity, abstractClientPlayerEntity)) continue;
            return true;
        }
        return false;
    }

    private boolean d(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        return j.H(clientPlayerEntity.getEyePos(), clientPlayerEntity.getVelocity(), livingEntity.getBoundingBox(), this.f.swapRange()) && clientPlayerEntity.canSee(livingEntity);
    }

    public static boolean G(Vec3d vec3d, Vec3d vec3d2) {
        return vec3d.length() > 1.2 && vec3d.subtract(vec3d2).length() > 1.2;
    }

    public static boolean H(Vec3d vec3d, Vec3d vec3d2, Box box, double d2) {
        return Math.min(InteractionGeometry.distance((Vec3d)vec3d, (Box)box), InteractionGeometry.distance((Vec3d)vec3d.add(vec3d2), (Box)box)) <= d2;
    }

    public static int N(ItemStack itemStack) {
        return ElytraControl.chestRank((ItemStack)itemStack);
    }

    public static int u(ItemStack itemStack) {
        return ElytraControl.elytraScore((ItemStack)itemStack);
    }

    private static enum k {

        J,
        E,
        D;

    }
}

