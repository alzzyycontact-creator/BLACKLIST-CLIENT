package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Swaps to the best tool for the block under the crosshair, the reference client's
 * AutoTool.
 *
 * <p>It only acts when you are already pointing at a block and already pressing attack,
 * so it never changes your hotbar while you are walking or building. The choice is made
 * from the tool's own mining speed value rather than a hard-coded table, which means
 * modded tools and new materials behave correctly without being listed.
 */
public final class AutoToolModule
extends Module {
    private final BooleanSetting onlyWhenSwinging = this.addSetting(new BooleanSetting(
            "Only While Mining", "Do not swap until attack is held", true));
    private final BooleanSetting switchBack = this.addSetting(new BooleanSetting(
            "Switch Back", "Return to the previous slot when mining stops", true));

    /** The reference client's tool preference, taken from its kernel. */
    private final com.blacklist.loader.contracts.AutoToolContract kernel =
            new com.blacklist.features.kernels.AutoToolKernel();
    private final com.blacklist.module.setting.ModeSetting mode = this.addSetting(
            new com.blacklist.module.setting.ModeSetting("Prefer",
                    "Which property wins when two tools are equally fast",
                    "Speed", "Speed", "Fortune", "Silk Touch", "Durability"));
    private int previous = -1;

    public AutoToolModule() {
        super("Auto Tool", "Hold the fastest tool for the block you are mining", Category.PLAYER, -1);
    }

    @Override
    public void onEnable() {
        this.previous = -1;
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        boolean mining = client.options.attackKey.isPressed();
        if ((Boolean) this.onlyWhenSwinging.getValue() && !mining) {
            return;
        }
        if (!(client.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        var state = client.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            return;
        }
        int best = -1;
        com.blacklist.loader.contracts.AutoToolContract.SpeedData bestData = null;
        var inventory = client.player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            var data = new com.blacklist.loader.contracts.AutoToolContract.SpeedData(
                    stack.getMiningSpeedMultiplier(state),
                    stack.isSuitableFor(state),
                    enchantmentLevel(stack, net.minecraft.enchantment.Enchantments.FORTUNE),
                    enchantmentLevel(stack, net.minecraft.enchantment.Enchantments.SILK_TOUCH),
                    stack.getMaxDamage() - stack.getDamage());
            if (bestData == null || this.kernel.better(data, bestData, (String) this.mode.getValue())) {
                bestData = data;
                best = slot;
            }
        }
        if (best < 0 || best == inventory.selectedSlot) {
            return;
        }
        if (this.previous < 0) {
            this.previous = inventory.selectedSlot;
        }
        inventory.selectedSlot = best;
    }

    /** Level of one enchantment on a stack, zero when absent. */
    private static int enchantmentLevel(ItemStack stack, net.minecraft.registry.RegistryKey<net.minecraft.enchantment.Enchantment> key) {
        var world = getMc().world;
        if (world == null) {
            return 0;
        }
        var entry = world.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.ENCHANTMENT).getOptional(key);
        return entry.map(enchantment -> net.minecraft.enchantment.EnchantmentHelper.getLevel(enchantment, stack)).orElse(0);
    }

    @Override
    public String getStatus() {
        return this.previous >= 0 ? "kept slot " + (this.previous + 1) : "watching";
    }
}
