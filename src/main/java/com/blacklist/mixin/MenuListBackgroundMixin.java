/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.widget.EntryListWidget
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.gui.MainMenu;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntryListWidget.class})
public abstract class MenuListBackgroundMixin {
    @Inject(method={"drawMenuListBackground"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistListBackground(DrawContext drawContext, CallbackInfo callbackInfo) {
        if (MinecraftClient.getInstance().world != null || !MainMenu.enabled()) {
            return;
        }
        EntryListWidget entryListWidget = (EntryListWidget)(Object)this;
        Render2D.rect(drawContext, entryListWidget.getX(), entryListWidget.getY(), entryListWidget.getWidth(), entryListWidget.getHeight(), Theme.RECESS);
        callbackInfo.cancel();
    }

    @Inject(method={"drawHeaderAndFooterSeparators"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistListEdges(DrawContext drawContext, CallbackInfo callbackInfo) {
        if (MinecraftClient.getInstance().world != null || !MainMenu.enabled()) {
            return;
        }
        EntryListWidget entryListWidget = (EntryListWidget)(Object)this;
        int n = Theme.BORDER;
        Render2D.rect(drawContext, entryListWidget.getX(), entryListWidget.getY() - 1, entryListWidget.getWidth(), 1, n);
        Render2D.rect(drawContext, entryListWidget.getX(), entryListWidget.getBottom(), entryListWidget.getWidth(), 1, n);
        callbackInfo.cancel();
    }
}

