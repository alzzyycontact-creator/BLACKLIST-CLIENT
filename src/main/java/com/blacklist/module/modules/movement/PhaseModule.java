package com.blacklist.module.modules.movement;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.util.math.Vec3d;

/**
 * Walks through a wall you are looking at, taken from the reference client's Phase.
 *
 * <p>Its own description is the honest one: it sends the server's teleport command, so
 * it only works where the server grants that command. Nothing here tries to fake a
 * position client-side, because a client that disagrees with the server about where it
 * is gets pulled back within a tick and usually flagged.
 */
public final class PhaseModule
extends Module {
    /** The reference client's own step clamp, taken from its kernel. */
    private final com.blacklist.loader.contracts.PhaseContract kernel =
            new com.blacklist.features.kernels.PhaseKernel();
    private final NumberSetting passage = this.addSetting(new NumberSetting(
            "Max Passage", "How many blocks of wall a single press may cross", 4.0, 2.0, 8.0, 1.0));

    public PhaseModule() {
        super("Phase", "Cross the wall you are looking at using the server's own teleport command",
                Category.MOVEMENT, -1);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        Vec3d eye = client.player.getEyePos();
        Vec3d direction = client.player.getRotationVector();
        double reach = this.kernel.steps(this.passage.getValue());
        Vec3d target = null;
        // Walk outward in small steps and stop at the first place that is not inside a
        // block. That is the far side of the wall, which is where the reference sends.
        for (double step = 0.5; step <= reach; step += 0.5) {
            Vec3d point = eye.add(direction.multiply(step));
            var pos = net.minecraft.util.math.BlockPos.ofFloored(point);
            if (client.world.getBlockState(pos).isAir()
                    && client.world.getBlockState(pos.up()).isAir()) {
                target = new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                break;
            }
        }
        if (target == null) {
            return;
        }
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (handler == null) {
            return;
        }
        // The reference uses the same channel: the server's teleport command. If it is
        // not granted, nothing happens and nothing is silently faked.
        handler.sendChatCommand(String.format(java.util.Locale.ROOT,
                "tp %s %.2f %.2f %.2f", client.player.getGameProfile().name(),
                target.x, target.y, target.z));
        // One press is one passage; leaving it on would keep firing while you hold.
        this.disable();
    }
}
