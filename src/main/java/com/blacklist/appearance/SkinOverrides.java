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
import com.blacklist.module.modules.player.NameProtect;
import com.blacklist.module.modules.render.Mimic;
import com.blacklist.module.modules.render.SkinProtect;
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
        if (entry != null) {
            return new SkinTextures((AssetInfo.TextureAsset)(entry.skin() == null ? skinTextures.body() : new AssetInfo.TextureAssetInfo(entry.skin(), entry.skin())), (AssetInfo.TextureAsset)(entry.hideCape() ? null : (entry.cape() == null ? skinTextures.cape() : new AssetInfo.TextureAssetInfo(entry.cape(), entry.cape()))), (AssetInfo.TextureAsset)(entry.hideCape() ? null : (entry.cape() == null ? skinTextures.elytra() : new AssetInfo.TextureAssetInfo(entry.cape(), entry.cape()))), entry.skin() == null ? skinTextures.model() : (entry.slim() ? PlayerSkinType.SLIM : PlayerSkinType.WIDE), skinTextures.secure());
        }
        SkinProtect skinProtect = SkinProtect.getInstance();
        return skinProtect == null ? skinTextures : skinProtect.apply(uUID, skinTextures);
    }

    public static String name(UUID uUID, String string) {
        String string2 = SkinOverrides.alias(uUID, string);
        return string2.isEmpty() ? string : string2;
    }

    public static String alias(UUID uUID) {
        return SkinOverrides.alias(uUID, null);
    }

    public static String alias(UUID uUID, String rawName) {
        Object object;
        String string;
        if (uUID == null) {
            return "";
        }
        NameProtect nameProtect = NameProtect.getInstance();
        if (nameProtect != null && nameProtect.isOperational()) {
            String masked = nameProtect.aliasFor(uUID, rawName);
            if (!masked.isEmpty()) {
                return masked;
            }
        }
        NameChanger nameChanger = NameChanger.getInstance();
        String string2 = string = nameChanger == null ? "" : nameChanger.alias();
        if (!string.isEmpty() && (uUID.equals(((MinecraftClient)(object = MinecraftClient.getInstance())).getSession().getUuidOrNull()) || ((MinecraftClient)object).player != null && uUID.equals(((MinecraftClient)object).player.getUuid()))) {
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
        NameProtect nameProtect = NameProtect.getInstance();
        FakeRank fakeRank = FakeRank.getInstance();
        return blacklist != null && blacklist.isOperational() || nameChanger != null && nameChanger.isOperational() || nameProtect != null && nameProtect.isOperational() || fakeRank != null && fakeRank.isOperational();
    }
}

