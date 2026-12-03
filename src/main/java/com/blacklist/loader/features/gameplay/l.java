/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.ElytraHold
 *  com.blacklist.loader.ElytraHold$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.movement.AirStuck
 *  com.blacklist.module.modules.movement.ElytraHelper
 *  com.blacklist.module.modules.movement.ElytraMotion
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.ElytraControl;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.ElytraHold;
import com.blacklist.module.Module;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraHelper;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class l
implements ElytraHold {
    private ElytraHold.Host E;
    private ElytraControl c;
    private ClientPlayerEntity z;
    private ClientPlayerEntity v;
    private ClientWorld x;
    private ClientWorld D;
    private int r = -1;
    private ItemStack k = ItemStack.EMPTY;
    private ItemStack Q = ItemStack.EMPTY;
    private boolean i;
    private boolean F;

    public void attach(ElytraHold.Host host) {
        this.E = host;
        this.c = new ElytraControl(host.module());
    }

    private static MinecraftClient e() {
        return MinecraftClient.getInstance();
    }

    private boolean w() {
        LivingEntity livingEntity = ElytraHelper.currentTarget();
        return livingEntity != null && l.e().player.getEyePos().distanceTo(livingEntity.getEntityPos()) < this.E.distance();
    }

    public boolean holds() {
        MinecraftClient minecraftClient = l.e();
        return this.M() && MovementControl.canMove() && !minecraftClient.player.hasVehicle() && this.w() && (this.r >= 0 && this.G() || minecraftClient.player.isGliding());
    }

    public void enable() {
        this.i = false;
        this.F = false;
        this.g();
        this.z = l.e().player;
        this.x = l.e().world;
    }

    private boolean M() {
        MinecraftClient minecraftClient = l.e();
        return minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player == this.z && minecraftClient.world == this.x;
    }

    private boolean G() {
        MinecraftClient minecraftClient = l.e();
        return minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player == this.v && minecraftClient.world == this.D;
    }

    public void disable() {
        if (this.E == null) {
            return;
        }
        InteractionController.cancel((Module)this.E.module());
        if (this.q() && this.b()) {
            this.U();
        } else if (this.r >= 0) {
            BlacklistLog.warn((String)"ElytraMotion", (String)"Cleanup kept current equipment: owned swap no longer verifiable", (Object[])new Object[0]);
        }
        this.i = false;
        this.F = false;
        this.g();
        this.z = null;
        this.x = null;
    }

    public void tick() {
        boolean bl;
        MinecraftClient minecraftClient = l.e();
        Module module = this.E.module();
        if (!this.M()) {
            InteractionController.cancel((Module)module);
            this.i = false;
            this.F = false;
            this.g();
            return;
        }
        if (!MovementControl.canMove()) {
            return;
        }
        if (this.r >= 0 && !this.q()) {
            this.g();
            this.i = false;
            BlacklistLog.debug((String)"ElytraMotion", (String)"Equipment changed externally; released swap ownership", (Object[])new Object[0]);
        }
        if (bl = this.E.shouldFreeze()) {
            minecraftClient.player.setVelocity(Vec3d.ZERO);
            if (!this.i) {
                BlacklistLog.debug((String)"ElytraMotion", (String)"Holding near Aura target", (Object[])new Object[0]);
            }
            this.i = true;
            if (this.E.swapChestplate() && this.r < 0 && minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174).isOf(Items.field_8833) && this.J()) {
                InteractionController.requestUse((Module)module, this::l, () -> this.E.shouldFreeze() && this.E.swapChestplate() && this.J() && minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174).isOf(Items.field_8833));
            }
            return;
        }
        if (this.i) {
            this.i = false;
            this.F = this.r >= 0;
            BlacklistLog.debug((String)"ElytraMotion", (String)"Target left hold range; restoring flight", (Object[])new Object[0]);
        }
        if (this.r >= 0 && this.J()) {
            InteractionController.requestUse((Module)module, this::U, () -> !this.E.shouldFreeze() && this.q() && this.J());
        } else if (this.F && this.r < 0) {
            if (!this.Z()) {
                this.F = false;
                return;
            }
            InteractionController.requestUse((Module)module, () -> {
                if (!this.Z()) {
                    return;
                }
                this.c.startGlideNow();
                if (this.E.useFirework()) {
                    this.c.useNow(4.0, 0, () -> {});
                }
                this.F = false;
                BlacklistLog.debug((String)"ElytraMotion", (String)"Flight restored; firework={}", (Object[])new Object[]{this.E.useFirework()});
            }, this::Z);
        }
    }

    private boolean Z() {
        MinecraftClient minecraftClient = l.e();
        AirStuck airStuck = AirStuck.getInstance();
        return this.M() && MovementControl.canMove() && InteractionController.allowed() && !minecraftClient.player.getAbilities().flying && !minecraftClient.player.isOnGround() && !minecraftClient.player.isTouchingWater() && !minecraftClient.player.isInLava() && !minecraftClient.player.hasVehicle() && !this.w() && minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174).isOf(Items.field_8833) && (airStuck == null || !airStuck.shouldFreeze());
    }

    private boolean J() {
        return this.b() && InteractionController.allowed();
    }

    private boolean b() {
        MinecraftClient minecraftClient = l.e();
        return this.M() && minecraftClient.interactionManager != null && minecraftClient.player.isAlive() && !minecraftClient.player.isUsingItem() && minecraftClient.player.currentScreenHandler == minecraftClient.player.playerScreenHandler && minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    private void l() {
        MinecraftClient minecraftClient = l.e();
        int n2 = this.z();
        if (n2 < 0) {
            return;
        }
        ItemStack itemStack = minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174).copy();
        ItemStack itemStack2 = minecraftClient.player.playerScreenHandler.getSlot(n2).getStack().copy();
        ElytraMotion.exchangeChest((int)n2);
        if (ItemStack.areItemsAndComponentsEqual(minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174), itemStack2) && ItemStack.areItemsAndComponentsEqual(minecraftClient.player.playerScreenHandler.getSlot(n2).getStack(), itemStack)) {
            this.r = n2;
            this.k = itemStack;
            this.Q = itemStack2;
            this.v = minecraftClient.player;
            this.D = minecraftClient.world;
            BlacklistLog.debug((String)"ElytraMotion", (String)"Equipped chestplate from slot {}", (Object[])new Object[]{n2});
        } else {
            BlacklistLog.warn((String)"ElytraMotion", (String)"Chest swap prediction differed; kept current equipment", (Object[])new Object[0]);
        }
    }

    private int z() {
        MinecraftClient minecraftClient = l.e();
        Item[] ItemArray = new Item[]{Items.field_22028, Items.field_8058, Items.field_8523, Items.field_8678, Items.field_8873, Items.field_8577};
        for (int i2 = 9; i2 < 45; ++i2) {
            for (Item item : ItemArray) {
                if (!minecraftClient.player.playerScreenHandler.getSlot(i2).getStack().isOf(item)) continue;
                return i2;
            }
        }
        return -1;
    }

    private boolean q() {
        MinecraftClient minecraftClient = l.e();
        return this.r >= 0 && this.G() && l.y(minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174), this.Q) && l.y(minecraftClient.player.playerScreenHandler.getSlot(this.r).getStack(), this.k);
    }

    private static boolean y(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = itemStack.copy();
        itemStack3.setDamage(itemStack2.getDamage());
        return ItemStack.areEqual(itemStack3, itemStack2);
    }

    private void U() {
        if (!this.q() || !this.b()) {
            return;
        }
        ElytraMotion.exchangeChest((int)this.r);
        if (l.e().player.getEquippedStack(EquipmentSlot.field_6174).isOf(Items.field_8833)) {
            BlacklistLog.debug((String)"ElytraMotion", (String)"Restored owned elytra", (Object[])new Object[0]);
            this.g();
        } else {
            BlacklistLog.warn((String)"ElytraMotion", (String)"Elytra restore prediction differed; retaining ownership for retry", (Object[])new Object[0]);
        }
    }

    private void g() {
        this.r = -1;
        this.k = ItemStack.EMPTY;
        this.Q = ItemStack.EMPTY;
        this.v = null;
        this.D = null;
    }

    public String status() {
        return this.i ? "Holding" : (this.F ? "Resume" : "");
    }
}

