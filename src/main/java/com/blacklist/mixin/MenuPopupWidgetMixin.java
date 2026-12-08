/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.widget.ClickableWidget
 *  net.minecraft.client.gui.screen.Screen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package com.blacklist.mixin;

import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPopupState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={ClickableWidget.class})
public abstract class MenuPopupWidgetMixin {
    @ModifyArgs(method={"render"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/DrawContext;scissorContains(II)Z")})
    private void K(Args args) {
        MenuPopupState menuPopupState;
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (screen instanceof MenuPopupState && (menuPopupState = (MenuPopupState)screen).blacklistDrawingMenuPopup()) {
            MenuMotion.Pose pose = MenuPopupState.drawn(screen);
            args.set(0, (Object)((int)Math.round(pose.screenX(((Integer)args.get(0)).intValue(), (double)screen.width / 2.0))));
            args.set(1, (Object)((int)Math.round(pose.screenY(((Integer)args.get(1)).intValue(), (double)screen.height / 2.0))));
        }
    }
}

