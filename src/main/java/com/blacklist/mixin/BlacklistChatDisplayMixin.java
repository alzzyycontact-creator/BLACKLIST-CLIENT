/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.hud.ChatHudLine
 *  net.minecraft.text.StringVisitable
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package com.blacklist.mixin;

import com.blacklist.appearance.DisplayNames;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.StringVisitable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={ChatHudLine.class})
public class BlacklistChatDisplayMixin {
    @ModifyArg(method={"breakLines"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/util/ChatMessages;breakRenderedChatMessageLines(Lnet/minecraft/text/StringVisitable;ILnet/minecraft/client/font/TextRenderer;)Ljava/util/List;")}, index=0)
    private StringVisitable blacklistDisplay(StringVisitable stringVisitable) {
        return DisplayNames.display(stringVisitable);
    }
}

