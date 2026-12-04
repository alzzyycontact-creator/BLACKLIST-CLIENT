/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.hud.PlayerListHud
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerListHud.class})
public class GuiTabTransformMixin {
    @Unique
    private boolean L;

    @Inject(method={"render"}, at={@At(value="HEAD")})
    private void start(DrawContext drawContext, int n, Scoreboard scoreboard, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        boolean bl = this.L = guiAnimation != null && guiAnimation.animateTab();
        if (this.L) {
            drawContext.getMatrices().pushMatrix();
            drawContext.getMatrices().translate(0.0f, (float)(-drawContext.getScaledWindowHeight()) * (1.0f - guiAnimation.tabProgress()));
        }
    }

    @Inject(method={"render"}, at={@At(value="RETURN")})
    private void end(DrawContext drawContext, int n, Scoreboard scoreboard, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
        if (this.L) {
            drawContext.getMatrices().popMatrix();
            this.L = false;
        }
    }
}

