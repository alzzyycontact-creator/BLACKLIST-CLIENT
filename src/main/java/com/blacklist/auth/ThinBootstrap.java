/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.TitleScreen
 */
package com.blacklist.auth;

import com.blacklist.gui.StartupState;
import com.blacklist.gui.MainMenu;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.render.BlacklistLog;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

public final class ThinBootstrap
implements ClientModInitializer {
    private boolean smokeMenuOpened;

    static {
        // Local presentation only: logo / please-wait / enter button, no key gate.
        System.setProperty("blacklist.launch.sequence", "true");
    }

    public void onInitializeClient() {
        LoaderWorkspace.start();
        ClientTickEvents.END_CLIENT_TICK.register(this::W);
    }

    private void W(MinecraftClient minecraftClient) {
        com.blacklist.loader.WorldSmoke.tick(minecraftClient);
        // CI explicitly opens the real menu after the loading overlay, so the smoke
        // test exercises menu rendering rather than only the splash screen.
        if (!this.smokeMenuOpened && Boolean.getBoolean("blacklist.smoke.mainMenu")
                && minecraftClient.getOverlay() == null) {
            this.smokeMenuOpened = true;
            minecraftClient.setScreen(new MainMenu());
        }
        if (minecraftClient.currentScreen instanceof TitleScreen) {
            StartupState.firstSplashDone = true;
        }
    }
}
