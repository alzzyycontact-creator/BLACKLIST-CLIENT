/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.s2c.play.SubtitleS2CPacket
 *  net.minecraft.network.packet.s2c.play.TitleS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.bot;

import com.blacklist.bot.AnchorHunter;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class BotTitleMixin {
    @Inject(method={"onTitle"}, at={@At(value="HEAD")})
    private void blacklist$botTitle(TitleS2CPacket titleS2CPacket, CallbackInfo callbackInfo) {
        if (titleS2CPacket.comp_2281() != null) {
            AnchorHunter.serverLine(titleS2CPacket.comp_2281().getString());
        }
    }

    @Inject(method={"onSubtitle"}, at={@At(value="HEAD")})
    private void blacklist$botSubtitle(SubtitleS2CPacket subtitleS2CPacket, CallbackInfo callbackInfo) {
        if (subtitleS2CPacket.comp_2280() != null) {
            AnchorHunter.serverLine(subtitleS2CPacket.comp_2280().getString());
        }
    }
}

