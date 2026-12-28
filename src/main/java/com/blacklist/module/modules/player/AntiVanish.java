package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.RenderServices;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

/**
 * Notices staff who are in the tab list but not in the world.
 *
 * <p>A vanished moderator is the most dangerous thing on a server: they can watch you
 * without ever appearing in front of you. The reference client reads this from the same
 * place the tab list does, and so does this: an entry with a profile but no entity.
 * Nothing is queried and no command is sent - the server already told us both facts.
 */
public final class AntiVanish
extends Module {
    private final BooleanSetting covered = this.addSetting(new BooleanSetting(
            "Alert On Staff", "Only report entries carrying a staff tag, not every vanished player", true));

    private final Set<UUID> gone = new HashSet<>();
    private final Set<UUID> known = new HashSet<>();

    public AntiVanish() {
        super("Anti Vanish", "Report tab-list names that are not in the world - the usual shape of a vanished moderator",
                Category.PLAYER, -1);
    }

    @Override
    public void onEnable() {
        this.gone.clear();
        this.known.clear();
    }

    @Override
    public void onDisable() {
        this.gone.clear();
        this.known.clear();
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.world == null || client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        boolean onlyStaff = (Boolean) this.covered.getValue();
        Set<UUID> listed = new HashSet<>();
        for (PlayerListEntry entry : client.getNetworkHandler().getListedPlayerListEntries()) {
            UUID id = entry.getProfile().id();
            listed.add(id);
            if (id.equals(client.player.getUuid())) {
                continue;
            }
            // In the list but with no entity in the world is the signature of vanish.
            boolean inWorld = client.world.getPlayerByUuid(id) != null;
            if (inWorld) {
                this.gone.remove(id);
                continue;
            }
            if (onlyStaff && !looksLikeStaff(entry)) {
                continue;
            }
            if (this.gone.add(id)) {
                RenderServices.findingWarning(this.getName(),
                        entry.getProfile().name() + " is listed but not in the world");
            }
        }
        this.gone.removeIf(id -> !listed.contains(id));
        this.known.retainAll(listed);
        this.known.addAll(listed);
    }

    /** A name or display name carrying a staff tag, read case-insensitively. */
    private static boolean looksLikeStaff(PlayerListEntry entry) {
        String name = entry.getProfile().name();
        String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (lower.contains("staff") || lower.contains("admin") || lower.contains("mod")
                || lower.contains("owner") || lower.contains("helper")) {
            return true;
        }
        if (entry.getDisplayName() != null) {
            String display = entry.getDisplayName().getString().toLowerCase(Locale.ROOT);
            return display.contains("staff") || display.contains("admin") || display.contains("mod")
                    || display.contains("owner") || display.contains("helper");
        }
        return false;
    }

    @Override
    public String getStatus() {
        return this.gone.size() + " vanished";
    }
}
