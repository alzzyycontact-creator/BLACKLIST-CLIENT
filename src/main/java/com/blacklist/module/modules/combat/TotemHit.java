/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.TotemFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.Items
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.InteractionController;
import com.blacklist.loader.TotemSwap;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class TotemHit
extends Module {
    private static TotemHit O;
    private static final boolean W;
    private static Supplier<TotemSwap> t;
    private final NumberSetting p = this.addSetting(new NumberSetting("Switch Delay", "Milliseconds before returning to your totem after the sword hit", 30.0, 10.0, 100.0, 1.0));
    private final CombatHotbarReturn U = new CombatHotbarReturn(this);
    private long j;
    private String o = "Ready";

    public TotemHit() {
        super("Totem Hit", "Swaps to your sword for a hit while you're holding a totem, then swaps back", Category.COMBAT, -1);
        O = this;
    }

    public static void beforeAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        TotemHit totemHit = O;
        if (totemHit == null || !totemHit.isRuntimeActive() || entity == null || InteractionController.automatedAttack()) {
            return;
        }
        MinecraftClient minecraftClient = TotemHit.getMc();
        if (clientPlayerEntity != minecraftClient.player || totemHit.U.owned() || !clientPlayerEntity.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }
        TotemSwap totemSwap = TotemHit.d();
        if (totemSwap == null) {
            return;
        }
        int n = totemSwap.sword(clientPlayerEntity);
        if (n < 0) {
            totemHit.o = "No sword in hotbar";
            return;
        }
        if (!totemHit.U.take(clientPlayerEntity, n)) {
            totemHit.o = "Hotbar busy";
            return;
        }
        totemHit.j = System.nanoTime();
        totemHit.o = "Sword hit";
        BlacklistLog.debug("TotemHit", "Hit {} with hotbar sword {}", entity.getId(), n + 1);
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
        return this.isEnabled() ? this.o : "";
    }

    @Override
    public void onEnable() {
        this.o = "Ready";
        BlacklistLog.info("TotemHit", "Enabled; switch delay {} ms", ((Double)this.p.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        if (this.U.owned()) {
            this.U.drop(TotemHit.getMc(), true);
        }
    }

    @Override
    public void onTick() {
        if (!this.U.owned()) {
            return;
        }
        TotemSwap totemSwap = TotemHit.d();
        if (totemSwap != null && !totemSwap.due(this.j, System.nanoTime(), (Double)this.p.getValue())) {
            return;
        }
        this.U.drop(mc, true);
        this.o = "Ready";
    }

    private static TotemSwap d() {
        return W ? (t == null ? null : t.get()) : com.blacklist.loader.features.combat.z.q;
    }

    public static void useStreamedSwap(Supplier<TotemSwap> supplier) {
        if (!W) {
            throw new IllegalStateException("The streamed Totem Hit host requires its bootstrap marker");
        }
        t = Objects.requireNonNull(supplier);
    }

    static {
        W = TotemHit.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

