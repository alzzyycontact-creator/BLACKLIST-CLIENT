package com.blacklist.mixin;

import com.blacklist.gui.OfflineAccountScreen;
import com.blacklist.module.modules.player.AutoReconnect;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectReconnectMixin extends Screen {
    protected DisconnectReconnectMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void blacklist$reconnectButtons(CallbackInfo ci) {
        if (!AutoReconnect.canReconnect()) return;
        Screen screen = this;
        addDrawableChild(ButtonWidget.builder(Text.literal("Join with another name"), b ->
            client.setScreen(new OfflineAccountScreen(screen, () -> AutoReconnect.reconnect(screen))))
            .dimensions(8, Math.max(8, height - 52), 158, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reconnect"), b -> AutoReconnect.reconnect(screen))
            .dimensions(8, Math.max(30, height - 28), 158, 20).build());
    }
}
