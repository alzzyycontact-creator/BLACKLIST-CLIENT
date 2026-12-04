/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.MouseInput
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.Mouse
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.WorldInput;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.modules.render.WorldMenu;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Mouse.class})
public abstract class SpearSwapMouseMixin {
    @Inject(method={"onMouseButton"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistLungePress(long l, MouseInput mouseInput, int n, CallbackInfo callbackInfo) {
        if (l != MinecraftClient.getInstance().getWindow().getHandle()) {
            return;
        }
        if (n == 1) {
            ModuleEnvironment.mousePressed(KeyCodes.button(mouseInput));
        }
        if (WorldMenu.button(mouseInput, n) || WorldInput.button(mouseInput, n)) {
            callbackInfo.cancel();
        }
    }
}

