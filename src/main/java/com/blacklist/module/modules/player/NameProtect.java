package com.blacklist.module.modules.player;

import com.blacklist.control.ControlServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.MinecraftClient;

/** Anonymizes your own and other players' usernames across chat, nametags, tab list, and HUD. */
public final class NameProtect extends Module {
    private static NameProtect instance;
    private static final String SCRAMBLE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final BooleanSetting protectSelf = addSetting(new BooleanSetting(
            "Protect Self", "Replace your own username locally", true));
    private final StringSetting selfAlias = addSetting(new StringSetting(
            "Self Alias", "Name shown in place of your username", "BlacklistUser"));
    private final BooleanSetting protectOthers = addSetting(new BooleanSetting(
            "Protect Others", "Replace other players' usernames locally", true));
    private final ModeSetting othersStyle = addSetting(new ModeSetting(
            "Others Style", "How other players' names are masked",
            "Numbered", "Numbered", "Hidden", "Scramble"));
    private final BooleanSetting keepFriends = addSetting(new BooleanSetting(
            "Keep Friends", "Do not mask players added as friends", true));

    private final Map<UUID, Integer> assignedIds = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger(1);

    public NameProtect() {
        super("Name Protect", "Hides your username and other players' names in chat, tags, and HUD", Category.PLAYER, -1);
        instance = this;
        selfAlias.visibleWhen(protectSelf::getValue);
        othersStyle.visibleWhen(protectOthers::getValue);
        keepFriends.visibleWhen(protectOthers::getValue);
    }

    public static NameProtect getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        assignedIds.clear();
        counter.set(1);
    }

    static String formatOtherAlias(String mode, UUID uuid, int number) {
        return switch (mode) {
            case "Hidden" -> "Hidden";
            case "Scramble" -> scrambleUuid(uuid);
            default -> "Player #" + number;
        };
    }

    static String scrambleUuid(UUID uuid) {
        long bits = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits();
        StringBuilder sb = new StringBuilder("BL_");
        for (int i = 0; i < 6; i++) {
            int idx = (int) Math.floorMod(bits >>> (i * 5), SCRAMBLE_ALPHABET.length());
            sb.append(SCRAMBLE_ALPHABET.charAt(idx));
        }
        return sb.toString();
    }

    public String aliasFor(UUID uuid, String rawName) {
        if (!isOperational() || uuid == null) {
            return "";
        }
        MinecraftClient client = MinecraftClient.getInstance();
        boolean isSelf = uuid.equals(client.getSession().getUuidOrNull())
                || (client.player != null && uuid.equals(client.player.getUuid()));
        if (isSelf) {
            if (!protectSelf.getValue()) return "";
            String custom = selfAlias.getValue().strip();
            return custom.isEmpty() ? "BlacklistUser" : custom;
        }
        if (!protectOthers.getValue()) {
            return "";
        }
        if (keepFriends.getValue() && rawName != null && !rawName.isEmpty()) {
            MiddleClickFriend friends = ControlServices.module(MiddleClickFriend.class);
            if (friends != null && friends.isFriend(rawName)) {
                return "";
            }
        }
        int id = assignedIds.computeIfAbsent(uuid, k -> counter.getAndIncrement());
        return formatOtherAlias(othersStyle.getValue(), uuid, id);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}
