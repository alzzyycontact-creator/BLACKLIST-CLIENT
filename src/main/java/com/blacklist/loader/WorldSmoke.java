package com.blacklist.loader;

import com.blacklist.control.CameraState;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.render.CustomFOV;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;

/** Opt-in CI-only integration exercise in an isolated new flat world. */
public final class WorldSmoke {
    private static int stage;
    private static long started;
    private WorldSmoke() {}

    public static void begin(MinecraftClient client) {
        if (!Boolean.getBoolean("blacklist.smoke.world") || stage != 0) return;
        stage = 1;
        started = System.nanoTime();
        CreateWorldScreen.showTestWorld(client, () -> {});
    }

    public static void tick(MinecraftClient client) {
        if (stage == 0 || stage == 99) return;
        if (System.nanoTime() - started > 180_000_000_000L) throw new IllegalStateException("World smoke stage timed out: " + stage);
        if (stage == 1 && client.currentScreen instanceof CreateWorldScreen screen) {
            stage = 2;
            ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld();
        } else if (stage == 2 && client.player != null && client.world != null && client.currentScreen == null) {
            stage = 3;
            LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(true);
        } else if (stage == 3 && CustomFOV.fieldOfView(70f) == 110f) {
            stage = 4;
            LoaderWorkspace.get().getModule(Freecam.class).setEnabled(true);
        } else if (stage == 4 && CameraState.free()) {
            LoaderWorkspace.get().getModule(Freecam.class).setEnabled(false);
            stage = 5;
            LoaderWorkspace.get().getModule(Freelook.class).setEnabled(true);
        } else if (stage == 5 && Freelook.isActiveCamera()) {
            LoaderWorkspace.get().getModule(Freelook.class).setEnabled(false);
            LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(false);
            stage = 99;
            BlacklistLog.info("Smoke", "World FOV, Freecam and Freelook activated successfully");
            client.scheduleStop();
        }
    }
}
