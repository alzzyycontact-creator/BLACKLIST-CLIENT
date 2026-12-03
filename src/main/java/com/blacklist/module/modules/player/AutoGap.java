/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.AppleFactory
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.EatingControl;
import com.blacklist.control.EatingSession;
import com.blacklist.loader.AppleChoice;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.function.Supplier;

public class AutoGap
extends Module {
    private final NumberSetting R = this.addSetting(new NumberSetting("Health", "Eat below this HP", 14.0, 2.0, 20.0, 1.0));
    private final BooleanSetting O = this.addSetting(new BooleanSetting("Golden Apple", "Use golden apples", true));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Enchanted", "Use enchanted golden apples", true));
    private static final boolean r = AutoGap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<AppleChoice> v;

    public AutoGap() {
        super("AutoGap", "Eats golden apples for you when your health drops", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame() || (double)AutoGap.mc.player.getHealth() > (Double)this.R.getValue()) {
            this.onDisable();
            return;
        }
        AppleChoice appleChoice = AutoGap.W();
        if (appleChoice == null) {
            this.onDisable();
            return;
        }
        appleChoice.eat(AutoGap.mc.player, this.O::getValue, this.i::getValue);
    }

    @Override
    public void onDisable() {
        EatingControl.release(EatingSession.Owner.GOLDEN_APPLE);
    }

    private static AppleChoice W() {
        return r ? (v == null ? null : v.get()) : com.blacklist.loader.features.gameplay.i.p;
    }

    public static void useStreamedApple(Supplier<AppleChoice> supplier) {
        if (!r) {
            throw new IllegalStateException("The streamed AutoGap host requires its bootstrap marker");
        }
        v = Objects.requireNonNull(supplier);
    }
}

