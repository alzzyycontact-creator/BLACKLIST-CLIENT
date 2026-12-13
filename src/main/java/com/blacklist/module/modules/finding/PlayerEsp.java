package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.KozyEsp;
import com.blacklist.basefinding.WorldGfx;
import com.blacklist.module.Category;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Outlines other players and tells you when one arrives or leaves.
 *
 * <p>The notice is the part that is actually used. A box on a player you can already see
 * adds nothing; a line in chat the moment somebody loads in is what tells you that the
 * person who just appeared over the hill is a player and not a mob. The cooldown exists
 * because walking past a busy area would otherwise fill the chat with the same name.
 *
 * <p>Invisible players are shown by default. A player under an invisibility effect who is
 * near you is exactly the case worth knowing about, and the vanilla glow does not cover it.
 */
public final class PlayerEsp extends BaseModule {
    private final BaseSetting.Num shape = this.setting(
            new BaseSetting.Num("Shape Mode", 2.0, 0.0, 2.0, 1.0));
    private final BaseSetting.Hue colour = this.setting(
            new BaseSetting.Hue("Color", 0.73f).wheel(0.42f, 0.94f));
    private final BaseSetting.Bool distanceColour = this.setting(
            new BaseSetting.Bool("Distance Color", true));
    private final BaseSetting.Bool tracers = this.setting(
            new BaseSetting.Bool("Tracers", false));
    private final BaseSetting.Bool throughWalls = this.setting(
            new BaseSetting.Bool("Through Walls", true));
    private final BaseSetting.Bool invisible = this.setting(
            new BaseSetting.Bool("Invisible Players", true));
    private final BaseSetting.Bool notify = this.setting(new BaseSetting.Bool("Notify", true));
    private final BaseSetting.Bool notifyLeave = this.setting(
            new BaseSetting.Bool("Notify Leave", false));
    private final BaseSetting.Num cooldown = this.setting(
            new BaseSetting.Num("Cooldown", 30.0, 0.0, 300.0, 5.0));

    /** Who was loaded at the last tick, for the arrive and leave notices. */
    private final Set<UUID> present = new HashSet<>();
    private final Map<UUID, Long> lastAlert = new HashMap<>();

    public PlayerEsp() {
        super("Player ESP bf", "Outlines other players and notices when one arrives or leaves",
                Category.RENDER);
    }

    @Override
    public void onEnable() {
        this.present.clear();
        MinecraftClient client = this.getMc();
        if (client.world != null) {
            for (PlayerEntity other : client.world.getPlayers()) {
                if (other != client.player) {
                    this.present.add(other.getUuid());
                }
            }
        }
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            this.present.clear();
            return;
        }
        Set<UUID> now = new HashSet<>();
        long time = System.currentTimeMillis();
        long wait = (long) this.cooldown.intValue() * 1000L;
        for (PlayerEntity other : client.world.getPlayers()) {
            if (other == client.player) {
                continue;
            }
            UUID id = other.getUuid();
            now.add(id);
            if (!this.present.contains(id) && this.notify.value()
                    && time - this.lastAlert.getOrDefault(id, 0L) >= wait) {
                this.lastAlert.put(id, time);
                KozyEsp.info(this.getName(), other.getName().getString() + " spotted, "
                        + Math.round(Math.sqrt(other.squaredDistanceTo(client.player)))
                        + " blocks away.");
            }
        }
        if (this.notifyLeave.value()) {
            for (UUID id : this.present) {
                if (now.contains(id)) {
                    continue;
                }
                PlayerListEntry entry = client.getNetworkHandler() == null
                        ? null
                        : client.getNetworkHandler().getPlayerListEntry(id);
                KozyEsp.info(this.getName(),
                        (entry != null ? entry.getProfile().name() : "A player")
                                + " left your render distance.");
            }
        }
        this.present.clear();
        this.present.addAll(now);
        // The alert map is a session memory; capping it stops a long session growing it for
        // every name that ever walked past.
        if (this.lastAlert.size() > 512) {
            this.lastAlert.clear();
        }
    }

    /** Whether this player should be drawn at all. */
    private boolean shown(PlayerEntity other) {
        MinecraftClient client = this.getMc();
        return other != client.player
                && (!other.isInvisible() || other.isGlowing() || this.invisible.value());
    }

    /**
     * The outline colour, optionally faded from the player's own colour towards a warm red
     * as the distance closes. Distance is the thing that decides whether this matters, so
     * the colour carries it rather than a number somewhere else on screen.
     */
    private int rgbFor(PlayerEntity other) {
        MinecraftClient client = this.getMc();
        int base = this.colour.rgb();
        if (!this.distanceColour.value() || client.player == null) {
            return base;
        }
        double t = Math.min(1.0, Math.sqrt(other.squaredDistanceTo(client.player)) / 48.0);
        int r = (int) (255.0 + ((base >> 16 & 0xFF) - 255) * t);
        int g = (int) (70.0 + ((base >> 8 & 0xFF) - 70) * t);
        int b = (int) (90.0 + ((base & 0xFF) - 90) * t);
        return (r << 16) | (g << 8) | b;
    }

    /** The player's box at the current interpolated position, so it does not jitter. */
    private Box boxOf(PlayerEntity other, float delta) {
        Vec3d offset = other.getLerpedPos(delta).subtract(other.getEntityPos());
        return other.getBoundingBox().offset(offset).expand(0.05);
    }

    @Override
    public void onWorld() {
        MinecraftClient client = this.getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        float delta = client.getRenderTickCounter().getTickProgress(true);
        int mode = this.shape.intValue();
        WorldGfx.setDepthTest(!this.throughWalls.value());
        try {
            for (PlayerEntity other : client.world.getPlayers()) {
                if (!this.shown(other)) {
                    continue;
                }
                int rgb = this.rgbFor(other);
                Box box = this.boxOf(other, delta);
                WorldGfx.box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                        mode == 1 ? 0 : 0xFF000000 | rgb,
                        mode == 0 ? 0 : 0x40000000 | rgb, 1, true);
            }
        } finally {
            // The depth state is global; leaving it flipped would make every later module
            // draw through walls whether it asked to or not.
            WorldGfx.setDepthTest(false);
        }
    }

    @Override
    public void onHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = this.getMc();
        if (!this.tracers.value() || client.world == null || client.player == null) {
            return;
        }
        float delta = client.getRenderTickCounter().getTickProgress(true);
        for (PlayerEntity other : client.world.getPlayers()) {
            if (!this.shown(other)) {
                continue;
            }
            Vec3d centre = this.boxOf(other, delta).getCenter();
            KozyEsp.tracer(context, centre.x, centre.y, centre.z,
                    0xCC000000 | this.rgbFor(other));
        }
    }

    @Override
    public boolean hasHud() {
        return true;
    }
}
