/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.MotionBlurFactory
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.MotionBlurPass;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;

public final class MotionBlur
extends Module {
    private static final boolean j = MotionBlur.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<MotionBlurPass> L;
    private static Supplier<MotionBlurPass> M;
    private static MotionBlur P;
    public final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Smooth follows camera turns; Classic blends recent frames", "Smooth", "Smooth", "Classic"));
    public final NumberSetting strength = this.addSetting(new NumberSetting("Strength", "Shutter length; higher leaves longer streaks", 0.5, 0.1, 1.0, 0.05));
    public final ModeSetting quality = this.addSetting(new ModeSetting("Quality", "Samples along each streak", "Medium", "Low", "Medium", "High"));
    public final NumberSetting maxLength = this.addSetting(new NumberSetting("Max Length", "Longest streak as a percent of the screen", 12.0, 2.0, 25.0, 1.0));
    private final MotionBlurPass p = j ? null : new com.blacklist.loader.features.render.r4();

    public MotionBlur() {
        super("Motion Blur", "Adds motion blur when your camera moves", Category.RENDER, -1);
        P = this;
        this.quality.visibleWhen(() -> ((String)this.mode.getValue()).equals("Smooth"));
        this.maxLength.visibleWhen(() -> ((String)this.mode.getValue()).equals("Smooth"));
    }

    public static MotionBlur getInstance() {
        return P;
    }

    public boolean blurAdmitted() {
        return this.isRuntimeActive();
    }

    public static void renderFrame() {
        MotionBlur motionBlur = P;
        if (MinecraftClient.getInstance().world == null || motionBlur == null || !motionBlur.blurAdmitted()) {
            MotionBlurPass motionBlurPass;
            MotionBlurPass motionBlurPass2 = motionBlurPass = motionBlur == null ? null : motionBlur.M();
            if (motionBlurPass != null) {
                motionBlurPass.invalidate();
            }
            return;
        }
        MotionBlurPass motionBlurPass = motionBlur.y();
        if (motionBlurPass != null) {
            motionBlurPass.render((String)motionBlur.mode.getValue(), ((Double)motionBlur.strength.getValue()).floatValue(), (String)motionBlur.quality.getValue(), ((Double)motionBlur.maxLength.getValue()).floatValue());
        }
    }

    public static void closeResources() {
        MotionBlurPass motionBlurPass;
        MotionBlurPass motionBlurPass2 = motionBlurPass = P == null ? null : P.M();
        if (motionBlurPass != null) {
            motionBlurPass.close();
        }
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("MotionBlur", "Enabled; mode={}; strength={}; quality={}", this.mode.getValue(), this.strength.getValue(), this.quality.getValue());
    }

    @Override
    public void onDisable() {
        MotionBlurPass motionBlurPass = this.M();
        if (motionBlurPass != null) {
            motionBlurPass.close();
        }
    }

    private MotionBlurPass y() {
        return j ? (L == null ? null : L.get()) : this.p;
    }

    private MotionBlurPass M() {
        return j ? (M == null ? null : M.get()) : this.p;
    }

    public static void useStreamedPass(Supplier<MotionBlurPass> supplier, Supplier<MotionBlurPass> supplier2) {
        if (!j) {
            throw new IllegalStateException("The streamed Motion Blur host requires its bootstrap marker");
        }
        L = Objects.requireNonNull(supplier);
        M = Objects.requireNonNull(supplier2);
    }
}

