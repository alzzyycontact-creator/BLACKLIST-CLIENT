/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.hud.PlayerListHud
 *  net.minecraft.client.network.PlayerListEntry
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.appearance.DisplayNames;
import com.blacklist.module.modules.player.FakePay;
import com.blacklist.module.modules.player.FakeRank;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import java.util.UUID;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={PlayerListHud.class})
public class PlayerListHudMixin {
    @ModifyExpressionValue(method={"render"}, at={@At(value="FIELD", target="Lnet/minecraft/client/gui/hud/PlayerListHud;footer:Lnet/minecraft/text/Text;")})
    private Text J(Text text) {
        return FakePay.tabMoney(text);
    }

    @Inject(method={"getPlayerName"}, at={@At(value="RETURN")}, cancellable=true)
    private void onGetPlayerName(PlayerListEntry playerListEntry, CallbackInfoReturnable<Text> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(DisplayNames.player(playerListEntry.getProfile().id(), playerListEntry.getProfile().name(), (Text)callbackInfoReturnable.getReturnValue()));
    }

    @Inject(method={"collectPlayerEntries"}, at={@At(value="RETURN")}, cancellable=true)
    private void fakeRankOrder(CallbackInfoReturnable<List<PlayerListEntry>> callbackInfoReturnable) {
        FakeRank fakeRank = FakeRank.getInstance();
        if (fakeRank == null || !fakeRank.isOperational()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        PlayerListHud playerListHud = (PlayerListHud)(Object)this;
        UUID uUID = minecraftClient.getSession().getUuidOrNull();
        UUID uUID2 = minecraftClient.player == null ? null : minecraftClient.player.getUuid();
        List<PlayerListEntry> list = callbackInfoReturnable.getReturnValue();
        List<PlayerListEntry> list2 = fakeRank.tabOrder(list, playerListEntry -> playerListEntry.getProfile().id().equals(uUID) || playerListEntry.getProfile().id().equals(uUID2), playerListEntry -> playerListHud.getPlayerName(playerListEntry).getString());
        if (list2 != list) {
            callbackInfoReturnable.setReturnValue(list2);
        }
    }
}

