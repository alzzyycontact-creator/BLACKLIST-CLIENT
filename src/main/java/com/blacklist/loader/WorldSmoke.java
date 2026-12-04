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
    private static int travelTicks;
    private static net.minecraft.util.math.Vec3d cameraStart;
    private static net.minecraft.util.math.Vec3d playerStart;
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
            stage = 20;
            var gui = com.blacklist.gui.ClickGui.settings(null, "Appearance");
            client.setScreen(gui);
            if (!gui.settingsWorkspaceVisible()) throw new IllegalStateException("Settings workspace not attached");
        } else if (stage == 20) {
            if (++travelTicks < 10) return;
            travelTicks = 0;
            if (!(client.currentScreen instanceof com.blacklist.gui.ClickGui gui) || !gui.settingsWorkspaceVisible())
                throw new IllegalStateException("Settings workspace disappeared");
            BlacklistLog.info("Smoke", "Settings workspace attached and rendered");
            client.setScreen(null);
            stage = 3;
            LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(true);
        } else if (stage == 3 && CustomFOV.fieldOfView(70f) == 110f) {
            stage = 4;
            LoaderWorkspace.get().getModule(Freecam.class).setEnabled(true);
        } else if (stage == 4 && CameraState.free()) {
            if (cameraStart == null) {
                cameraStart = CameraState.position(1.0f);
                playerStart = client.player.getEntityPos();
                client.options.forwardKey.setPressed(true);
            } else if (++travelTicks >= 10) {
                client.options.forwardKey.setPressed(false);
                if (cameraStart.distanceTo(CameraState.position(1.0f)) < 0.05)
                    throw new IllegalStateException("Freecam failed to move");
                var playerPos = client.player.getEntityPos();
                if (Math.hypot(playerPos.x - playerStart.x, playerPos.z - playerStart.z) > 0.4)
                    throw new IllegalStateException("Freecam unexpectedly moved the player");
                LoaderWorkspace.get().getModule(Freecam.class).setEnabled(false);
                stage = 5;
                LoaderWorkspace.get().getModule(Freelook.class).setEnabled(true);
            }
        } else if (stage == 5 && Freelook.isActiveCamera()) {
            float playerYaw = client.player.getYaw();
            float oldCameraYaw = CameraState.yaw();
            CameraState.mouse(20.0, 0.0);
            if (CameraState.yaw() == oldCameraYaw || client.player.getYaw() != playerYaw)
                throw new IllegalStateException("Freelook did not keep player rotation independent");
            LoaderWorkspace.get().getModule(Freelook.class).setEnabled(false);
            LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(false);
            stage = 99;
            BlacklistLog.info("Smoke", "World FOV, Freecam movement and Freelook rotation passed");
            client.scheduleStop();
        }
    }
}
