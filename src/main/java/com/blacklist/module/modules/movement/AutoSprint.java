/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.CombatServices;
import com.blacklist.control.MovementControl;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.render.BlacklistLog;
import java.util.Set;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AutoSprint
extends Module {
    private static AutoSprint w;
    private String M = "Waiting for movement";

    public AutoSprint() {
        super("Auto Sprint", "Sprints for you so you don't have to hold the key", Category.MOVEMENT, -1);
        w = this;
    }

    public static AutoSprint getInstance() {
        return w;
    }

    public static PlayerInput withSprint(PlayerInput playerInput) {
        return playerInput.comp_3165() ? playerInput : new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163(), playerInput.sneak(), true);
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        AutoSprint autoSprint = w;
        if (autoSprint == null || !autoSprint.isRuntimeActive() || clientPlayerEntity == null) {
            return playerInput;
        }
        try {
            if (clientPlayerEntity != AutoSprint.getMc().player || !MovementControl.canMove()) {
                autoSprint.M = "Movement unavailable";
                return playerInput;
            }
            if (CombatServices.tunnelSteering()) {
                autoSprint.M = "Pause: AutoTunnel is steering";
                return playerInput;
            }
            if (Aura.suppressSprint()) {
                autoSprint.M = "Pause: critical sprint release";
                return playerInput;
            }
            autoSprint.M = clientPlayerEntity.isSprinting() ? "Sprinting" : "Waiting for movement";
            return AutoSprint.withSprint(playerInput);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("AutoSprint", "Input assistance failed; disabling and keeping native input", runtimeException);
            autoSprint.disable();
            return playerInput;
        }
    }

    @Override
    public void onEnable() {
        this.M = "Waiting for movement";
        BlacklistLog.debug("AutoSprint", "Enabled: holding sprint input, native sprint eligibility", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.M = "Waiting for movement";
        BlacklistLog.debug("AutoSprint", "Disabled: sprint follows the physical key again", new Object[0]);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? this.M : "Inactive";
    }
}

