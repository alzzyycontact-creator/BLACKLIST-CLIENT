/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.brightness.BrightnessFactory
 *  net.minecraft.entity.effect.StatusEffectInstance
 *  net.minecraft.entity.effect.StatusEffects
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.BrightnessEffect;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright
extends Module {
    private final ModeSetting c = this.addSetting(new ModeSetting("Mode", "Brightness method", "Gamma", "Gamma", "NightVision"));
    private static boolean f = false;
    private static Fullbright instance;
    private static final boolean W = Fullbright.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BrightnessEffect> M;
    private static Runnable t;
    private BrightnessEffect C;
    private final BrightnessEffect.Host U = new BrightnessEffect.Host(){

        @Override
        public boolean inWorld() {
            return Fullbright.this.isInGame();
        }

        @Override
        public void nightVision(boolean bl) {
            if (!Fullbright.this.isInGame()) {
                return;
            }
            if (bl) {
                Fullbright.getMc().player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            } else {
                Fullbright.getMc().player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }
    };

    public Fullbright() {
        super("Fullbright", "Makes dark places bright", Category.RENDER, -1);
        instance = this;
    }

    @Override
    public void onEnable() {
        f = true;
    }

    @Override
    public void onTick() {
        BrightnessEffect brightnessEffect;
        if (!this.isInGame()) {
            return;
        }
        brightnessEffect = W ? (M == null ? null : M.get()) : this.C;
        if (!W && brightnessEffect == null) {
            this.C = brightnessEffect = com.blacklist.loader.features.brightness.f.c();
        }
        if (brightnessEffect != null) {
            brightnessEffect.update(this.U, (String)this.c.getValue());
        }
    }

    @Override
    public void onDisable() {
        f = false;
        if (W) {
            if (t != null) {
                t.run();
            }
        } else if (this.C != null) {
            this.C.close();
            this.C = null;
        }
    }

    public static void useStreamedEffect(Supplier<BrightnessEffect> supplier, Runnable runnable) {
        if (!W) {
            throw new IllegalStateException("The streamed brightness host requires its bootstrap marker");
        }
        M = Objects.requireNonNull(supplier);
        t = Objects.requireNonNull(runnable);
    }

    /** Only the lightmap sees this value; Minecraft's saved video option remains untouched. */
    public static boolean boostLightmapGamma() {
        Fullbright self = instance;
        return self != null && self.isRuntimeActive() && self.isInGame() && self.c.is("Gamma");
    }

    public static boolean isActive() {
        return f;
    }
}

