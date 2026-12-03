/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.hud.InGameHud
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.RenderTickCounter
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.Removals;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameHud.class})
public class RemovalsHudMixin {
    @Inject(method={"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void scoreboard(DrawContext drawContext, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
        if (Removals.removes("scoreboard")) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderPortalOverlay"}, at={@At(value="HEAD")}, cancellable=true)
    private void portal(DrawContext drawContext, float f, CallbackInfo callbackInfo) {
        if (Removals.removes("portal")) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderNauseaOverlay"}, at={@At(value="HEAD")}, cancellable=true)
    private void nausea(DrawContext drawContext, float f, CallbackInfo callbackInfo) {
        if (Removals.removes("nausea")) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderOverlay"}, at={@At(value="HEAD")}, cancellable=true)
    private void pumpkin(DrawContext drawContext, Identifier identifier, float f, CallbackInfo callbackInfo) {
        if (Removals.removes("pumpkin") && identifier.equals((Object)Identifier.ofVanilla((String)"textures/misc/pumpkinblur.png"))) {
            callbackInfo.cancel();
        }
    }
}

