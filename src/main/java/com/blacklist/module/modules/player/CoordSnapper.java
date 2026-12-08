package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/** One-shot local clipboard action. Bind its module key to copy the current target. */
public final class CoordSnapper extends Module {
    public CoordSnapper() {
        super("Coord Snapper", "Copy the targeted block or entity coordinates to the clipboard", Category.PLAYER, -1);
    }

    static String coordinates(int x, int y, int z) {
        return x + ", " + y + ", " + z;
    }

    @Override public void onEnable() {
        try {
            MinecraftClient client = getMc();
            if (client == null || client.player == null || client.world == null) return;
            HitResult hit = client.crosshairTarget;
            BlockPos pos = null;
            if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) pos = block.getBlockPos();
            else if (hit instanceof EntityHitResult entity && hit.getType() == HitResult.Type.ENTITY) pos = entity.getEntity().getBlockPos();
            if (pos == null) {
                client.player.sendMessage(Text.literal("Coord Snapper: no block or entity targeted."), true);
            } else {
                String text = coordinates(pos.getX(), pos.getY(), pos.getZ());
                client.keyboard.setClipboard(text);
                client.player.sendMessage(Text.literal("Copied coordinates: " + text), true);
            }
        } finally {
            disable();
        }
    }

    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
}
