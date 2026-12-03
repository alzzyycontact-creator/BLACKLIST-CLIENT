/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.TriggerFactory
 *  net.minecraft.entity.Entity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.InteractionController;
import com.blacklist.gui.KeystrokesHud;
import com.blacklist.loader.TriggerAim;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;

public class TriggerBot
extends Module {
    private final NumberSetting R = this.addSetting(new NumberSetting("Delay", "Attack delay (ticks)", 0.0, 0.0, 10.0, 1.0));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Players Only", "Only attack players", false));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Smart Delay", "Wait for attack cooldown", true));
    private static final boolean Y = TriggerBot.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<TriggerAim> x;
    private TriggerAim O;
    private Entity d;
    private String U = "Waiting for a target";
    private long H;

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public void onDisable() {
        this.N("Waiting for a target");
        BlacklistLog.debug("TriggerBot", "Released target and queued attack", new Object[0]);
    }

    private void N(String string) {
        this.d = null;
        TriggerAim triggerAim = this.A();
        if (triggerAim != null) {
            triggerAim.clear();
        }
        InteractionController.cancel(this);
        this.V(string);
    }

    public TriggerBot() {
        super("TriggerBot", "Attacks whatever you're aiming at", Category.COMBAT, -1);
    }

    @Override
    public void onTick() {
        if (!this.V()) {
            this.N("Paused: input unavailable");
            return;
        }
        TriggerAim triggerAim = this.A();
        if (triggerAim == null) {
            this.N("Waiting for the feature to load");
            return;
        }
        Entity entity = triggerAim.target(TriggerBot.mc.player, TriggerBot.mc.world, (Boolean)this.i.getValue());
        if (entity == null) {
            this.N("Waiting for a target");
            return;
        }
        String string2 = InteractionController.rejection(entity, TriggerBot.mc.player.getEntityInteractionRange(), TriggerBot.mc.player.getRotationVector());
        if (string2 != null) {
            this.N("Waiting: " + string2);
            return;
        }
        this.d = entity;
        if (!triggerAim.ready(entity, TriggerBot.mc.world.getTime(), ((Double)this.R.getValue()).intValue())) {
            this.V("Waiting for delay");
            return;
        }
        if (((Boolean)this.t.getValue()).booleanValue() && !InteractionController.cooldownReady()) {
            this.V("Waiting for attack cooldown");
            return;
        }
        this.V("Ready");
        InteractionController.requestTracked(this, entity, TriggerBot.mc.player.getEntityInteractionRange(), (Boolean)this.t.getValue(), () -> this.V() && this.d == entity && triggerAim.valid(entity, TriggerBot.mc.player, TriggerBot.mc.world, (Boolean)this.i.getValue()), 1, () -> {
            triggerAim.completed(entity, TriggerBot.mc.world.getTime());
            KeystrokesHud.assistedAttack();
            this.V("Attacked " + entity.getName().getString());
        }, string -> this.V("Waiting: " + string));
    }

    private boolean V() {
        return this.isInGame() && InteractionController.allowed() && mc.isWindowFocused() && mc.getOverlay() == null && !TriggerBot.mc.player.isUsingItem() && !TriggerBot.mc.options.useKey.isPressed();
    }

    private TriggerAim A() {
        if (Y) {
            return x == null ? null : x.get();
        }
        if (this.O == null) {
            this.O = null;
        }
        return this.O;
    }

    public static void useStreamedAim(Supplier<TriggerAim> supplier) {
        if (!Y) {
            throw new IllegalStateException("The streamed TriggerBot host requires its bootstrap marker");
        }
        x = Objects.requireNonNull(supplier);
    }

    private void V(String string) {
        if (this.U.equals(string)) {
            return;
        }
        this.U = string;
        long l = System.nanoTime() / 1000000L;
        if (l - this.H >= 1000L) {
            this.H = l;
            BlacklistLog.debug("TriggerBot", "{}", string);
        }
    }

    @Override
    public void onEnable() {
        this.N("Waiting for a target");
        BlacklistLog.debug("TriggerBot", "Fresh body-ray trigger active; delay={}, cooldown={}, players={}", this.R.getValue(), this.t.getValue(), this.i.getValue());
    }

    @Override
    public String getStatus() {
        return this.U;
    }
}

