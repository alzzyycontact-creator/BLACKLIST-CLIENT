/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatServices
 *  com.blacklist.loader.TotemHover
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.mixin.HoverTotemScreenAccessor
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatServices;
import com.blacklist.loader.TotemHover;
import com.blacklist.loader.features.combat.s_;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.mixin.HoverTotemScreenAccessor;
import com.blacklist.render.BlacklistLog;
import net.minecraft.util.PlayerInput;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public final class su
implements TotemHover {
    public static final su J = new su();

    public void swap(MinecraftClient minecraftClient, HandledScreen<?> handledScreen, boolean bl, int n2) {
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)minecraftClient.player;
        PlayerInput playerInput = combatLocalPlayerAccessor.blacklistLastSentInput();
        if (playerInput == null || !s_.K(combatLocalPlayerAccessor.blacklistWasSprinting(), playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak())) {
            return;
        }
        ScreenHandler obj = handledScreen.getScreenHandler();
        if (!(obj == minecraftClient.player.currentScreenHandler && ((ScreenHandler)obj).canUse(minecraftClient.player) && ((ScreenHandler)obj).getCursorStack().isEmpty() && minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty())) {
            return;
        }
        Slot slot2 = ((HoverTotemScreenAccessor)handledScreen).blacklistHoveredSlot();
        Slot slot3 = su.e(obj, slot2);
        if (slot3 == null || !slot3.isEnabled() || slot3.disablesDynamicDisplay() || !slot3.canTakeItems(minecraftClient.player)) {
            return;
        }
        int n3 = n2;
        int n4 = slot3.inventory == minecraftClient.player.getInventory() ? slot3.getIndex() : -1;
        s_.a a2 = s_.I(slot3.id, slot3.getStack().isOf(Items.TOTEM_OF_UNDYING), n4, minecraftClient.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING), bl, n3, minecraftClient.player.getInventory().getStack(n3 - 1).isOf(Items.TOTEM_OF_UNDYING));
        if (a2 == null || !su.C(minecraftClient, obj, a2.D())) {
            return;
        }
        ItemStack itemStack = minecraftClient.player.getInventory().getStack(a2.D());
        if (!(itemStack.isEmpty() || slot3.canInsert(itemStack) && itemStack.getCount() <= slot3.getMaxItemCount(itemStack))) {
            return;
        }
        minecraftClient.interactionManager.clickSlot(((ScreenHandler)obj).syncId, a2.c(), a2.D(), SlotActionType.SWAP, minecraftClient.player);
        BlacklistLog.debug((String)"HoverTotem", (String)"Swapped hovered menu slot {} to {} in container {}", (Object[])new Object[]{a2.c(), a2.D() == 40 ? "offhand" : "hotbar " + (a2.D() + 1), ((ScreenHandler)obj).syncId});
    }

    private static Slot e(ScreenHandler screenHandler, Slot slot2) {
        if (slot2 == null || !slot2.getStack().isOf(Items.TOTEM_OF_UNDYING) || CombatServices.visualSlotBlocked((Slot)slot2) || slot2.id < 0 || slot2.id >= screenHandler.slots.size()) {
            return null;
        }
        Slot slot3 = screenHandler.slots.get(slot2.id);
        if (slot3 != slot2 && !CombatServices.isVisualDisplaySlot((Slot)slot2)) {
            return null;
        }
        return slot3.inventory == slot2.inventory && slot3.getIndex() == slot2.getIndex() && ItemStack.areEqual(slot3.getStack(), slot2.getStack()) ? slot3 : null;
    }

    private static boolean C(MinecraftClient minecraftClient, ScreenHandler screenHandler, int n2) {
        if (n2 == 40 || !CombatServices.visualInventory()) {
            return true;
        }
        for (Slot slot2 : screenHandler.slots) {
            if (slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() != n2) continue;
            Slot slot3 = CombatServices.visualDisplaySlot((ScreenHandler)screenHandler, (Slot)slot2);
            return slot3.id == slot2.id && !CombatServices.visualSlotBlocked((Slot)slot3) && ItemStack.areEqual(slot3.getStack(), slot2.getStack());
        }
        return false;
    }
}

