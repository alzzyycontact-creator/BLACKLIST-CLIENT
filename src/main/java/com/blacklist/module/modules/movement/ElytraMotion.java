/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.ElytraHoldFactory
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ElytraControl;
import com.blacklist.loader.ElytraHold;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.client.MinecraftClient;

public final class ElytraMotion
extends Module {
    private static ElytraMotion d;
    private final NumberSetting G = this.addSetting(new NumberSetting("Distance", "Distance from your eyes to the Kill Aura target", 3.0, 0.1, 6.0, 0.1));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Swap Chestplate", "Equip a chestplate while holding near the target", true));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Use Firework", "Use a hotbar firework when returning to flight", true));
    private final BooleanSetting O = this.addSetting(new BooleanSetting("Legit", "Retained reference preference; takeoff uses normal client actions", false));
    private static final boolean k;
    private static Supplier<ElytraHold> N;
    private static Supplier<ElytraHold> U;
    private final ElytraHold.Host r = new ElytraHold.Host(){

        @Override
        public Module module() {
            return ElytraMotion.this;
        }

        @Override
        public double distance() {
            return (Double)ElytraMotion.this.G.getValue();
        }

        @Override
        public boolean swapChestplate() {
            return (Boolean)ElytraMotion.this.D.getValue();
        }

        @Override
        public boolean useFirework() {
            return (Boolean)ElytraMotion.this.K.getValue();
        }

        @Override
        public boolean shouldFreeze() {
            return ElytraMotion.this.shouldFreeze();
        }
    };
    private final ElytraHold s;
    private ElytraHold j = this.s = k ? null : new com.blacklist.loader.features.gameplay.l();

    public ElytraMotion() {
        super("ElytraMotion", "Keeps you close to your Kill Aura target while flying with elytra", Category.MOVEMENT, -1);
        d = this;
        this.K.visibleWhen(this.D::getValue);
        this.O.visibleWhen(() -> false);
        if (this.s != null) {
            this.s.attach(this.r);
        }
    }

    public static ElytraMotion getInstance() {
        return d;
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.CONSTRAINT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    private ElytraHold D() {
        ElytraHold elytraHold;
        if (!k) {
            return this.s;
        }
        ElytraHold elytraHold2 = elytraHold = N == null ? null : N.get();
        if (elytraHold != this.j) {
            this.j = elytraHold;
            if (elytraHold != null) {
                elytraHold.attach(this.r);
                elytraHold.enable();
                BlacklistLog.debug("ElytraMotion", "Target hold attached", new Object[0]);
            }
        }
        return elytraHold;
    }

    private ElytraHold f() {
        if (!k) {
            return this.s;
        }
        ElytraHold elytraHold = U == null ? null : U.get();
        return elytraHold != null && elytraHold == this.j ? elytraHold : null;
    }

    public static void useStreamedHold(Supplier<ElytraHold> supplier, Supplier<ElytraHold> supplier2) {
        if (!k) {
            throw new IllegalStateException("The streamed Elytra Motion host requires its bootstrap marker");
        }
        N = Objects.requireNonNull(supplier);
        U = Objects.requireNonNull(supplier2);
    }

    public boolean shouldFreeze() {
        if (!this.isRuntimeActive() || ElytraControl.flightClaimedByOther(this)) {
            return false;
        }
        ElytraHold elytraHold = this.f();
        return elytraHold != null && elytraHold.holds();
    }

    @Override
    public void onEnable() {
        ElytraHold elytraHold = this.f();
        if (elytraHold != null) {
            elytraHold.enable();
        }
    }

    @Override
    public void onDisable() {
        ElytraHold elytraHold = this.f();
        if (elytraHold != null) {
            elytraHold.disable();
        }
    }

    @Override
    public void onTick() {
        ElytraHold elytraHold = this.D();
        if (elytraHold != null) {
            elytraHold.tick();
        }
    }

    public static void exchangeChest(int n) {
        MinecraftClient minecraftClient = ElytraMotion.getMc();
        int n2 = minecraftClient.player.playerScreenHandler.syncId;
        minecraftClient.interactionManager.clickSlot(n2, n, 0, SlotActionType.PICKUP, (PlayerEntity)minecraftClient.player);
        minecraftClient.interactionManager.clickSlot(n2, 6, 0, SlotActionType.PICKUP, (PlayerEntity)minecraftClient.player);
        minecraftClient.interactionManager.clickSlot(n2, n, 0, SlotActionType.PICKUP, (PlayerEntity)minecraftClient.player);
    }

    @Override
    public String getStatus() {
        ElytraHold elytraHold = this.f();
        return elytraHold == null ? "" : elytraHold.status();
    }

    static {
        k = ElytraMotion.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

