package com.blacklist.module.modules.bot;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * The item each bot carries, in the same idiom as the Cillops bot page.
 *
 * <p>Cillops' bot list gives every bot the item it actually fights with —
 * CrystalPvpBot an end crystal, SwordPvpBot a diamond sword, AnchorHunter a
 * respawn anchor — because a row of text names all looks the same. This maps the
 * Blacklist bots to the same kind of markers, using the item that describes what
 * the bot does rather than a decorative glyph.
 *
 * <p>Items are resolved by registry id, so a name that no longer exists in the
 * running Minecraft version yields an empty stack and the row simply falls back to
 * its text instead of crashing.
 */
public final class BotItems {
    private BotItems() {
    }

    /** Resolves {@code minecraft:<path>}, or an empty stack when it is absent. */
    public static ItemStack stack(String path) {
        Identifier id = Identifier.tryParse("minecraft:" + path);
        if (id == null || !Registries.ITEM.containsId(id)) {
            return ItemStack.EMPTY;
        }
        Item item = Registries.ITEM.get(id);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    /**
     * The handful of items worth naming directly. Everything else goes through
     * {@link #stack} with the same ids Cillops uses.
     */
    public static ItemStack crystal() {
        return stack("end_crystal");
    }

    public static ItemStack totem() {
        return stack("totem_of_undying");
    }

    public static ItemStack anchor() {
        return stack("respawn_anchor");
    }

    public static ItemStack mace() {
        return stack("mace");
    }

    public static ItemStack sword() {
        return stack("diamond_sword");
    }

    public static ItemStack netheriteSword() {
        return stack("netherite_sword");
    }

    public static ItemStack shield() {
        return stack("shield");
    }

    public static ItemStack potion() {
        return stack("splash_potion");
    }

    public static ItemStack pickaxe() {
        return stack("netherite_pickaxe");
    }

    /** A short code shown beside the bot name, e.g. {@code CPX-01}. */
    public static String tag(String code) {
        return code;
    }

    static boolean present() {
        return !crystal().isEmpty() || Items.AIR != null;
    }
}
