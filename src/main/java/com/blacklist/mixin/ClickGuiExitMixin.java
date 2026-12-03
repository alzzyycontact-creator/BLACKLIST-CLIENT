/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.render.state.GuiRenderState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.render.GameRenderer
 *  net.minecraft.client.render.RenderTickCounter
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.gui.ClickGui;
import com.blacklist.gui.menu.MenuPopupMotion;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.render.streamproof.StreamProofRuntime;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MinecraftClient.class})
public abstract class ClickGuiExitMixin {
    @Inject(method={"setScreen"}, at={@At(value="HEAD")})
    private void blacklistFinishPopup(Screen screen, CallbackInfo callbackInfo) {
        MenuPopupMotion menuPopupMotion;
        Screen screen2 = ((MinecraftClient)(Object)this).currentScreen;
        if (screen2 != screen && (menuPopupMotion = MenuPopupState.motion(screen2)) != null) {
            menuPopupMotion.finish();
        }
    }

    @Inject(method={"setScreen"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistWorldMenu(Screen screen, CallbackInfo callbackInfo) {
        ClickGui clickGui;
        if (!(screen instanceof ClickGui) || !WorldMenu.show(clickGui = (ClickGui)screen)) {
            return;
        }
        callbackInfo.cancel();
        MinecraftClient minecraftClient = (MinecraftClient)(Object)this;
        if (minecraftClient.currentScreen != null) {
            minecraftClient.setScreen(null);
        }
    }

    @Mixin(value={GameRenderer.class})
    public static abstract class Render {
        @Shadow
        @Final
        private MinecraftClient client;
        @Shadow
        @Final
        private GuiRenderState guiState;

        @Inject(method={"render"}, at={@At(value="INVOKE", shift=At.Shift.AFTER, target="Lnet/minecraft/client/gui/render/state/GuiRenderState;clear()V")})
        private void blacklistWorldPanel(RenderTickCounter renderTickCounter, boolean bl, CallbackInfo callbackInfo) {
            WorldMenu.extractPanel(new DrawContext(this.client, StreamProofRuntime.interfaceState(this.guiState), -10000, -10000), renderTickCounter.getTickProgress(false));
        }

        @Inject(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V")})
        private void blacklistExit(RenderTickCounter renderTickCounter, boolean bl, CallbackInfo callbackInfo) {
            if (ClickGui.hasExit()) {
                ClickGui.extractClosing(new DrawContext(this.client, StreamProofRuntime.interfaceState(this.guiState), -10000, -10000), renderTickCounter.getTickProgress(false));
            }
        }
    }
}

