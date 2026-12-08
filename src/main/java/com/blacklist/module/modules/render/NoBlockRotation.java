/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public final class NoBlockRotation
extends Module {
    private static volatile NoBlockRotation C;
    public static final long MODEL_SEED = 42L;
    private static volatile boolean h;
    private static volatile boolean i;

    public NoBlockRotation() {
        super("No Block Rotation", "Stops block textures from being randomly rotated", Category.RENDER, -1);
        ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> NoBlockRotation.y());
        C = this;
    }

    public static boolean uniformModelSeed() {
        return h;
    }

    public static boolean terrainModelSeed() {
        return i;
    }

    @Override
    public void onEnable() {
        h = true;
        NoBlockRotation.y();
        this.l();
    }

    @Override
    public void onDisable() {
        h = false;
        NoBlockRotation.y();
        this.l();
    }

    private static void y() {
        boolean bl = NoBlockRotation.uniformModelSeed();
        if (bl == i) {
            return;
        }
        i = bl;
        BlacklistLog.debug("Terrain", "No Block Rotation uniform seed {} for chunk rebuilds", bl ? "admitted" : "withdrawn");
    }

    private void l() {
        MinecraftClient minecraftClient = NoBlockRotation.getMc();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.worldRenderer == null) {
            return;
        }
        minecraftClient.worldRenderer.reload();
        BlacklistLog.debug("Terrain", "No Block Rotation: {} uniform seed; rebuilding chunk models", h ? "enabled" : "disabled");
    }
}

