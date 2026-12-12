package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/**
 * Keeps a totem of undying in the offhand, pulling replacements from the inventory.
 *
 * <p>The reference client ships this as "Inv Totem" and the useful part is the refill:
 * a totem pops, the offhand goes empty, and unless you are already looking at your
 * inventory the next hit kills you. Refilling takes one slot swap and is instant.
 *
 * <p>Only the offhand is written to, and only when it is empty or holding a spent totem,
 * so a deliberately different offhand item is never overwritten.
 */
public final class InvTotem
extends Module {
    private final BooleanSetting refill = this.addSetting(new BooleanSetting(
            "Refill", "Put a new totem in the offhand after one pops", true));
    private final BooleanSetting preferHotbar = this.addSetting(new BooleanSetting(
            "Prefer Hotbar", "Take the totem from the hotbar before the main inventory", true));
    private final NumberSetting delay = this.addSetting(new NumberSetting(
            "Delay", "Ticks to wait after a swap before trying again", 2.0, 0.0, 20.0, 1.0));
    private final BooleanSetting announce = this.addSetting(new BooleanSetting(
            "Announce", "Say in chat when the offhand is refilled", false));

    private int cooldown;

    public InvTotem() {
        super("Inv Totem", "Refills the offhand with a totem of undying",
                Category.PLAYER, -1);
    }

    @Override
    public void onEnable() {
        this.cooldown = 0;
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || client.currentScreen != null) {
            return;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        ItemStack offhand = player.getEquippedStack(EquipmentSlot.OFFHAND);
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }
        // Only step in when the offhand is empty; anything else is a choice we respect.
        if (!offhand.isEmpty() && !this.refill.getValue()) {
            return;
        }
        int source = this.findTotem(player);
        if (source < 0) {
            return;
        }
        int swapSlot = source < 9 ? source + 36 : source;
        client.interactionManager.clickSlot(player.playerScreenHandler.syncId,
                swapSlot, 40, SlotActionType.SWAP, player);
        this.cooldown = ((Double) this.delay.getValue()).intValue();
        if (this.announce.getValue()) {
            com.blacklist.render.RenderServices.findingNotify("Inv Totem",
                    "Offhand refilled", "Totem in hand");
        }
    }

    /** Inventory index of the first totem, or -1. */
    private int findTotem(ClientPlayerEntity player) {
        int from = this.preferHotbar.getValue() ? 0 : 9;
        int to = this.preferHotbar.getValue() ? 36 : 0;
        for (int slot = from; slot < player.getInventory().size(); slot++) {
            if (player.getInventory().getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
                return slot;
            }
        }
        if (this.preferHotbar.getValue()) {
            return -1;
        }
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) {
                return slot;
            }
        }
        return -1;
    }
}
