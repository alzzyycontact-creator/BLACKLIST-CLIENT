package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Keeps you sprinting without holding the key, the way most movement clients do.
 *
 * <p>Vanilla already has a sprint toggle, but it is easy to break: hitting something,
 * landing a crit or letting the food bar dip all cancel it silently. This re-asserts the
 * intent every tick, which is what makes it feel different from the vanilla option.
 */
public final class ToggleSprint
extends Module {
    private final ModeSetting mode = this.addSetting(new ModeSetting(
            "Mode", "Always sprints, or only while you are moving forward",
            "Movement", "Movement", "Always"));

    public ToggleSprint() {
        super("Toggle Sprint", "Sprints without holding the key",
                Category.MOVEMENT, -1);
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            return;
        }
        if (player.isUsingItem() || player.isSneaking() || !player.isOnGround()) {
            return;
        }
        if (player.getHungerManager().getFoodLevel() <= 6) {
            return;
        }
        if (this.mode.is("Movement")) {
            var input = player.input.playerInput;
            if (!input.forward() || input.backward()) {
                return;
            }
        }
        player.setSprinting(true);
    }
}
