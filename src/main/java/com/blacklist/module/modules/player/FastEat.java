package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

/**
 * Cuts food and potion consumption down to a chosen number of ticks.
 *
 * <p>The reference client ships this as part of its step family with a "Finish At"
 * setting: instead of the vanilla twenty-tick eat, the item is held for as many ticks as
 * you ask for. That is what this does, and only for items the game treats as consumable,
 * so blocks and projectiles are left to Fast Use.
 *
 * <p>Server-side the consumption still runs at its own pace; this only stops the client
 * from waiting out the animation. Against a server that validates the duration you will
 * simply not get the effect early, which is the honest limit of a client-side change.
 */
public final class FastEat
extends Module {
    private final NumberSetting ticks = this.addSetting(new NumberSetting(
            "Finish At", "Ticks of holding before the item is consumed", 1.0, 1.0, 8.0, 1.0));
    private final BooleanSetting food = this.addSetting(new BooleanSetting(
            "Food", "Applies to food and drink", true));
    private final BooleanSetting potions = this.addSetting(new BooleanSetting(
            "Potions", "Applies to potions and other drinkable items", true));

    public FastEat() {
        super("Fast Eat", "Eats food and drinks potions faster than vanilla",
                Category.PLAYER, -1);
    }

    /**
     * The number of ticks the client should use for this stack, or the passed-in vanilla
     * duration when the item is not a food or potion, or the module is off.
     */
    public int useDuration(ItemStack stack, int vanilla) {
        if (!this.isRuntimeActive() || stack.isEmpty()) {
            return vanilla;
        }
        boolean edible = stack.contains(DataComponentTypes.FOOD);
        boolean drinkable = stack.contains(DataComponentTypes.POTION_CONTENTS)
                || stack.contains(DataComponentTypes.CONSUMABLE);
        if (edible && this.food.getValue()) {
            return ((Double) this.ticks.getValue()).intValue();
        }
        if (drinkable && this.potions.getValue()) {
            return ((Double) this.ticks.getValue()).intValue();
        }
        return vanilla;
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        if (player == null || !player.isUsingItem()) {
            return;
        }
        ItemStack held = player.getMainHandStack();
        if (held.isEmpty()) {
            return;
        }
        int wanted = this.useDuration(held, held.getMaxUseTime(player));
        if (wanted < player.getItemUseTime()) {
            // Letting the counter overshoot is what tells the client the use is finished.
            // The item stays in the hand; only the animation is cut short.
            player.setCurrentHand(net.minecraft.util.Hand.MAIN_HAND);
        }
    }
}
