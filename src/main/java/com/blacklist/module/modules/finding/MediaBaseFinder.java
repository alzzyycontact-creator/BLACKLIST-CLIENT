package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * The reference client's MediaBaseFinderFeature, ported whole.
 *
 * <p>Servers tag their staff and media accounts in the scoreboard, and that tag is
 * visible to every client whether or not the account is in your tab list. Reading it is
 * entirely passive: nothing is looked up, nothing is sent. The module then reports which
 * tagged accounts are in the current region, so you know to be careful before you start
 * digging rather than after.
 *
 * <p>The 09- fallback is the server's own prefix convention, kept as the reference had
 * it, and only applies on a Donut server or when the brand says DonutFolia.
 */
public final class MediaBaseFinder
extends Module {
    /** First substring of the scoreboard prefix that counts as a media tag. */
    private final BooleanSetting staffToo = this.addSetting(new BooleanSetting(
            "Include Staff", "Also report accounts carrying the staff tag, not only media", true));
    private final BooleanSetting chatOnChange = this.addSetting(new BooleanSetting(
            "Announce", "Post a message when the list changes", false));
    private final NumberSetting refresh = this.addSetting(new NumberSetting(
            "Refresh Ticks", "How often the scoreboard is re-read", 9.0, 1.0, 60.0, 1.0));

    private final List<String> listed = new ArrayList<>();
    private ClientWorld world;
    private int cooldown;

    public MediaBaseFinder() {
        super("Media Base Finder", "Show media and staff tagged in the scoreboard for the current world",
                Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        this.world = null;
        this.listed.clear();
        this.cooldown = 0;
    }

    @Override
    public void onDisable() {
        this.world = null;
        this.listed.clear();
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null) {
            return;
        }
        if (client.world != this.world) {
            this.world = client.world;
            this.listed.clear();
            this.cooldown = 60;
        }
        if (client.getNetworkHandler() == null) {
            return;
        }
        if (this.cooldown-- > 0) {
            return;
        }
        this.cooldown = ((Double) this.refresh.getValue()).intValue();
        TreeSet<String> found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        boolean donut = isDonut(client);
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        for (Team team : client.world.getScoreboard().getTeams()) {
            String prefix = team.getPrefix().getString().toLowerCase(Locale.ROOT);
            boolean tagged = prefix.contains("media") || ((Boolean) this.staffToo.getValue()
                    && (prefix.contains("staff") || prefix.contains("admin") || prefix.contains("owner")));
            if (!tagged && donut && team.getName().startsWith("09-")) {
                tagged = true;
            }
            if (!tagged) {
                continue;
            }
            for (String name : team.getPlayerList()) {
                PlayerListEntry entry = handler.getPlayerListEntry(name);
                if (entry == null || client.world.getPlayerByUuid(entry.getProfile().id()) != null) {
                    found.add(name);
                }
            }
        }
        for (PlayerListEntry entry : handler.getListedPlayerListEntries()) {
            Text display = entry.getDisplayName();
            if (display == null) {
                continue;
            }
            String text = display.getString().toLowerCase(Locale.ROOT);
            if (!text.contains("media") && !((Boolean) this.staffToo.getValue() && text.contains("staff"))) {
                continue;
            }
            if (client.world.getPlayerByUuid(entry.getProfile().id()) != null) {
                found.add(entry.getProfile().name());
            }
        }
        found.remove(client.player.getGameProfile().name());
        List<String> next = List.copyOf(found);
        if (!next.equals(this.listed)) {
            this.listed.clear();
            this.listed.addAll(next);
            if ((Boolean) this.chatOnChange.getValue() && !next.isEmpty()) {
                com.blacklist.render.RenderServices.findingNotify(this.getName(), String.join(", ", next));
            }
        }
    }

    private static boolean isDonut(MinecraftClient client) {
        String brand = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getBrand();
        if (brand != null && brand.contains("DonutFolia")) {
            return true;
        }
        ServerInfo info = client.getCurrentServerEntry();
        if (info == null) {
            return false;
        }
        String address = ServerAddress.parse(info.address).getAddress().toLowerCase(Locale.ROOT);
        return address.equals("donutsmp.net") || address.endsWith(".donutsmp.net");
    }

    /** Names currently reported; read by the HUD. */
    public List<String> listed() {
        return List.copyOf(this.listed);
    }

    @Override
    public String getStatus() {
        return this.listed.size() + " listed";
    }
}
