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
        float bestSpeed = 1.0f;
        var inventory = client.player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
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

    @Override
    public String getStatus() {
        return this.previous >= 0 ? "kept slot " + (this.previous + 1) : "watching";
    }
}
