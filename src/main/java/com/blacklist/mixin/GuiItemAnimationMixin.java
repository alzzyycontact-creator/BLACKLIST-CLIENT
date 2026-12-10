/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HandledScreen.class})
public abstract class GuiItemAnimationMixin {
    @Shadow
    protected Slot focusedSlot;
    @Unique
    private boolean I;

    @Inject(method={"drawSlot"}, at={@At(value="HEAD")})
    private void slot(DrawContext drawContext, Slot slot2, int n, int n2, CallbackInfo callbackInfo) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        boolean bl = this.I = guiAnimation != null && guiAnimation.items();
        if (!this.I) {
            return;
        }
        float f = guiAnimation.itemScale(slot2, slot2 == this.focusedSlot && slot2.isEnabled());
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().translate((float)slot2.x + 8.0f, (float)slot2.y + 8.0f);
        drawContext.getMatrices().scale(f, f);
        drawContext.getMatrices().translate((float)(-slot2.x) - 8.0f, (float)(-slot2.y) - 8.0f);
    }

    @Inject(method={"drawSlot"}, at={@At(value="RETURN")})
    private void endSlot(DrawContext drawContext, Slot slot2, int n, int n2, CallbackInfo callbackInfo) {
        if (this.I) {
            drawContext.getMatrices().popMatrix();
            this.I = false;
        }
    }
}

