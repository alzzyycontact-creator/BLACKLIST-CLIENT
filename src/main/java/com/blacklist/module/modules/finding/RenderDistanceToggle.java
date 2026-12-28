package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

/**
 * Drops the render distance when the player goes deep, and puts it back afterwards.
 *
 * <p>Deep underground, the client is still queueing chunks it has no chance of showing -
 * bedrock walls block everything past a couple of blocks. Cutting the view distance there
 * costs nothing visible and gives the frame time back, which is where the gain is on a
 * weak machine. Coming back up restores the old distance, so this is never a setting the
 * player has to remember to undo.
 *
 * <p>The restore is on a short timer rather than immediate: the chunk the player is
 * standing in reloads in that window, and yanking the distance back at the same moment
 * makes the pop worse than the saving.
 */
public final class RenderDistanceToggle extends Module {
    /** Ticks to stay on the low distance after leaving the deep layer. */
    private static final int RESTORE_AFTER_TICKS = 10;

    private final NumberSetting lowDistance = this.addSetting(new NumberSetting(
            "Low Distance", "Chunks of render distance while deep", 2.0, 2.0, 32.0, 1.0));
    private final NumberSetting resetY = this.addSetting(new NumberSetting(
            "Reset Y", "Depth below which the distance is cut", -1.0, -64.0, 320.0, 1.0));

    /** Whether the current descent has already been acted on. */
    private boolean armed = true;
    private boolean restoring;
    private int timer;
    private int savedDistance = -1;

    public RenderDistanceToggle() {
        super("Render Distance Toggle", "Cuts render distance underground and restores it on the way up",
                Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        this.armed = true;
        this.restoring = false;
        this.timer = 0;
        this.savedDistance = -1;
    }

    @Override
    public void onDisable() {
        if (this.restoring) {
            this.restore();
        }
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null) {
            if (this.restoring) {
                this.restore();
            }
            return;
        }
        int y = client.player.getBlockY();
        int reset = ((Double) this.resetY.getValue()).intValue();
        if (!this.restoring && y > reset + 2) {
            // Two blocks of slack above the line: walking along it would otherwise
            // re-arm on every step and thrash the setting.
            this.armed = true;
        }
        if (this.armed && y <= reset) {
            this.armed = false;
            this.restoring = true;
            this.timer = 0;
            this.savedDistance = ((Integer) client.options.getViewDistance().getValue()).intValue();
            this.apply(client, ((Double) this.lowDistance.getValue()).intValue());
        } else if (this.restoring && ++this.timer >= RESTORE_AFTER_TICKS) {
            this.restore();
        }
    }

    private void restore() {
        MinecraftClient client = this.getMc();
        if (this.savedDistance >= 0 && client != null) {
            this.apply(client, this.savedDistance);
        }
        this.restoring = false;
    }

    private void apply(MinecraftClient client, int chunks) {
        client.options.getViewDistance().setValue(chunks);
        // The server needs told, or it keeps sending chunks the client is no longer asking
        // for and the saving never arrives.
        client.options.sendClientSettings();
    }
}
