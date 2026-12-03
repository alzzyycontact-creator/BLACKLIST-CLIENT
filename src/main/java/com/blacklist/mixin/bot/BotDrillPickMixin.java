/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Click
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.InventoryScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.bot;

import com.blacklist.bot.AreaMiner;
import net.minecraft.client.gui.Click;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={HandledScreen.class})
public abstract class BotDrillPickMixin {
    @Shadow
    protected Slot focusedSlot;

    @Inject(method={"mouseClicked"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$pickDrill(Click click, boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (!AreaMiner.pickingDrill() || !((Object)this instanceof InventoryScreen)) {
            return;
        }
        callbackInfoReturnable.setReturnValue(true);
        if (this.focusedSlot != null && this.focusedSlot.hasStack()) {
            AreaMiner.pickDrill(this.focusedSlot.getStack());
        }
    }
}

