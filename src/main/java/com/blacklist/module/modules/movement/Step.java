package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.StepKernel;
import com.blacklist.loader.contracts.StepContract;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

/**
 * Steps up a full block without jumping.
 *
 * <p>The reference client raises the player's own step-height attribute rather than
 * touching movement directly, and computes how much to add through its step kernel.
 * The same approach is used here: the attribute is lifted on enable and the modifier
 * is removed on disable, while the kernel works out the extra height.
 */
public final class Step
extends Module {
    private static final Identifier MODIFIER_ID =
            Identifier.of("blacklist", "step_height");

    private final StepContract kernel = new StepKernel();

    private final NumberSetting height = this.addSetting(new NumberSetting("Step Height",
            "The block height you are lifted to", 1.0, 0.5, 4.0, 0.5));

    public Step() {
        super("Step", "Steps up a full block without jumping", Category.MOVEMENT, -1);
    }

    @Override
    public void onEnable() {
        this.applyAttribute();
    }

    @Override
    public void onDisable() {
        MinecraftClient client = getMc();
        if (client.player == null) {
            return;
        }
        EntityAttributeInstance instance = client.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (instance != null) {
            instance.removeModifier(MODIFIER_ID);
        }
    }

    @Override
    public void onTick() {
        // Re-apply cheaply every tick: respawning, changing worlds and the server
        // changing attributes all drop modifiers, and the reference client re-adds it too.
        this.applyAttribute();
    }

    private void applyAttribute() {
        MinecraftClient client = getMc();
        if (client.player == null) {
            return;
        }
        EntityAttributeInstance instance = client.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (instance == null) {
            return;
        }
        // The kernel returns how much headroom is left above the given target, so a
        // request below vanilla's 0.6 leaves the attribute untouched.
        double extra = this.kernel.apply(instance.getBaseValue(), this.height.getValue());
        EntityAttributeModifier existing = instance.getModifier(MODIFIER_ID);
        if (existing != null && Math.abs(existing.value() - extra) < 1.0E-4) {
            return;
        }
        if (existing != null) {
            instance.removeModifier(MODIFIER_ID);
        }
        if (extra > 0.0) {
            instance.addTemporaryModifier(new EntityAttributeModifier(MODIFIER_ID,
                    extra, EntityAttributeModifier.Operation.ADD_VALUE));
        }
    }
}
