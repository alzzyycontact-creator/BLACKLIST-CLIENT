package com.blacklist.mixin;

import com.blacklist.gui.ChatLifecycle;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {Screen.class})
public abstract class ScreenTickMixin {
    // ChatScreen does not declare tick() in 1.21.11, so ChatScreenMixin cannot
    // @Inject it (and must not override it either: overrides collide with other
    // mods such as NoChatReports). Forward every Screen tick to chat screens
    // only, via the ChatLifecycle interface ChatScreenMixin implements.
    @Inject(method = {"tick"}, at = {@At(value = "TAIL")})
    private void blacklist$forwardChatTick(CallbackInfo ci) {
        if (this instanceof ChatLifecycle hook) {
            hook.blacklist$tickLifecycle();
        }
    }
}
