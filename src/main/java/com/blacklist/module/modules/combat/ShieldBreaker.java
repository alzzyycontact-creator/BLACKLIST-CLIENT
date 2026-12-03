/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.ShieldFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.loader.ShieldSwap;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public final class ShieldBreaker
extends Module {
    private static ShieldBreaker p;
    private static final boolean j;
    private static Supplier<ShieldSwap> F;
    private static Supplier<ShieldSwap> L;
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Swap Back", "Return to your previous hotbar slot on the tick after the hit", true));
    private final CombatHotbarReturn Q = new CombatHotbarReturn(this);
    private String C = "Ready";
    private ShieldSwap o;

    public ShieldBreaker() {
        super("Shield Breaker", "When you hit a raised shield it swaps to your best axe for the hit, then back to your slot", Category.COMBAT, -1);
        p = this;
    }

    @Override
    public String getDisplayName() {
        return "Axe Shield Breaker";
    }

    public static void beforeAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        ShieldBreaker shieldBreaker = p;
        if (shieldBreaker == null || !shieldBreaker.isRuntimeActive() || InteractionController.automatedAttack() || !(entity instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity playerEntity = (PlayerEntity)entity;
        if (clientPlayerEntity != ShieldBreaker.getMc().player || shieldBreaker.Q.owned()) {
            return;
        }
        ShieldSwap shieldSwap = shieldBreaker.o();
        if (shieldSwap == null || !shieldSwap.blocks(clientPlayerEntity, playerEntity)) {
            return;
        }
        Mace mace = Mace.getInstance();
        if (mace != null && mace.claimsStunSlam(clientPlayerEntity, (Entity)playerEntity)) {
            shieldBreaker.C = "Stun Slam by Auto Mace";
            return;
        }
        int n = shieldSwap.axe(clientPlayerEntity);
        if (n < 0) {
            shieldBreaker.C = "No axe in hotbar";
            return;
        }
        if (!shieldBreaker.Q.take(clientPlayerEntity, n)) {
            shieldBreaker.C = "Hotbar busy";
            return;
        }
        shieldSwap.hit(playerEntity);
        shieldBreaker.C = "Shield break hit";
        BlacklistLog.debug("ShieldBreaker", "Hit {} through a raised shield with hotbar slot {}, shield used {} ticks, ping {} ticks", playerEntity.getId(), n + 1, playerEntity.getItemUseTime(), CombatPortSupport.roundTripTicks(clientPlayerEntity));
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
        return this.isEnabled() ? this.C : "";
    }

    @Override
    public void onEnable() {
        this.C = "Ready";
        this.D();
        BlacklistLog.info("ShieldBreaker", "Enabled; swap back {}", this.S.getValue());
    }

    @Override
    public void onDisable() {
        if (this.Q.owned()) {
            this.Q.drop(ShieldBreaker.getMc(), (Boolean)this.S.getValue());
        }
        this.D();
    }

    @Override
    public void onTick() {
        ShieldSwap shieldSwap = this.o();
        if (shieldSwap != null && shieldSwap.retry(ShieldBreaker.mc.world)) {
            this.C = "Retrying";
        }
        if (!this.Q.owned()) {
            return;
        }
        this.Q.tick(mc, (Boolean)this.S.getValue());
        if (!this.Q.owned()) {
            this.C = "Ready";
        }
    }

    private void D() {
        ShieldSwap shieldSwap = this.T();
        if (shieldSwap != null) {
            shieldSwap.clear();
        }
    }

    private ShieldSwap o() {
        if (j) {
            return F == null ? null : F.get();
        }
        if (this.o == null) {
            this.o = null;
        }
        return this.o;
    }

    private ShieldSwap T() {
        return j ? (L == null ? null : L.get()) : this.o;
    }

    public static void useStreamedSwap(Supplier<ShieldSwap> supplier, Supplier<ShieldSwap> supplier2) {
        if (!j) {
            throw new IllegalStateException("The streamed Shield Breaker host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        L = Objects.requireNonNull(supplier2);
    }

    static {
        j = ShieldBreaker.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

