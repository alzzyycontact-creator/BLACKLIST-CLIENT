package com.blacklist.module.modules.player;

import com.blacklist.gui.NotificationManager;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.EspStyle;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Records your last death location and renders a beacon marker and distance label in the world. */
public final class DeathWaypoint extends Module {
    private final BooleanSetting notifyCoords = addSetting(new BooleanSetting(
            "Notify Coordinates", "Show a HUD notification with exact coordinates on death", true));
    private final BooleanSetting showLabel = addSetting(new BooleanSetting(
            "Distance Label", "Render floating distance text above the death marker", true));
    private final EspStyle style;

    private BlockPos lastDeathPos;
    private String lastDimension = "";
    private boolean wasAlive = true;

    public DeathWaypoint() {
        super("Death Waypoint", "Marks your most recent death location with a world beacon and distance", Category.PLAYER, -1);
        this.style = new EspStyle(this::addSetting, true);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(ctx -> renderMarker());
    }

    @Override
    public boolean canActivateWhileDead() {
        return true;
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        if (client.player == null || client.world == null) {
            wasAlive = true;
            return;
        }
        boolean alive = client.player.isAlive() && client.player.getHealth() > 0.0f;
        if (wasAlive && !alive) {
            lastDeathPos = client.player.getBlockPos().toImmutable();
            lastDimension = client.world.getRegistryKey().getValue().toString();
            if (notifyCoords.getValue()) {
                NotificationManager.getInstance().push(
                        "Death Waypoint",
                        String.format(Locale.ROOT, "Saved at %d, %d, %d",
                                lastDeathPos.getX(), lastDeathPos.getY(), lastDeathPos.getZ()),
                        NotificationManager.NotifType.INFO);
            }
        }
        wasAlive = alive;
    }

    private void renderMarker() {
        if (!isOperational() || !isInGame() || lastDeathPos == null) return;
        MinecraftClient client = getMc();
        if (client.player == null || client.world == null) return;
        if (!client.world.getRegistryKey().getValue().toString().equals(lastDimension)) return;

        Vec3d center = Vec3d.ofBottomCenter(lastDeathPos);
        double dist = client.player.getEntityPos().distanceTo(center);
        int color = style.color(-43691, dist, 512.0, 0.2, 7);
        Box box = new Box(
                lastDeathPos.getX() + 0.15, lastDeathPos.getY(), lastDeathPos.getZ() + 0.15,
                lastDeathPos.getX() + 0.85, lastDeathPos.getY() + 1.8, lastDeathPos.getZ() + 0.85);
        style.box(box, "Filled", color);
        style.line(center, center.add(0.0, 12.0, 0.0), color);
        if (showLabel.getValue()) {
            style.label(center.add(0.0, 2.15, 0.0),
                    String.format(Locale.ROOT, "Death (%.0fm)", dist), color | 0xFF000000);
        }
    }

    @Override
    public String getStatus() {
        return lastDeathPos == null
                ? "No death recorded"
                : String.format(Locale.ROOT, "%d, %d, %d", lastDeathPos.getX(), lastDeathPos.getY(), lastDeathPos.getZ());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}
