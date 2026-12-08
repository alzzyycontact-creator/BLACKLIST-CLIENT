/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 */
package com.blacklist.mixin.spawner;

import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value={CreativeInventoryScreen.class})
public abstract class CreativeModeInventoryScreenMixin {
    @Shadow
    private Slot deleteItemSlot;

    @WrapMethod(method={"onMouseClick"})
    private void K(Slot slot2, int n, int n2, SlotActionType slotActionType, Operation<Void> operation) {
        int n3;
        if (!SpawnerHooks.visualInventory()) {
            operation.call(new Object[]{slot2, n, n2, slotActionType});
            return;
        }
        if (SpawnerHooks.cardSwapActive()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Slot slot3 = SpawnerHooks.unwrapCreativeSlot(slot2);
        if (slot3 != null && !SpawnerHooks.isDisplaySlot(slot3) && slot3.inventory == minecraftClient.player.getInventory()) {
            for (Slot slot4 : minecraftClient.player.playerScreenHandler.slots) {
                if (slot4.inventory != slot3.inventory || slot4.getIndex() != slot3.getIndex()) continue;
                slot3 = slot4;
                break;
            }
        }
        boolean bl = false;
        int n4 = n3 = slotActionType == SlotActionType.SWAP && SpawnerHooks.isDisplaySlot(slot3) && n2 >= 0 && n2 < 9 ? SpawnerHooks.actualSlot(n2) : n2;
        if (slot2 == this.deleteItemSlot && slotActionType == SlotActionType.QUICK_MOVE) {
            for (Slot slot5 : minecraftClient.player.playerScreenHandler.slots) {
                if (SpawnerHooks.allowInput((ScreenHandler)minecraftClient.player.playerScreenHandler, slot5.id, n2, slotActionType)) continue;
                bl = true;
                break;
            }
        }
        if (slotActionType == SlotActionType.PICKUP && SpawnerHooks.pickupSurplus((ScreenHandler)minecraftClient.player.playerScreenHandler, slot3, n2)) {
            return;
        }
        if (bl || SpawnerHooks.blockedSlot(slot3) || slot3 != null && slot3.inventory == minecraftClient.player.getInventory() && !SpawnerHooks.allowInput((ScreenHandler)minecraftClient.player.playerScreenHandler, slot3.id, n3, slotActionType) || slotActionType == SlotActionType.PICKUP_ALL && SpawnerHooks.collectTouchesReservation(minecraftClient.player.playerScreenHandler.getCursorStack())) {
            BlacklistLog.debug("FakeSpawner", "Creative input blocked type={} nativeSlot={} physical={} clearReserved={}", slotActionType, slot3 == null ? -1 : slot3.id, slot3 == null ? -1 : slot3.getIndex(), bl);
            SpawnerFeedback.show((Text)Text.literal((String)"This slot is reserved or awaiting real items. Move an available stack instead."), true);
            return;
        }
        if (slotActionType == SlotActionType.SWAP && n2 >= 0 && n2 < 9 && SpawnerHooks.isDisplaySlot(slot3)) {
            SpawnerHooks.swapWithVisualHotbar((ScreenHandler)minecraftClient.player.playerScreenHandler, slot3, n2);
            return;
        }
        SpawnerHooks.pin(slot3);
        SpawnerHooks.withRevealedInventory(() -> operation.call(new Object[]{slot2, n, n2, slotActionType}));
    }
}

