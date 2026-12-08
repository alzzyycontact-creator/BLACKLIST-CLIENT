/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.FoodFactory
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.EatingControl;
import com.blacklist.control.EatingSession;
import com.blacklist.loader.FoodChoice;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.function.Supplier;

public class AutoEat
extends Module {
    private final NumberSetting J = this.addSetting(new NumberSetting("Hunger", "Eat below this hunger", 14.0, 1.0, 20.0, 1.0));
    private static final boolean u = AutoEat.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FoodChoice> R;

    public AutoEat() {
        super("AutoEat", "Eats food for you when you get hungry", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame() || (double)AutoEat.mc.player.getHungerManager().getFoodLevel() >= (Double)this.J.getValue()) {
            this.onDisable();
            return;
        }
        FoodChoice foodChoice = AutoEat.f();
        if (foodChoice == null) {
            this.onDisable();
            return;
        }
        foodChoice.eat(AutoEat.mc.player);
    }

    @Override
    public void onDisable() {
        EatingControl.release(EatingSession.Owner.FOOD);
    }

    private static FoodChoice f() {
        return u ? (R == null ? null : R.get()) : com.blacklist.loader.features.gameplay.m9.L;
    }

    public static void useStreamedFood(Supplier<FoodChoice> supplier) {
        if (!u) {
            throw new IllegalStateException("The streamed AutoEat host requires its bootstrap marker");
        }
        R = Objects.requireNonNull(supplier);
    }
}

