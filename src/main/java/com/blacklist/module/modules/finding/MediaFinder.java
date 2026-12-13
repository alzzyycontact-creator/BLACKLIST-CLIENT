package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Finds the people who are filming.
 *
 * <p>On a server that runs content creators, they are grouped into a team and marked in the
 * scoreboard before they are ever near you. That mark is public information the server sends
 * to every client, so reading it is not an exploit - it is just reading the tab list
 * properly. Two tells are used: the team name pattern the server assigns, and the camera
 * emoji it puts in the team decoration.
 *
 * <p>Knowing who is filming changes what a player does. A creator arriving in your area
 * means a recording, and a recording means the next few minutes are going to be looked at;
 * a player who knows that can choose not to be in it. That is the whole use of this.
 *
 * <p>The team is only asked about when the player is on the server that uses this scheme.
 * On any other server the module stays quiet rather than matching unrelated team names.
 */
public final class MediaFinder extends Module {
    /** The server whose team naming this understands. */
    private static final String SERVER = "donut";

    private final BooleanSetting notify = this.addSetting(new BooleanSetting(
            "Notify", "Write a chat line the first time a marked player loads into view", true));
    private final BooleanSetting markers = this.addSetting(new BooleanSetting(
            "Markers", "Draw a box on each marked player in the world", true));
    private final NumberSetting refresh = this.addSetting(new NumberSetting(
            "Refresh", "Ticks between scoreboard reads", 20.0, 5.0, 100.0, 5.0));
    private final NumberSetting markerColour = this.addSetting(new NumberSetting(
            "Marker Red", "Red component of the marker", 255.0, 0.0, 255.0, 5.0));

    private final EspStyle style = new EspStyle(this::addSetting);
    private final Set<String> announced = new HashSet<>();
    private List<Candidate> candidates = List.of();
    private ClientWorld lastWorld;
    private String status = "Waiting for server";
    private int tick;

    public MediaFinder() {
        super("Media Finder", "Flags content creators from the scoreboard teams the server puts them in",
                Category.RENDER, -1);
        this.style.visibility(() -> true, () -> true, () -> true, () -> false);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    /** How many marked names are on the list. */
    public int found() {
        return this.candidates.size();
    }

    /** The one-line state string. */
    public String state() {
        return this.status;
    }

    @Override
    public void onDisable() {
        this.candidates = List.of();
        this.announced.clear();
        this.lastWorld = null;
        this.status = "Waiting for server";
    }

    @Override
    public void onTick() {
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null || client.getNetworkHandler() == null) {
            this.candidates = List.of();
            this.status = "Waiting for server";
            return;
        }
        if (client.world != this.lastWorld) {
            this.lastWorld = client.world;
            this.announced.clear();
        }
        if (++this.tick % ((Double) this.refresh.getValue()).intValue() != 0) {
            return;
        }
        if (!this.onServer(client)) {
            this.candidates = List.of();
            this.status = "Not on " + SERVER;
            return;
        }
        if (client.world.getRegistryKey() != World.OVERWORLD) {
            this.candidates = List.of();
            this.status = "Overworld only";
            return;
        }
        this.scan(client);
    }

    private boolean onServer(MinecraftClient client) {
        ServerInfo server = client.getCurrentServerEntry();
        return server != null && server.address != null
                && server.address.toLowerCase(Locale.ROOT).contains(SERVER);
    }

    private void scan(MinecraftClient client) {
        Set<String> online = new HashSet<>();
        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            if (entry.getProfile() != null && entry.getProfile().name() != null) {
                online.add(entry.getProfile().name().toLowerCase(Locale.ROOT));
            }
        }
        Map<String, PlayerEntity> visible = new HashMap<>();
        for (PlayerEntity other : client.world.getPlayers()) {
            if (other != client.player) {
                visible.put(other.getName().getString().toLowerCase(Locale.ROOT), other);
            }
        }
        List<Candidate> next = new ArrayList<>();
        for (Team team : client.world.getScoreboard().getTeams()) {
            if (!marked(team)) {
                continue;
            }
            for (String member : team.getPlayerList()) {
                if (member.equalsIgnoreCase(client.player.getName().getString())) {
                    continue;
                }
                String key = member.toLowerCase(Locale.ROOT);
                next.add(new Candidate(member, online.contains(key), visible.get(key)));
            }
        }
        next.sort(Comparator.comparing(Candidate::name, String.CASE_INSENSITIVE_ORDER));
        this.candidates = List.copyOf(next);
        this.status = (this.candidates.isEmpty() ? "No marked names" : this.candidates.size() + " marked");
        if ((Boolean) this.notify.getValue()) {
            this.announce(client);
        }
    }

    /**
     * Whether a team is one of the server's creator teams.
     *
     * <p>The name prefix is the reliable half; the emoji is checked too because the server
     * has used both at different times and a client that only knows one of them misses half
     * the people it is looking for.
     */
    private static boolean marked(Team team) {
        String name = team.getName();
        String decorations = team.getPrefix().getString() + " " + team.getSuffix().getString();
        return name.startsWith("09-") || decorations.contains("\uD83D\uDCF9");
    }

    private void announce(MinecraftClient client) {
        for (Candidate candidate : this.candidates) {
            if (candidate.visible == null) {
                continue;
            }
            String key = candidate.name;
            if (!this.announced.add(key)) {
                continue;
            }
            var pos = candidate.visible.getBlockPos();
            client.player.sendMessage(Text.literal("[Media Finder] " + candidate.name
                    + " is loaded at " + pos.getX() + " " + pos.getY() + " " + pos.getZ()), false);
        }
        // The set is a session memory, not a record; cap it so a long session cannot grow it
        // without bound.
        while (this.announced.size() > 256) {
            this.announced.remove(this.announced.iterator().next());
        }
    }

    private void draw() {
        MinecraftClient client = this.getMc();
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        if (!(Boolean) this.markers.getValue() || this.candidates.isEmpty() || client.player == null) {
            return;
        }
        double red = (Double) this.markerColour.getValue() / 255.0;
        int tint = ColorUtil.alpha(0xFF000000 | ((int) (red * 255) << 16) | 0x2BD6, 0.9);
        float progress = client.getRenderTickCounter().getTickProgress(false);
        int drawn = 0;
        for (Candidate candidate : this.candidates) {
            if (candidate.visible == null || drawn >= 32) {
                continue;
            }
            Box box = EspStyle.interpolated(candidate.visible, progress).expand(0.06);
            this.style.box(box, "Filled", tint);
            drawn++;
        }
    }

    /** One marked name: whether they are in the tab list, and whether they are near enough to see. */
    private record Candidate(String name, boolean online, PlayerEntity visible) {
    }
}
