/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.Keyboard
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.WorldInput;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.modules.render.CreamyKeys;
import com.blacklist.module.modules.render.WorldMenu;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Keyboard.class})
public abstract class ClientKeyPressMixin {
    @Inject(method={"onKey"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistPress(long l, int n, KeyInput keyInput, CallbackInfo callbackInfo) {
        if (l != MinecraftClient.getInstance().getWindow().getHandle()) {
            return;
        }
        if (n == 1) {
            CreamyKeys.onPhysicalKeyPress(KeyCodes.key(keyInput));
        }
        if (n == 1 && ModuleEnvironment.keyPressed(KeyCodes.key(keyInput))) {
            callbackInfo.cancel();
            return;
        }
        if (WorldMenu.key(n, keyInput) || WorldInput.key(n, keyInput)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onChar"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistCharacter(long l, CharInput charInput, CallbackInfo callbackInfo) {
        if (l == MinecraftClient.getInstance().getWindow().getHandle() && (WorldMenu.character(charInput) || WorldInput.character(charInput))) {
            callbackInfo.cancel();
        }
    }
}

