/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.AspectFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.AspectTransform;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.function.Supplier;

public final class StretchedRes
extends Module {
    private static final boolean p = StretchedRes.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<AspectTransform> m;
    private static StretchedRes M;
    private final NumberSetting F = this.addSetting(new NumberSetting("Stretch", "Horizontal stretch multiplier; 1 is normal, 1.33 resembles 4:3 on 16:9", 1.33, 1.0, 2.0, 0.01));

    public StretchedRes() {
        super("Stretched Res", "Stretches the game view wider but leaves the HUD alone", Category.VISUALS, -1);
        M = this;
    }

    public static float factor() {
        if (M == null || !M.isOperational()) {
            return 1.0f;
        }
        AspectTransform aspectTransform = p ? (m == null ? null : m.get()) : com.blacklist.loader.features.visuals.o.y;
        return aspectTransform == null ? 1.0f : aspectTransform.factor(((Double)StretchedRes.M.F.getValue()).floatValue());
    }

    public static void useStreamedTransform(Supplier<AspectTransform> supplier) {
        if (!p) {
            throw new IllegalStateException("The streamed Stretched Res host requires its bootstrap marker");
        }
        m = Objects.requireNonNull(supplier);
    }
}

