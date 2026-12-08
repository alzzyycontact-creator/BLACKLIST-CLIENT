/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.spawner;

import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public final class SpawnerFeedback {
    private SpawnerFeedback() {
    }

    public static void show(Text text, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return;
        }
        if (bl) {
            minecraftClient.inGameHud.setOverlayMessage(text, false);
        } else {
            minecraftClient.getMessageHandler().onGameMessage(text, false);
        }
    }
}

