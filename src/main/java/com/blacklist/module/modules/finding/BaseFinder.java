package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BaseSignal;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

/**
 * Scores the chunks around the player and draws the ones that look built-in.
 *
 * <p>Rewritten from scratch around {@link BaseSignal}: the old version hard-coded a
 * detection mode and a list of magic thresholds, which made it either silent or useless
 * depending on the world. This one always scores every chunk the client has loaded, then
 * lets the player set the bar to look at.
 *
 * <p>Nothing here reads from the server beyond the blocks the client already has, so it
 * is honest about its blind spots: unloaded chunks cannot be scored and hidden blocks stay
 * hidden. What it does do is order the candidates by how much they look like a base, which
 * is the part a player actually needs when flying a 500-block radius.
 */
public final class BaseFinder extends Module {
    private final NumberSetting radius = addSetting(new NumberSetting(
            "Radius", "Chunks to scan in each direction", 12.0, 2.0, 32.0, 1.0));
    private final NumberSetting threshold = addSetting(new NumberSetting(
            "Threshold", "Lowest confidence that still counts as a find, in percent",
            45.0, 10.0, 95.0, 5.0));
    private final NumberSetting limit = addSetting(new NumberSetting(
            "Max Results", "Strongest chunks kept per scan", 12.0, 1.0, 64.0, 1.0));
    private final BooleanSetting showReasons = addSetting(new BooleanSetting(
            "Show Reasons", "List what was found in each chunk, such as storage and beds", true));
    private final BooleanSetting announce = addSetting(new BooleanSetting(
            "Announce", "Print each new find to chat with its coordinates", true));
    private final NumberSetting rescan = addSetting(new NumberSetting(
            "Rescan", "Seconds between scans", 3.0, 1.0, 30.0, 1.0));
    private final EspStyle style;

    /** Chunks already printed, so a find is announced once rather than every scan. */
    private final java.util.Set<Long> announced = new java.util.HashSet<>();
    private long nextScan;

    public BaseFinder() {
        super("Base Finder", "Scores nearby chunks by storage, workstations, beds and lights",
                Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting);
        WorldRenderEvents.END_MAIN.register(context -> this.render());
    }

    private void render() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < this.nextScan) {
            return;
        }
        this.nextScan = now + (long) (this.rescan.getValue() * 1000);
        ChunkPos centre = client.player.getChunkPos();
        int cap = this.limit.getValue().intValue();
        double bar = this.threshold.getValue() / 100.0;
        int surface = client.player.getBlockY();

        // Scanned and drawn in one pass so the list on screen is always the list that was
        // just scored; keeping a stale cache would let a chunk that changed stay on screen.
        java.util.List<BaseSignal.Found> found = BaseSignal.scan(client.world, centre,
                this.radius.getValue().intValue(), cap * 3);
        int drawn = 0;
        for (BaseSignal.Found entry : found) {
            if (entry.signal().score() < bar || drawn >= cap) {
                continue;
            }
            drawn++;
            Vec3d label = entry.labelPos(surface);
            int tint = entry.signal().tint();
            if (this.showReasons.getValue()) {
                this.style.label(label, String.format(java.util.Locale.ROOT, "%.0f%% %s",
                        entry.signal().score() * 100, entry.signal().describe()), tint);
            } else {
                this.style.label(label, String.format(java.util.Locale.ROOT, "%.0f%%",
                        entry.signal().score() * 100), tint);
            }
            if (this.announce.getValue() && this.announced.add(entry.pos().toLong())) {
                this.chat(String.format(java.util.Locale.ROOT,
                        "%s at %d, %d (%s)", this.getDisplayName(),
                        entry.pos().getStartX() + 8, entry.pos().getStartZ() + 8,
                        entry.signal().describe()));
            }
        }
    }

    /**
     * A block update seen by the client, forwarded from the visibility mixin.
     *
     * <p>The old finder kept a running index of blocks the server sent so it could score a
     * chunk without holding it. Scoring now happens from the chunk itself, which is simpler
     * and cannot go stale, so the observation is dropped.
     */
    public static void observeServerUpdate(net.minecraft.client.world.ClientWorld world,
                                           net.minecraft.util.math.BlockPos pos,
                                           net.minecraft.block.BlockState state) {
        // Intentionally unused.
    }

    /** Writes a line to chat the same way the rest of the client does. */
    private void chat(String message) {
        var player = this.getMc().player;
        if (player != null) {
            player.sendMessage(net.minecraft.text.Text.literal(message), false);
        }
    }
}
