package com.blacklist.module.modules.render;

import com.blacklist.features.kernels.CustomGlintKernel;
import com.blacklist.loader.contracts.CustomGlintContract;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.item.ItemDisplayContext;

/**
 * Replaces the vanilla enchantment foil with one of twelve animated finishes.
 *
 * <p>Taken from the reference client's Custom Glint, which offers the same twelve presets
 * and the same three strength controls. Its per-pixel colour maths lives in the kernel,
 * so the module only has to say which preset is active and how strong it is.
 *
 * <p>The finish is client-side only: no packet is sent and nothing about the item
 * changes for anyone else.
 */
public final class CustomGlint
extends Module {
    /** The reference client's twelve presets, in its own order. */
    public static final String[] PRESETS = CustomGlintKernel.PRESETS;

    private final CustomGlintContract kernel = new CustomGlintKernel();

    private final ModeSetting preset = this.addSetting(new ModeSetting(
            "Style", "Which finish the foil uses", "Galaxy", PRESETS));
    private final ModeSetting finish = this.addSetting(new ModeSetting(
            "Finish", "How strongly the foil covers the item, from a hint to a full skin",
            "Living", "Overlay", "Living", "Complete"));
    private final NumberSetting visibility = this.addSetting(new NumberSetting(
            "Texture Visibility", "How much of the item's own texture shows through",
            70.0, 0.0, 100.0, 5.0));
    private final NumberSetting strength = this.addSetting(new NumberSetting(
            "Strength", "Brightness of the finish", 60.0, 0.0, 100.0, 5.0));
    private final NumberSetting scale = this.addSetting(new NumberSetting(
            "Scale", "Size of the pattern over the item", 100.0, 40.0, 200.0, 5.0));
    private final NumberSetting glow = this.addSetting(new NumberSetting(
            "Glow", "Extra light around the brightest parts", 40.0, 0.0, 100.0, 5.0));
    private final NumberSetting speed = this.addSetting(new NumberSetting(
            "Speed", "How fast the pattern moves", 100.0, 0.0, 300.0, 10.0));
    private final BooleanSetting reverse = this.addSetting(new BooleanSetting(
            "Reverse", "Move the pattern the other way", false));

    private final BooleanSetting inventory = this.addSetting(new BooleanSetting(
            "Inventory", "Apply inside inventories and containers", true));
    private final BooleanSetting heldItems = this.addSetting(new BooleanSetting(
            "Held Items", "Apply to the items in your hands", true));
    private final BooleanSetting droppedItems = this.addSetting(new BooleanSetting(
            "Dropped Items", "Apply to items lying on the ground", true));
    private final BooleanSetting itemFrames = this.addSetting(new BooleanSetting(
            "Item Frames", "Apply to framed items", true));
    private final BooleanSetting wornArmor = this.addSetting(new BooleanSetting(
            "Worn Armour", "Apply to armour someone is wearing", true));

    private static final CustomGlint instance = null;

    public CustomGlint() {
        super("Custom Glint",
                "Living item effects, from a subtle overlay to a complete animated finish",
                Category.VISUALS, -1);
    }

    /**
     * Whether the finish applies to this draw call, based on the five context switches.
     * Called from the render path for every item, so it stays a cheap switch.
     */
    public boolean applies(ItemDisplayContext context) {
        if (!this.isRuntimeActive()) {
            return false;
        }
        return switch (context) {
            case GUI -> this.inventory.getValue();
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND,
                 THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> this.heldItems.getValue();
            case GROUND -> this.droppedItems.getValue();
            case FIXED -> this.itemFrames.getValue();
            case HEAD -> this.wornArmor.getValue();
            default -> false;
        };
    }

    /** The colour of the finish at one point on the item, for the active preset. */
    public int pixel(float u, float v, double seconds) {
        double signed = this.reverse.getValue() ? -seconds : seconds;
        double rate = this.speed.getValue() / 100.0;
        CustomGlintContract.SizeData size = new CustomGlintContract.SizeData(
                (float) (this.scale.getValue() / 100.0),
                (float) (this.visibility.getValue() / 100.0),
                (float) (this.strength.getValue() / 100.0));
        return this.kernel.pixel(this.preset.getValue(), u, v, signed * rate, size.size(), size);
    }

    /**
     * How much of the finish to blend in, from the Finish setting: a hint for Overlay,
     * most of the item for Living, and effectively all of it for Complete.
     */
    public double coverage() {
        return switch (this.finish.getValue()) {
            case "Overlay" -> 0.35;
            case "Complete" -> 0.95;
            default -> 0.65;
        };
    }

    /** Glow scales the brightest pixels; returned as a multiplier the shader path applies. */
    public double glow() {
        return this.glow.getValue() / 100.0;
    }

    /**
     * Whether this particular stack should carry the finish.
     *
     * <p>Driven from the vanilla glint check, which is asked about every item in the world
     * and in every open container, so the test stays to a few field reads: held items,
     * the main inventory, and anything else the player has switched on. Items that already
     * glint are filtered out before this is called.
     */
    public boolean showsOn(net.minecraft.item.ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        var player = getMc().player;
        if (player == null) {
            return false;
        }
        if (this.heldItems.getValue()
                && (stack == player.getMainHandStack() || stack == player.getOffHandStack())) {
            return true;
        }
        if (this.inventory.getValue() && player.getInventory().contains(stack)) {
            return true;
        }
        if (this.wornArmor.getValue()) {
            for (net.minecraft.entity.EquipmentSlot slot : net.minecraft.entity.EquipmentSlot.values()) {
                if (slot.isArmorSlot() && player.getEquippedStack(slot) == stack) {
                    return true;
                }
            }
        }
        // Anything reaching here is being drawn somewhere else: a frame, the ground, or a
        // container slot. The context switches already decide those, so accept them.
        return this.droppedItems.getValue() || this.itemFrames.getValue() || this.inventory.getValue();
    }
}
