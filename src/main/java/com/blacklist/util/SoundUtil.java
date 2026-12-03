/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.sound.PositionedSoundInstance
 *  net.minecraft.client.sound.SoundInstance
 *  net.minecraft.client.sound.SoundInstance$AttenuationType
 *  net.minecraft.client.sound.SoundSystem$PlayResult
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundCategory
 */
package com.blacklist.util;

import com.blacklist.render.BlacklistLog;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;

public final class SoundUtil {
    private static final Identifier Y = Identifier.of((String)"blacklist-client", (String)"notification");
    private static boolean w;

    private SoundUtil() {
    }

    public static PositionedSoundInstance notificationSound() {
        return new PositionedSoundInstance(Y, SoundCategory.MASTER, 1.0f, 1.0f, SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.NONE, 0.0, 0.0, 0.0, true);
    }

    public static void playNotification() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null) {
            return;
        }
        if (!minecraftClient.isOnThread()) {
            minecraftClient.execute(SoundUtil::playNotification);
            return;
        }
        if (minecraftClient.options.getSoundVolume(SoundCategory.MASTER) <= 0.0f) {
            return;
        }
        try {
            SoundSystem.PlayResult playResult = minecraftClient.getSoundManager().play((SoundInstance)SoundUtil.notificationSound());
            if (!w) {
                w = true;
                BlacklistLog.info("ESP", "Notification sound uses Minecraft Master volume; playback={}", playResult);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("ESP", "Notification playback failed; alerts remain available, reload resources to retry", runtimeException);
        }
    }
}

