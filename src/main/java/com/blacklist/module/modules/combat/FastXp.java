package com.blacklist.module.modules.combat;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.module.Category;
import net.minecraft.item.Items;

/**
 * Throws experience bottles faster than the game allows.
 *
 * <p>The vanilla use delay is a fixed number of ticks. Holding right click with bottles in
 * hand, this shortens that delay each tick the key is down, so bottles leave the hand on the
 * chosen interval instead. The delay returns to vanilla the moment the key comes up, which
 * keeps ordinary item use unaffected.
 */
public final class FastXp extends BaseModule {
    private final BaseSetting.Num interval = this.setting(
            new BaseSetting.Num("Use interval (ticks)", 2.0, 2.0, 4.0, 1.0));

    public FastXp() {
        super("Fast XP", "Throws experience bottles faster than vanilla", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (getMc().player == null || getMc().currentScreen != null) {
            return;
        }
        if (!getMc().options.useKey.isPressed()) {
            return;
        }
        boolean holding = getMc().player.getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE)
                || getMc().player.getOffHandStack().isOf(Items.EXPERIENCE_BOTTLE);
        if (!holding) {
            return;
        }
        CombatMinecraftAccessor access = (CombatMinecraftAccessor) getMc();
        int want = (int) this.interval.value();
        if (access.blacklistUseDelay() > want) {
            access.blacklistUseDelay(want);
        }
    }
}
