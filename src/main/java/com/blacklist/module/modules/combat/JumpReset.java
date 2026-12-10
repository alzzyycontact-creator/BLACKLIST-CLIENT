package com.blacklist.module.modules.combat;

import com.blacklist.control.MovementControl;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/** Triggers a ground jump right as damage knockback arrives to reduce horizontal momentum naturally. */
public final class JumpReset extends Module {
    private static JumpReset instance;

    private final NumberSetting chance = addSetting(new NumberSetting(
            "Chance", "Probability in percent of jumping on knockback", 100.0, 10.0, 100.0, 5.0));
    private final BooleanSetting sprintOnly = addSetting(new BooleanSetting(
            "Sprint Only", "Only trigger while sprinting", false));
    private final BooleanSetting weaponOnly = addSetting(new BooleanSetting(
            "Weapon Only", "Require holding a melee weapon", false));

    private int lastTriggeredAge = -100;

    public JumpReset() {
        super("Jump Reset", "Automatically jumps on ground knockback to reduce horizontal velocity", Category.COMBAT, -1);
        instance = this;
    }

    static boolean shouldJump(int hurtTime, int maxHurtTime, boolean onGround, boolean inLiquid, boolean alreadyJumping) {
        return onGround && !inLiquid && !alreadyJumping && maxHurtTime > 0 && hurtTime >= maxHurtTime - 1;
    }

    public static PlayerInput assistInput(ClientPlayerEntity player, PlayerInput input) {
        JumpReset self = instance;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self == null || !self.isRuntimeActive() || player != client.player
                || !MovementControl.canMove() || client.currentScreen != null || !client.isWindowFocused()) {
            return input;
        }
        if (player.age - self.lastTriggeredAge < 6) return input;
        if (self.sprintOnly.getValue() && !player.isSprinting()) return input;
        if (self.weaponOnly.getValue() && !WTap.meleeWeapon(player)) return input;

        boolean liquid = player.isTouchingWater() || player.isInLava();
        if (!shouldJump(player.hurtTime, player.maxHurtTime, player.isOnGround(), liquid, input.jump())) {
            return input;
        }
        self.lastTriggeredAge = player.age;
        double pct = self.chance.getValue();
        if (pct < 100.0 && ThreadLocalRandom.current().nextDouble(100.0) >= pct) {
            return input;
        }
        return new PlayerInput(input.forward(), input.backward(), input.left(), input.right(), true, input.sneak(), input.sprint());
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }
}
