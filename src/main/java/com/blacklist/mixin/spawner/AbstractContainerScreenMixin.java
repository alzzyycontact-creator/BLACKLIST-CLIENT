/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Set;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={HandledScreen.class})
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected ScreenHandler handler;
    @Shadow
    protected Slot focusedSlot;
    @Shadow
    @Final
    protected Set<Slot> cursorDragSlots;

    @ModifyVariable(method={"drawSlot"}, at={@At(value="HEAD")}, argsOnly=true)
    private Slot fakeSpawner$visualSlot(Slot slot2) {
        return SpawnerHooks.displaySlot(this.handler, slot2);
    }

    @Inject(method={"getSlotAt"}, at={@At(value="RETURN")}, cancellable=true)
    private void fakeSpawner$visualHit(double d, double d2, CallbackInfoReturnable<Slot> callbackInfoReturnable) {
        if (callbackInfoReturnable.getReturnValue() != null) {
            callbackInfoReturnable.setReturnValue((Object)SpawnerHooks.inputSlot(this.handler, (Slot)callbackInfoReturnable.getReturnValue(), this.cursorDragSlots));
        }
    }

    @WrapOperation(method={"drawSlot", "renderCursorStack"}, at={@At(value="INVOKE", target="Lnet/minecraft/item/ItemStack;copyWithCount(I)Lnet/minecraft/item/ItemStack;")})
    private ItemStack B(ItemStack itemStack, int n, Operation<ItemStack> operation) {
        return SpawnerHooks.observeDisplayCopy(itemStack, (ItemStack)operation.call(new Object[]{itemStack, n}));
    }

    @Inject(method={"drawSlots"}, at={@At(value="TAIL")})
    private void fakeSpawner$visualTooltip(DrawContext drawContext, int n, int n2, CallbackInfo callbackInfo) {
        if (this.focusedSlot != null) {
            this.focusedSlot = SpawnerHooks.displaySlot(this.handler, this.focusedSlot);
        }
    }

    @Inject(method={"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$routeVisualClick(Slot slot2, int n, int n2, SlotActionType slotActionType, CallbackInfo callbackInfo) {
        if (SpawnerHooks.cardSwapActive()) {
            callbackInfo.cancel();
            return;
        }
        if (slotActionType == SlotActionType.PICKUP && SpawnerHooks.pickupSurplus(this.handler, slot2, n2)) {
            callbackInfo.cancel();
            return;
        }
        if (SpawnerHooks.blockedSlot(slot2)) {
            SpawnerFeedback.show((Text)Text.literal((String)"This slot is reserved or awaiting real items. Free a physical slot or finish the operation first."), true);
            callbackInfo.cancel();
            return;
        }
        if (slotActionType == SlotActionType.PICKUP_ALL && SpawnerHooks.collectTouchesReservation(this.handler.getCursorStack())) {
            SpawnerFeedback.show((Text)Text.literal((String)"These backing stacks are reserved by placed spawners. Move visible stacks individually."), true);
            callbackInfo.cancel();
            return;
        }
        if (slotActionType == SlotActionType.SWAP && n2 >= 0 && n2 < 9 && SpawnerHooks.visualInventory()) {
            SpawnerHooks.swapWithVisualHotbar(this.handler, slot2, n2);
            callbackInfo.cancel();
            return;
        }
        if (slotActionType == SlotActionType.QUICK_MOVE) {
            SpawnerHooks.noteBoneQuickMove(slot2);
        }
        if (slotActionType == SlotActionType.SWAP && slot2 != null && slot2.getStack().isOf(Items.field_8606) && n2 >= 0 && n2 < 9) {
            SpawnerHooks.keepBoneSlotVisible(SpawnerHooks.actualSlot(n2));
        }
        SpawnerHooks.noteBonePlacement(this.handler, slot2);
        SpawnerHooks.pin(slot2);
    }

    @Inject(method={"removed"}, at={@At(value="HEAD")})
    private void fakeSpawner$sellClose(CallbackInfo callbackInfo) {
        SpawnerHooks.sellScreenClosed(((Screen)this).getTitle(), this.handler);
    }

    @Inject(method={"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}, at={@At(value="HEAD")})
    private void fakeSpawner$sellButton(Slot slot2, int n, int n2, SlotActionType slotActionType, CallbackInfo callbackInfo) {
        long l;
        if (slot2 != null && slotActionType == SlotActionType.PICKUP && SpawnerHooks.sellButton(slot2.getStack()) && (l = SpawnerHooks.sellValue()) > 0L) {
            SpawnerHooks.showSellFeedback(l);
        }
    }
}

