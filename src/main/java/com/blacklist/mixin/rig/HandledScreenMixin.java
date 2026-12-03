/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.gui.Click
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.text.Text
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.component.DataComponentTypes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Click;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={HandledScreen.class})
public class HandledScreenMixin {
    @Shadow
    protected int x;
    @Shadow
    protected int y;
    @Shadow
    protected Slot focusedSlot;
    @Shadow
    protected Set<Slot> cursorDragSlots;
    @Shadow
    protected boolean cursorDragging;
    @Shadow
    private int heldButtonType;
    private boolean N;
    private boolean y2d;

    @Shadow
    protected List<Text> getTooltipFromItem(ItemStack itemStack) {
        throw new AssertionError();
    }

    @Inject(method={"close"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$higherLowerSafeClose(CallbackInfo callbackInfo) {
        if (RigHooks.screenClose((HandledScreen)(Object)this)) {
            callbackInfo.cancel();
        }
    }

    @ModifyVariable(method={"drawSlot"}, at={@At(value="STORE")}, ordinal=0)
    private ItemStack blacklistRig$projectMappedCard(ItemStack itemStack, DrawContext drawContext, Slot slot, int n, int n2) {
        return RigHooks.inventorySlotVisual(slot, itemStack);
    }

    @Inject(method={"drawSlot"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$beginBlackjackPlayerMapRender(DrawContext drawContext, Slot slot, int n, int n2, CallbackInfo callbackInfo) {
        if (slot != null) {
            ItemStack itemStack;
            boolean bl;
            ItemStack itemStack2 = RigHooks.containerCardVisual(slot);
            if (itemStack2 != null) {
                if (!itemStack2.isEmpty()) {
                    drawContext.drawItem(itemStack2, slot.x, slot.y);
                    drawContext.drawStackOverlay(MinecraftClient.getInstance().textRenderer, itemStack2, slot.x, slot.y);
                }
                callbackInfo.cancel();
                return;
            }
            int n3 = RigHooks.protectedRodSlot();
            boolean bl2 = bl = slot.inventory instanceof PlayerInventory && n3 >= 0 && slot.getIndex() == n3;
            if (bl) {
                ItemStack itemStack3;
                boolean bl3;
                boolean bl4 = bl3 = n - this.x >= slot.x && n - this.x < slot.x + 16 && n2 - this.y >= slot.y && n2 - this.y < slot.y + 16;
                if (this.cursorDragging) {
                    if (bl3) {
                        this.y2d = true;
                    }
                } else {
                    this.y2d = false;
                }
                if ((bl3 || this.y2d) && !(itemStack3 = ((HandledScreen)(Object)this).getScreenHandler().getCursorStack()).isEmpty()) {
                    ItemStack itemStack4 = this.B(itemStack3);
                    drawContext.drawItem(itemStack4, slot.x, slot.y);
                    drawContext.drawStackOverlay(MinecraftClient.getInstance().textRenderer, itemStack4, slot.x, slot.y);
                    callbackInfo.cancel();
                    return;
                }
            }
            if ((itemStack = RigHooks.slotOverride(((HandledScreen)(Object)this).getScreenHandler(), slot)) != null) {
                if (itemStack.isEmpty()) {
                    callbackInfo.cancel();
                    return;
                }
                drawContext.drawItem(itemStack, slot.x, slot.y);
                drawContext.drawStackOverlay(MinecraftClient.getInstance().textRenderer, itemStack, slot.x, slot.y);
                callbackInfo.cancel();
            }
        }
    }

    @Inject(method={"mouseDragged"}, at={@At(value="TAIL")})
    private void blacklistRig$keepRodOutOfDragSet(Click click, double d, double d2, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        int n = RigHooks.protectedRodSlot();
        if (n < 0 || this.cursorDragSlots.isEmpty()) {
            return;
        }
        this.cursorDragSlots.removeIf(slot -> slot.inventory instanceof PlayerInventory && slot.getIndex() == n);
    }

    @Inject(method={"mouseReleased"}, at={@At(value="HEAD")})
    private void blacklistRig$phantomRodSlotDrop(Click click, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        int n = RigHooks.protectedRodSlot();
        if (n < 0) {
            return;
        }
        Slot slot = null;
        Iterator iterator = ((HandledScreen)(Object)this).getScreenHandler().slots.iterator();
        while (iterator.hasNext()) {
            Slot slot2 = (Slot)iterator.next();
            if (!(slot2.inventory instanceof PlayerInventory) || slot2.getIndex() != n) continue;
            slot = slot2;
            break;
        }
        if (slot == null) {
            return;
        }
        if (click.x() - (double)this.x >= (double)slot.x && click.x() - (double)this.x < (double)(slot.x + 16) && click.y() - (double)this.y >= (double)slot.y && click.y() - (double)this.y < (double)(slot.y + 16) && !((HandledScreen)(Object)this).getScreenHandler().getCursorStack().isEmpty()) {
            RigHooks.addRodPhantom(this.B(((HandledScreen)(Object)this).getScreenHandler().getCursorStack()));
        }
    }

    @Inject(method={"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$protectRigRodSlotClick(Slot slot, int n, int n2, SlotActionType slotActionType, CallbackInfo callbackInfo) {
        if (RigHooks.slotClick(((HandledScreen)(Object)this).getScreenHandler(), slot, slotActionType)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}, at={@At(value="HEAD")})
    private void blacklistRig$preserveArrowCloneCount(Slot slot, int n, int n2, SlotActionType slotActionType, CallbackInfo callbackInfo) {
        RigHooks.cloneSlot(((HandledScreen)(Object)this).getScreenHandler(), slot, slotActionType);
    }

    private ItemStack B(ItemStack itemStack) {
        int n;
        int n2 = this.heldButtonType == 1 ? 1 : (this.heldButtonType == 0 ? ((n = this.cursorDragSlots.size()) <= 0 ? itemStack.getCount() : Math.max(1, itemStack.getCount() / n)) : itemStack.getCount());
        return itemStack.copyWithCount(Math.max(1, Math.min(n2, itemStack.getMaxCount())));
    }

    @WrapOperation(method={"renderCursorStack"}, at={@At(value="INVOKE", target="Lnet/minecraft/screen/ScreenHandler;getCursorStack()Lnet/minecraft/item/ItemStack;")})
    private ItemStack g(ScreenHandler screenHandler, Operation<ItemStack> operation) {
        if (RigHooks.hidesCursor(screenHandler)) {
            return ItemStack.EMPTY;
        }
        return RigHooks.carriedVisual((ItemStack)operation.call(new Object[]{screenHandler}));
    }

    @WrapOperation(method={"drawMouseoverTooltip"}, at={@At(value="INVOKE", target="Lnet/minecraft/screen/ScreenHandler;getCursorStack()Lnet/minecraft/item/ItemStack;")})
    private ItemStack G(ScreenHandler screenHandler, Operation<ItemStack> operation) {
        if (RigHooks.hidesCursor(screenHandler)) {
            return ItemStack.EMPTY;
        }
        return RigHooks.carriedVisual((ItemStack)operation.call(new Object[]{screenHandler}));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"drawMouseoverTooltip"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$higherLowerSlotTooltip(DrawContext drawContext, int n, int n2, CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || this.focusedSlot == null) {
            return;
        }
        ScreenHandler screenHandler = ((HandledScreen)(Object)this).getScreenHandler();
        ItemStack itemStack = RigHooks.tooltipProjection(screenHandler, this.focusedSlot);
        if (itemStack == null) {
            return;
        }
        if (!itemStack.isEmpty() && (screenHandler.getCursorStack().isEmpty() || RigHooks.hidesCursor(screenHandler))) {
            this.N = true;
            try {
                drawContext.drawTooltip(minecraftClient.textRenderer, this.getTooltipFromItem(itemStack), itemStack.getTooltipData(), n, n2, (Identifier)itemStack.get(DataComponentTypes.TOOLTIP_STYLE));
            }
            finally {
                this.N = false;
            }
        }
        callbackInfo.cancel();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"getTooltipFromItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$spoofFiftySlotTooltip(ItemStack itemStack, CallbackInfoReturnable<List<Text>> callbackInfoReturnable) {
        if (this.N || itemStack == null || itemStack.isEmpty()) {
            return;
        }
        ItemStack itemStack2 = RigHooks.tooltipVisual(((HandledScreen)(Object)this).getScreenHandler(), this.focusedSlot, itemStack);
        if (itemStack2 == null) {
            return;
        }
        if (itemStack2.isEmpty()) {
            callbackInfoReturnable.setReturnValue(List.of());
            return;
        }
        this.N = true;
        try {
            callbackInfoReturnable.setReturnValue(this.getTooltipFromItem(itemStack2));
        }
        finally {
            this.N = false;
        }
    }
}

