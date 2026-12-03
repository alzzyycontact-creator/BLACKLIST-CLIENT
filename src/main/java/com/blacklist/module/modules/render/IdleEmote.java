/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.Swings;
import com.blacklist.gui.EmoteWheelScreen;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.YartHit;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.EmoteCatalog;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public final class IdleEmote
extends Module {
    private static IdleEmote J;
    public final ModeSetting emote = this.addSetting(new Emotes.SlotSetting("Emote", "Loops after you stand still for the delay and stops when you move", "Sad", IdleEmote.u()));
    public final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Seconds of standing still before the emote starts", 3.0, 1.0, 30.0, 0.5)).decimalUnit("s");
    private int U;

    public IdleEmote() {
        super("Idle Emote", "Plays an emote on loop when you stand still for a few seconds", Category.RENDER, -1);
        J = this;
    }

    public static IdleEmote getInstance() {
        return J;
    }

    private static String[] u() {
        String[] stringArray = EmoteCatalog.choices();
        return Arrays.copyOfRange(stringArray, 1, stringArray.length);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public void onEnable() {
        this.U = 0;
        BlacklistLog.debug("Idle Emote", "Ready; {} after {}s standing still", this.emote.getValue(), this.delay.getValue());
    }

    @Override
    public void onDisable() {
        this.U = 0;
        Emotes emotes = Emotes.getInstance();
        if (emotes != null) {
            emotes.stopIdle("Idle Emote turned off");
        }
    }

    @Override
    public void onTick() {
        Emotes emotes = Emotes.getInstance();
        if (emotes == null) {
            return;
        }
        emotes.tickIdlePlayback();
        ClientPlayerEntity clientPlayerEntity = IdleEmote.getMc().player;
        EmoteCatalog.Entry entry = EmoteCatalog.find((String)this.emote.getValue());
        if (entry == null || clientPlayerEntity == null || !this.isInGame() || emotes.emoting() && !emotes.idling() || !this.c(clientPlayerEntity)) {
            this.U = 0;
            return;
        }
        if (emotes.emoting()) {
            return;
        }
        if ((long)(++this.U) < Math.round((Double)this.delay.getValue() * 20.0)) {
            return;
        }
        this.U = 0;
        if (emotes.startIdle(entry)) {
            BlacklistLog.info("Idle Emote", "Started {} after {}s standing still (wheel module {})", entry.label(), this.delay.getValue(), emotes.isRuntimeActive() ? "on" : "off");
        }
    }

    private boolean c(ClientPlayerEntity clientPlayerEntity) {
        PlayerInput playerInput = clientPlayerEntity.input.playerInput;
        if (playerInput.comp_3159() || playerInput.comp_3160() || playerInput.comp_3161() || playerInput.comp_3162() || playerInput.comp_3163() || playerInput.sneak()) {
            return false;
        }
        if (IdleEmote.getMc().currentScreen instanceof EmoteWheelScreen) {
            return false;
        }
        YartHit yartHit = YartHit.getInstance();
        if (yartHit != null && yartHit.isHitting()) {
            return false;
        }
        return clientPlayerEntity.isAlive() && !clientPlayerEntity.isSpectator() && clientPlayerEntity.isOnGround() && clientPlayerEntity.hurtTime == 0 && clientPlayerEntity.getVelocity().horizontalLengthSquared() < 1.0E-4 && !Swings.swinging((LivingEntity)clientPlayerEntity) && !clientPlayerEntity.isUsingItem() && !clientPlayerEntity.hasVehicle() && !clientPlayerEntity.isGliding() && !clientPlayerEntity.isSwimming() && !clientPlayerEntity.isSleeping() && !clientPlayerEntity.getAbilities().flying;
    }

    @Override
    public String getStatus() {
        Emotes emotes = Emotes.getInstance();
        return emotes != null && emotes.idling() ? "Playing " + (String)this.emote.getValue() : (String)this.emote.getValue();
    }
}

