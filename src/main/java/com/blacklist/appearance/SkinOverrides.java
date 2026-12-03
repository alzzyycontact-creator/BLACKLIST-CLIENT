/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.AssetInfo$TextureAssetInfo
 *  net.minecraft.util.AssetInfo$TextureAsset
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.entity.player.PlayerSkinType
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.appearance;

import com.blacklist.appearance.LocalAppearance;
import com.blacklist.appearance.RankTag;
import com.blacklist.module.modules.player.FakeRank;
import com.blacklist.module.modules.player.NameChanger;
import com.blacklist.module.modules.render.Mimic;
import java.util.UUID;
import net.minecraft.util.AssetInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;

public final class SkinOverrides {
    public static LocalAppearance.Entry entry(UUID uUID) {
        Mimic blacklist = Mimic.getInstance();
        if (blacklist == null || !blacklist.isOperational()) {
            return null;
        }
        return LocalAppearance.get(uUID, MinecraftClient.getInstance().getSession().getUuidOrNull());
    }

    public static SkinTextures apply(UUID uUID, SkinTextures skinTextures) {
        LocalAppearance.Entry entry = SkinOverrides.entry(uUID);
        if (entry == null) {
            return skinTextures;
        }
        return new SkinTextures((AssetInfo$TextureAsset)(entry.skin() == null ? skinTextures.comp_1626() : new AssetInfo$TextureAssetInfo(entry.skin(), entry.skin())), (AssetInfo$TextureAsset)(entry.hideCape() ? null : (entry.cape() == null ? skinTextures.comp_1627() : new AssetInfo$TextureAssetInfo(entry.cape(), entry.cape()))), (AssetInfo$TextureAsset)(entry.hideCape() ? null : (entry.cape() == null ? skinTextures.comp_1628() : new AssetInfo$TextureAssetInfo(entry.cape(), entry.cape()))), entry.skin() == null ? skinTextures.comp_1629() : (entry.slim() ? PlayerSkinType.field_41122 : PlayerSkinType.field_41123), skinTextures.comp_1630());
    }

    public static String name(UUID uUID, String string) {
        String string2 = SkinOverrides.alias(uUID);
        return string2.isEmpty() ? string : string2;
    }

    public static String alias(UUID uUID) {
        Object object;
        String string;
        NameChanger nameChanger = NameChanger.getInstance();
        String string2 = string = nameChanger == null ? "" : nameChanger.alias();
        if (!string.isEmpty() && (uUID.equals((object = MinecraftClient.getInstance()).getSession().getUuidOrNull()) || ((MinecraftClient)object).player != null && uUID.equals(((MinecraftClient)object).player.getUuid()))) {
            return string;
        }
        object = SkinOverrides.entry(uUID);
        return object == null ? "" : ((LocalAppearance.Entry)object).name();
    }

    public static RankTag rank(UUID uUID) {
        FakeRank fakeRank = FakeRank.getInstance();
        if (fakeRank == null) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!(uUID.equals(minecraftClient.getSession().getUuidOrNull()) || minecraftClient.player != null && uUID.equals(minecraftClient.player.getUuid()))) {
            return null;
        }
        return fakeRank.tag();
    }

    public static boolean namesActive() {
        Mimic blacklist = Mimic.getInstance();
        NameChanger nameChanger = NameChanger.getInstance();
        FakeRank fakeRank = FakeRank.getInstance();
        return blacklist != null && blacklist.isOperational() || nameChanger != null && nameChanger.isOperational() || fakeRank != null && fakeRank.isOperational();
    }
}

