/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.ReachFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.attribute.EntityAttributeInstance
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.server.MinecraftServer
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.InteractionController;
import com.blacklist.loader.RangeLease;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;

public class Reach
extends Module {
    private final NumberSetting O = this.addSetting(new NumberSetting("Combat", "Combat interaction range", 3.5, 3.0, 6.0, 0.1));
    private final NumberSetting l = this.addSetting(new NumberSetting("Block", "Block interaction range", 4.5, 4.5, 8.0, 0.1));
    private final ModeSetting R = this.addSetting(new ModeSetting("Mode", "Fixed or nearby-target-limited range", "Normal", "Normal", "Dynamic"));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("OnlySword", "Only while holding a supported weapon (includes axes, trident and mace)", false));
    private static Reach T;
    private static final boolean w;
    private static Supplier<RangeLease> s;
    private static Supplier<RangeLease> x;
    private RangeLease u;

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public Reach() {
        super("Reach", "Changes how far you can hit and reach blocks", Category.COMBAT, -1);
        T = this;
    }

    public static Reach getInstance() {
        return T;
    }

    public static boolean holdingWeapon() {
        ClientPlayerEntity clientPlayerEntity = Reach.getMc().player;
        if (clientPlayerEntity == null) {
            return false;
        }
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        return itemStack.isOf(Items.field_8091) || itemStack.isOf(Items.field_8528) || itemStack.isOf(Items.field_8371) || itemStack.isOf(Items.field_8845) || itemStack.isOf(Items.field_8802) || itemStack.isOf(Items.field_22022) || itemStack.isOf(Items.field_8406) || itemStack.isOf(Items.field_8062) || itemStack.isOf(Items.field_8475) || itemStack.isOf(Items.field_8825) || itemStack.isOf(Items.field_8556) || itemStack.isOf(Items.field_22025) || itemStack.isOf(Items.field_8547) || itemStack.isOf(Items.field_49814);
    }

    private boolean E() {
        return this.isInGame();
    }

    private boolean H() {
        return this.isRuntimeActive() && this.E() && ((Boolean)this.f.getValue() == false || Reach.holdingWeapon());
    }

    @Override
    public String getStatus() {
        return this.H() ? "Configured range active" : "Waiting for player or weapon condition";
    }

    @Override
    public void onTick() {
        RangeLease rangeLease;
        RangeLease rangeLease2 = rangeLease = this.isRuntimeActive() ? this.U() : null;
        if (!this.H() || rangeLease == null) {
            this.z();
            return;
        }
        rangeLease.apply(Reach.mc.player, Reach.mc.world, (Double)this.O.getValue(), (Double)this.l.getValue(), this.R.is("Dynamic"), (MinecraftServer)mc.getServer());
    }

    @Override
    public void onDisable() {
        this.z();
    }

    private void z() {
        RangeLease rangeLease = this.Q();
        if (rangeLease != null) {
            rangeLease.release();
        }
    }

    public void beforeServerAttribute(EntityAttributeInstance entityAttributeInstance) {
        RangeLease rangeLease = this.Q();
        if (rangeLease != null) {
            rangeLease.serverAttribute(entityAttributeInstance);
        }
    }

    private RangeLease U() {
        if (w) {
            return s == null ? null : s.get();
        }
        if (this.u == null) {
            this.u = null;
        }
        return this.u;
    }

    private RangeLease Q() {
        return w ? (x == null ? null : x.get()) : this.u;
    }

    public static void useStreamedLease(Supplier<RangeLease> supplier, Supplier<RangeLease> supplier2) {
        if (!w) {
            throw new IllegalStateException("The streamed Reach host requires its bootstrap marker");
        }
        s = Objects.requireNonNull(supplier);
        x = Objects.requireNonNull(supplier2);
    }

    public double getCombatRange() {
        return Reach.getMc().player == null ? 3.0 : Reach.getMc().player.getEntityInteractionRange();
    }

    public double getCombatRangeValue() {
        return this.getCombatRange();
    }

    public double getAdjustedRange() {
        return this.getCombatRange();
    }

    public double getBlockRange() {
        return Reach.getMc().player == null ? 4.5 : Reach.getMc().player.getBlockInteractionRange();
    }

    public boolean shouldAllowAttack(Entity entity) {
        return InteractionController.eligible(entity, this.getCombatRange());
    }

    static {
        w = Reach.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

