package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.spawner.SpawnerHooks;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;

/** Client-side visual item disguise for streams and clips; never alters real inventory state or packets. */
public final class AntiInvLeak extends Module {
    private static AntiInvLeak instance;

    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Fake loadout shown locally instead of real items",
            "Classic Kit", "Classic Kit", "Totems", "Tools", "Empty"));
    private final BooleanSetting hotbar = addSetting(new BooleanSetting(
            "Hotbar", "Disguise hotbar slots on the HUD", true));
    private final BooleanSetting firstPersonHand = addSetting(new BooleanSetting(
            "First Person Hand", "Disguise the held item in first-person view", true));
    private final BooleanSetting inventoryScreen = addSetting(new BooleanSetting(
            "Inventory Screen", "Also disguise player slots inside open container screens", false));
    private final BooleanSetting hideItemName = addSetting(new BooleanSetting(
            "Hide Item Name", "Hide the held item tooltip text above the hotbar", true));
    private final BooleanSetting maskCounts = addSetting(new BooleanSetting(
            "Mask Counts", "Hide real item stack counts on disguised slots", true));

    private static final class Kits {
        static final Item[] CLASSIC = {
                Items.NETHERITE_SWORD, Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.TOTEM_OF_UNDYING,
                Items.DIAMOND_PICKAXE, Items.COOKED_BEEF, Items.WIND_CHARGE, Items.OBSIDIAN, Items.TOTEM_OF_UNDYING
        };
        static final Item[] TOOLS = {
                Items.DIAMOND_SWORD, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL,
                Items.WATER_BUCKET, Items.COBBLESTONE, Items.GOLDEN_CARROT, Items.TORCH, Items.SHIELD
        };
    }

    public AntiInvLeak() {
        super("Anti Inv Leak", "Visually replaces hotbar, hand, and inventory items locally on screen", Category.PLAYER, -1);
        instance = this;
    }

    public static AntiInvLeak getInstance() {
        return instance;
    }

    private boolean activeSafe() {
        return isOperational() && isInGame() && !SpawnerHooks.visualInventory();
    }

    static Item disguiseItem(String mode, int slotIndex) {
        int idx = Math.floorMod(slotIndex, 9);
        return switch (mode) {
            case "Empty" -> Items.AIR;
            case "Totems" -> Items.TOTEM_OF_UNDYING;
            case "Tools" -> Kits.TOOLS[idx];
            default -> Kits.CLASSIC[idx];
        };
    }

    private ItemStack disguiseFor(ItemStack original, int slotSeed) {
        if (original == null || original.isEmpty()) {
            return style.is("Totems") ? new ItemStack(Items.TOTEM_OF_UNDYING) : ItemStack.EMPTY;
        }
        Item replacement = disguiseItem(style.getValue(), slotSeed);
        if (replacement == Items.AIR) {
            return ItemStack.EMPTY;
        }
        int count = maskCounts.getValue() ? 1 : Math.min(original.getCount(), replacement.getMaxCount());
        return new ItemStack(replacement, Math.max(1, count));
    }

    public static ItemStack hotbarVisual(ItemStack original, PlayerEntity entity, int seed) {
        AntiInvLeak self = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self == null || !self.activeSafe() || !self.hotbar.getValue() || entity != client.player) {
            return original;
        }
        return self.disguiseFor(original, seed);
    }

    public static ItemStack selectedVisual(ItemStack original) {
        AntiInvLeak self = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self == null || !self.activeSafe() || !self.hotbar.getValue() || client.player == null) {
            return original;
        }
        return self.disguiseFor(original, client.player.getInventory().getSelectedSlot());
    }

    public static ItemStack heldVisual(ItemStack original) {
        AntiInvLeak self = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self == null || !self.activeSafe() || !self.firstPersonHand.getValue() || client.player == null) {
            return original;
        }
        return self.disguiseFor(original, client.player.getInventory().getSelectedSlot());
    }

    public static ItemStack heldNameVisual(ItemStack original) {
        AntiInvLeak self = instance;
        if (self == null || !self.activeSafe() || !self.hideItemName.getValue()) {
            return null;
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack inventorySlotVisual(Slot slot, ItemStack original) {
        AntiInvLeak self = instance;
        if (self == null || !self.activeSafe() || !self.inventoryScreen.getValue() || slot == null || !(slot.inventory instanceof PlayerInventory)) {
            return original;
        }
        return self.disguiseFor(original, slot.getIndex());
    }

    public static boolean masksCounts() {
        AntiInvLeak self = instance;
        return self != null && self.activeSafe() && self.maskCounts.getValue() && (self.hotbar.getValue() || self.inventoryScreen.getValue());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }
}
