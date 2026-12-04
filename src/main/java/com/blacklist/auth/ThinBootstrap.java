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

import com.blacklist.auth.AuthManager;
import com.blacklist.auth.AuthScreen;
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
    private boolean D;
    private boolean smokeMenuOpened;

    public void onInitializeClient() {
        LoaderWorkspace.start();
        ClientTickEvents.END_CLIENT_TICK.register(this::W);
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> AuthManager.stop());
    }

    private void W(MinecraftClient minecraftClient) {
        AuthManager.tick(minecraftClient.getSession().getUsername());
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
        if (!this.D && minecraftClient.currentScreen instanceof TitleScreen) {
            this.D = true;
            if (!AuthManager.isAuthenticated()) {
                BlacklistLog.info("Auth", "Not signed in; opening the license screen", new Object[0]);
                minecraftClient.setScreen((Screen)new AuthScreen());
                return;
            }
        }
        if (this.D && minecraftClient.currentScreen instanceof TitleScreen && !AuthManager.isAuthenticated()) {
            minecraftClient.setScreen((Screen)new AuthScreen());
            return;
        }
        if (!(AuthManager.isAuthenticated() || AuthManager.isChecking() || minecraftClient.currentScreen instanceof AuthScreen)) {
            minecraftClient.setScreen((Screen)new AuthScreen());
            BlacklistLog.warn("Auth", "Authorization unavailable; modules suspended and preferences retained", new Object[0]);
        }
    }
}

