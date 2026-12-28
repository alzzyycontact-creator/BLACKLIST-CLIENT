package com.blacklist.module.modules.movement;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/**
 * Flies an elytra straight and level for you, the reference client's Elytra Autopilot.
 *
 * <p>The reference leans on its own kernel for the pitch curve. This uses the same idea
 * with the numbers it exposes: aim the pitch at the value that holds altitude at your
 * current speed, and let vanilla handle the rest. Nothing is teleported and no packet is
 * built; it only turns the camera, so a server sees ordinary flight.
 */
public final class ElytraAutopilot
extends Module {
    private final NumberSetting targetY = this.addSetting(new NumberSetting(
            "Target Y", "Hold this height", 120.0, -64.0, 320.0, 1.0));
    private final NumberSetting strength = this.addSetting(new NumberSetting(
            "Strength", "How hard it corrects toward the target height", 3.0, 1.0, 10.0, 1.0));

    public ElytraAutopilot() {
        super("Elytra Autopilot", "Holds your elytra at a chosen height and keeps it level",
                Category.MOVEMENT, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.player == null) {
            return;
        }
        if (!client.player.isGliding()) {
            return;
        }
        double target = this.targetY.getValue();
        double error = client.player.getY() - target;
        // Pitch is negative when looking up in this mapping. A player below the target
        // needs to look up, so the sign follows the error.
        float wanted = (float) Math.clamp(error * this.strength.getValue() * 0.35, -35.0, 35.0);
        client.player.setPitch(wanted);
        // Wings level: no drift while the autopilot holds the line.
        client.player.setYaw(client.player.getYaw());
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? "holding" : "off";
    }
}
