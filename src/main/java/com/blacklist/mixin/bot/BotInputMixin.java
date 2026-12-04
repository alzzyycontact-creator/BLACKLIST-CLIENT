/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.input.KeyboardInput
 *  net.minecraft.client.input.Input
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.bot;

import com.blacklist.bot.AnchorHunter;
import com.blacklist.bot.AreaMiner;
import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.ElytraPilot;
import com.blacklist.world.TunnelMotion;
import com.blacklist.module.modules.combat.ElytraMace;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class})
public abstract class BotInputMixin
extends Input {
    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void blacklist$botInput(CallbackInfo callbackInfo) {
        PlayerInput playerInput = ElytraMace.steeringKeys();
        if (playerInput == null) {
            playerInput = ElytraPilot.steeringKeys();
        }
        if (playerInput == null) {
            playerInput = AnchorHunter.steeringKeys();
        }
        if (playerInput == null) {
            playerInput = AreaMiner.steeringKeys();
        }
        if (playerInput == null) {
            playerInput = AutoBuilder.steeringKeys();
        }
        if (playerInput == null) {
            return;
        }
        this.playerInput = playerInput;
        this.movementVector = TunnelMotion.vector(playerInput);
    }
}

