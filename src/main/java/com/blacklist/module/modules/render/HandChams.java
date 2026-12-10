/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.HandChamsRenderer;
import com.blacklist.render.BlacklistLog;

public final class HandChams
extends Module {
    private static HandChams v;
    public final GradientChamsSettings appearance;

    public HandChams() {
        super("Hand Chams", "Puts animated gradient outlines, fill and glow on your hands and held items", Category.RENDER, -1);
        HandChams handChams = this;
        this.appearance = new GradientChamsSettings(setting -> handChams.addSetting(setting));
        v = this;
    }

    public static HandChams getInstance() {
        return v;
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("HandChams", "Echo gradient enabled for native hands and held items", new Object[0]);
    }

    @Override
    public void onDisable() {
        HandChamsRenderer.close();
        this.appearance.resetPhase();
    }

    @Override
    public void onTick() {
        HandChamsRenderer.validateContext();
    }

    public static boolean beforeHand() {
        return HandChamsRenderer.beforeHand();
    }

    public static void afterHand() {
        HandChamsRenderer.afterHand();
    }

    public static void closeHand() {
        HandChamsRenderer.close();
    }
}

