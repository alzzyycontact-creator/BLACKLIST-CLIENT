/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.hud.ChatHudLine$Visible
 *  net.minecraft.client.gui.hud.ChatHud
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.appearance.DisplayNames;
import java.util.List;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ChatHud.class})
public abstract class BlacklistChatRefreshMixin {
    @Shadow
    private int scrolledLines;
    @Shadow
    private boolean hasUnreadNewMessages;
    @Shadow
    @Final
    private List<ChatHudLine$Visible> visibleMessages;
    @Unique
    private long k = -1L;

    @Shadow
    private void refresh() {
        throw new AssertionError();
    }

    @Shadow
    public abstract int getVisibleLineCount();

    @Inject(method={"tickRemovalQueueIfExists"}, at={@At(value="HEAD")})
    private void blacklistRefreshNames(CallbackInfo callbackInfo) {
        if (this.k == DisplayNames.generation()) {
            return;
        }
        this.k = DisplayNames.generation();
        int n = this.scrolledLines;
        boolean bl = this.hasUnreadNewMessages;
        this.refresh();
        this.scrolledLines = Math.max(0, Math.min(n, this.visibleMessages.size() - this.getVisibleLineCount()));
        this.hasUnreadNewMessages = bl;
    }
}

