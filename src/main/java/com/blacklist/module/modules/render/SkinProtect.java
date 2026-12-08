package com.blacklist.module.modules.render;

import com.blacklist.control.ControlServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.mojang.authlib.GameProfile;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;

/** Replaces player skins and capes locally with clean default textures to protect identities. */
public final class SkinProtect extends Module {
    private static SkinProtect instance;

    private final BooleanSetting protectOthers = addSetting(new BooleanSetting(
            "Protect Others", "Replace other players' skins with default textures", true));
    private final BooleanSetting protectSelf = addSetting(new BooleanSetting(
            "Protect Self", "Also replace your own rendered skin with a default skin", false));
    private final ModeSetting style = addSetting(new ModeSetting(
            "Skin Style", "Steve uses classic wide Steve; Varied uses deterministic default skins",
            "Varied", "Varied", "Steve"));
    private final BooleanSetting hideCapes = addSetting(new BooleanSetting(
            "Hide Capes", "Strip capes and elytra textures on protected players", true));
    private final BooleanSetting keepFriends = addSetting(new BooleanSetting(
            "Keep Friends", "Keep original skins for players on your friends list", true));

    public SkinProtect() {
        super("Skin Protect", "Replaces player skins and capes locally to hide identities", Category.VISUALS, -1);
        instance = this;
    }

    public static SkinProtect getInstance() {
        return instance;
    }

    public SkinTextures apply(UUID uuid, SkinTextures original) {
        if (!isOperational() || uuid == null || original == null) {
            return original;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        boolean isSelf = uuid.equals(client.getSession().getUuidOrNull())
                || (client.player != null && uuid.equals(client.player.getUuid()));
        if (isSelf) {
            if (!protectSelf.getValue()) return original;
        } else {
            if (!protectOthers.getValue()) return original;
            if (keepFriends.getValue() && client.getNetworkHandler() != null) {
                PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(uuid);
                MiddleClickFriend friends = ControlServices.module(MiddleClickFriend.class);
                if (entry != null && friends != null && friends.isFriend(entry.getProfile().name())) {
                    return original;
                }
            }
        }
        SkinTextures base = style.is("Steve")
                ? DefaultSkinHelper.getSteve()
                : DefaultSkinHelper.getSkinTextures(new GameProfile(uuid, "Player"));
        boolean stripCape = hideCapes.getValue();
        return new SkinTextures(
                base.body(),
                stripCape ? null : original.cape(),
                stripCape ? null : original.elytra(),
                base.model(),
                original.secure());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}
