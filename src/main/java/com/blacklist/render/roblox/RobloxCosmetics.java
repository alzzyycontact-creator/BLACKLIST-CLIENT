/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.render.roblox;

import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.roblox.KorbloxLook;
import com.blacklist.render.roblox.RobloxAvatar;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class RobloxCosmetics {
    private static boolean Z;

    private RobloxCosmetics() {
    }

    public static void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState) {
        KorbloxLook korbloxLook;
        RobloxAvatar robloxAvatar = (RobloxAvatar)playerEntityRenderState;
        robloxAvatar.blacklist$roblox(0, null);
        HeadlessKorblox headlessKorblox = HeadlessKorblox.getInstance();
        if (headlessKorblox != null && !headlessKorblox.isEnabled()) {
            headlessKorblox = null;
        }
        int n = headlessKorblox == null ? 0 : headlessKorblox.head(playerLikeEntity);
        ChinaHat chinaHat = ChinaHat.getInstance();
        if (n == 0 && chinaHat != null && chinaHat.isEnabled() && chinaHat.hidesHead(playerLikeEntity.getId())) {
            n = 1;
        }
        KorbloxLook korbloxLook2 = korbloxLook = headlessKorblox == null ? null : headlessKorblox.look(playerLikeEntity);
        if (korbloxLook != null && !HeadlessKorblox.prepareLeg()) {
            korbloxLook = null;
        }
        robloxAvatar.blacklist$roblox(n, korbloxLook);
        if (n == 2) {
            RobloxCosmetics.bareHead((BipedEntityRenderState)playerEntityRenderState);
        }
    }

    public static void bareHead(BipedEntityRenderState bipedEntityRenderState) {
        bipedEntityRenderState.equippedHeadStack = ItemStack.EMPTY;
        bipedEntityRenderState.headItemRenderState.clear();
        bipedEntityRenderState.wearingSkullType = null;
        bipedEntityRenderState.wearingSkullProfile = null;
    }

    public static boolean hideParts(PlayerEntityModel playerEntityModel, boolean bl, int n, KorbloxLook korbloxLook) {
        boolean bl2;
        boolean bl3 = bl2 = bl && n != 0 && playerEntityModel.head.visible;
        if (bl2) {
            playerEntityModel.head.visible = false;
            if (!Z) {
                Z = true;
                BlacklistLog.info("Headless", "Skin model head hidden in the player render path", new Object[0]);
            }
        }
        if (korbloxLook != null) {
            if (korbloxLook.right()) {
                playerEntityModel.rightLeg.visible = false;
            }
            if (korbloxLook.left()) {
                playerEntityModel.leftLeg.visible = false;
            }
        }
        return bl2;
    }

    public static void reset(PlayerEntityRenderState playerEntityRenderState) {
        ((RobloxAvatar)playerEntityRenderState).blacklist$roblox(0, null);
    }
}

