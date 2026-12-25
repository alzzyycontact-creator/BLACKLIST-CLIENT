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
        // Say so, and say it first. When the client loaded but the workspace did not,
        // the log used to contain nothing at all from this mod, which left no way to
        // tell "never started" from "started and failed". One line at each stage fixes
        // that, and a failure below is now reported with its own cause rather than
        // disappearing into a half-initialised game.
        BlacklistLog.info("Bootstrap", "Blacklist {} starting", com.blacklist.platform.ClientVersion.VERSION);
        try {
            LoaderWorkspace.start();
            BlacklistLog.info("Bootstrap", "Workspace ready: {} modules", LoaderWorkspace.get() == null
                    ? 0 : LoaderWorkspace.get().getModules().size());
        }
        catch (Throwable throwable) {
            // Do not take the whole game down: report and carry on, so the menu is still
            // reachable and the log says exactly what happened.
            BlacklistLog.error("Bootstrap", "Workspace failed to start; the client will not work this session", throwable);
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::W);
    }

    private void W(MinecraftClient minecraftClient) {
        com.blacklist.loader.WorldSmoke.tick(minecraftClient);
        com.blacklist.gui.GuiReviewSmoke.tick(minecraftClient);
        com.blacklist.gui.TourSmoke.tick(minecraftClient);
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
