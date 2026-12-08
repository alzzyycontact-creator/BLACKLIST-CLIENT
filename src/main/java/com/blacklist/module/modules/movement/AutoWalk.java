package com.blacklist.module.modules.movement;

import com.blacklist.control.CombatServices;
import com.blacklist.control.MovementControl;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

/** Adds forward input without holding or changing the user's physical key bindings. */
public final class AutoWalk extends Module {
    private static AutoWalk instance;
    private final BooleanSetting loadedOnly = addSetting(new BooleanSetting("Loaded chunks only", "Pause before walking into an unloaded chunk", true));

    public AutoWalk() {
        super("Auto Walk", "Walk forward while no screen is open; manual movement takes priority", Category.MOVEMENT, -1);
        instance = this;
    }

    static PlayerInput forwardUnlessManual(PlayerInput input) {
        if (input.forward() || input.backward() || input.left() || input.right()) return input;
        return new PlayerInput(true, false, false, false, input.jump(), input.sneak(), input.sprint());
    }

    public static PlayerInput assistInput(ClientPlayerEntity player, PlayerInput input) {
        AutoWalk self = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self == null || !self.isRuntimeActive() || player != client.player || !MovementControl.canMove()
                || client.currentScreen != null || client.isPaused() || !client.isWindowFocused()
                || CombatServices.tunnelSteering() || CombatServices.orbitInput()) return input;
        if (self.loadedOnly.getValue()) {
            double yaw = Math.toRadians(player.getYaw());
            int chunkX = (int)Math.floor((player.getX() - Math.sin(yaw) * 1.5) / 16.0);
            int chunkZ = (int)Math.floor((player.getZ() + Math.cos(yaw) * 1.5) / 16.0);
            if (client.world.getChunkManager().getWorldChunk(chunkX, chunkZ) == null) return input;
        }
        PlayerInput result = forwardUnlessManual(input);
        if (result != input) player.input.movementVector = new Vec2f(0.0f, 1.0f);
        return result;
    }

    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.VANILLA_INPUT); }
}
