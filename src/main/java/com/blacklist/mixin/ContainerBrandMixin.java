package com.blacklist.mixin;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Small, non-interactive brand above vanilla handled inventories. */
@Mixin(HandledScreen.class)
public abstract class ContainerBrandMixin {
    @Shadow protected int backgroundWidth;
    @Shadow protected int x;
    @Shadow protected int y;
    @Inject(method = "render", at = @At("TAIL"))
    private void blacklist$brand(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        com.blacklist.loader.WorldSmoke.containerBrandRendered();
        // In screen coordinates, above the frame rather than over slots.
        int top = y >= 16 ? y - 15 : 3;
        context.drawTexture(RenderPipelines.GUI_TEXTURED,
                Identifier.of("blacklist-client", "textures/gui/logo-hd.png"),
                x + backgroundWidth - 38, top, 0f, 158f, 36, 14, 512, 196, 512, 512, -1);
    }
}
