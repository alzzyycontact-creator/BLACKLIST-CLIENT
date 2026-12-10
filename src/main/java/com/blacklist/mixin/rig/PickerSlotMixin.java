/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.module.modules.casino.CasinoPicker;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HandledScreen.class}, priority=500)
public abstract class PickerSlotMixin {
    @Shadow
    protected Slot focusedSlot;
    @Shadow
    @Final
    protected ScreenHandler handler;

    @Inject(method={"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$pickSlot(Slot slot, int n, int n2, SlotActionType slotActionType, CallbackInfo callbackInfo) {
        if (CasinoPicker.consumeSlot(slot, this.handler)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"drawSlot"}, at={@At(value="TAIL")})
    private void blacklistRig$highlightSlot(DrawContext drawContext, Slot slot, int n, int n2, CallbackInfo callbackInfo) {
        int n3 = CasinoPicker.slotOverlay(slot, slot == this.focusedSlot, this.handler);
        if (n3 != 0) {
            drawContext.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, n3);
        }
    }
}

