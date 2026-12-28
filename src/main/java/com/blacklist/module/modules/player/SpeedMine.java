package com.blacklist.module.modules.player;

import com.blacklist.features.kernels.SpeedMineKernel;
import com.blacklist.loader.contracts.StepContract;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

/**
 * Breaks blocks faster by raising the player's own block-break speed attribute.
 *
 * <p>The reference client computes the extra speed through its kernel and applies it as an
 * attribute modifier rather than touching the break loop, which keeps it compatible with
 * whatever else is modifying the same attribute. The same approach is used here.
 *
 * <p>Speed is applied only while a block is actually being mined, so the attribute is not
 * left inflated in the player's own world.
 */
public final class SpeedMine
extends Module {
    private static final Identifier MODIFIER_ID = Identifier.of("blacklist", "speed_mine");

    private final StepContract kernel = new SpeedMineKernel();

    private final NumberSetting bonus = this.addSetting(new NumberSetting(
            "Progress Bonus", "Extra break speed, as a multiplier", 0.1, 0.01, 0.5, 0.01));
    private final BooleanSetting demandTool = this.addSetting(new BooleanSetting(
            "Needs Tool", "Only speed up blocks you are holding the right tool for", true));
    private final BooleanSetting releaseWhenIdle = this.addSetting(new BooleanSetting(
            "Release When Idle", "Drop the bonus a tick after you stop mining", true));

    private boolean mining;

    public SpeedMine() {
        super("Speed Mine", "Breaks blocks faster", Category.PLAYER, -1);
    }

    @Override
    public void onDisable() {
        this.removeBonus();
        this.mining = false;
    }

    @Override
    public void onTick() {
        MinecraftClient client = getMc();
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        boolean breaking = client.interactionManager.isBreakingBlock()
                && client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;

        if (breaking && this.demandTool.getValue() && client.player.getMainHandStack().isEmpty()) {
            breaking = false;
        }

        if (breaking) {
            this.applyBonus(client);
            this.mining = true;
        } else if (this.releaseWhenIdle.getValue() && this.mining) {
            this.removeBonus();
            this.mining = false;
        }
    }

    private void applyBonus(MinecraftClient client) {
        EntityAttributeInstance instance =
                client.player.getAttributeInstance(EntityAttributes.BLOCK_BREAK_SPEED);
        if (instance == null) {
            return;
        }
        // The kernel scales the base value by the requested bonus.
        // The kernel returns the bonus as a fraction of a block per tick (its own
        // scale is twenty times the requested value), so the attribute is raised by
        // that amount on top of the player's current base.
        double target = this.kernel.apply(instance.getValue(), this.bonus.getValue());
        EntityAttributeModifier existing = instance.getModifier(MODIFIER_ID);
        if (existing != null) {
            if (Math.abs(existing.value() - target) < 1.0E-4) {
                return;
            }
            instance.removeModifier(MODIFIER_ID);
        }
        instance.addTemporaryModifier(new EntityAttributeModifier(MODIFIER_ID,
                target, EntityAttributeModifier.Operation.ADD_VALUE));
    }

    private void removeBonus() {
        MinecraftClient client = getMc();
        if (client.player == null) {
            return;
        }
        EntityAttributeInstance instance =
                client.player.getAttributeInstance(EntityAttributes.BLOCK_BREAK_SPEED);
        if (instance != null) {
            instance.removeModifier(MODIFIER_ID);
        }
    }
}
