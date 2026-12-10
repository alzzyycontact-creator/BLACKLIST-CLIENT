/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.FlameHandFactory
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Arm
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.HandFlames;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Arm;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class FlameHands
extends Module {
    private static final boolean s = FlameHands.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<HandFlames> t;
    private static Supplier<HandFlames> G;
    private static FlameHands K;
    public final ModeSetting hands = this.addSetting(new ModeSetting("Hands", "Hands that emit flames", "Both", "Both", "Main Only", "Off Only"));
    public final ModeSetting renderMode = this.addSetting(new ModeSetting("Render Mode", "Reference particle texture", "Bloom", "Bloom", "Glow"));
    public final ModeSetting colorMode = this.addSetting(new ModeSetting("Color Mode", "Particle color animation", "Static", "Static", "Gradient", "Rainbow"));
    public final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Color at emission", -45036));
    public final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Gradient destination", -14336));
    public final NumberSetting size = this.addSetting(FlameHands.r("Size", "Particle diameter", 0.25, 0.05, 0.8, 0.01));
    public final NumberSetting density = this.addSetting(FlameHands.r("Density", "Particles emitted per second per hand", 100.0, 10.0, 300.0, 5.0));
    public final NumberSetting lifetime = this.addSetting(FlameHands.r("Lifetime", "Particle life in seconds", 0.35, 0.1, 2.0, 0.05));
    public final NumberSetting buoyancy = this.addSetting(FlameHands.r("Buoyancy", "Upward acceleration", 0.5, 0.0, 2.0, 0.05));
    public final NumberSetting turbulence = this.addSetting(FlameHands.r("Turbulence", "Random swirling motion", 0.3, 0.0, 1.0, 0.05));
    public final NumberSetting inertia = this.addSetting(FlameHands.r("Inertia Lag", "Response to camera and player movement", 0.5, 0.0, 1.0, 0.05));
    public final BooleanSetting onlyWhenHolding = this.addSetting(new BooleanSetting("Only When Holding", "Emit only from hands holding an item", false));
    private final HandFlames T = s ? null : new com.blacklist.loader.features.render.r3();

    private static NumberSetting r(final String string, String string2, double d, double d2, double d3, final double d4) {
        return new NumberSetting(string, string2, d, d2, d3, d4){

            @Override
            public String getDisplayName() {
                return string.equals("Inertia Lag") ? "Inertia/Lag" : string;
            }

            @Override
            public String getValueAsString() {
                return String.format(Locale.ROOT, d4 >= 1.0 ? "%.0f" : "%.2f", this.getValue());
            }
        };
    }

    public FlameHands() {
        super("Flame Hands", "Puts animated flames on your hands in first person", Category.VISUALS, -1);
        K = this;
        this.primaryColor.visibleWhen(() -> !this.colorMode.is("Rainbow"));
        this.secondaryColor.visibleWhen(() -> this.colorMode.is("Gradient"));
        this.hands.onChange(string -> this.I());
        this.onlyWhenHolding.onChange(bl -> this.I());
    }

    public static FlameHands getInstance() {
        return K;
    }

    public List<Setting<?>> emissionSettings() {
        return List.of(this.hands, this.onlyWhenHolding, this.renderMode, this.size, this.density, this.lifetime);
    }

    public List<Setting<?>> colorSettings() {
        return List.of(this.colorMode, this.primaryColor, this.secondaryColor);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.buoyancy, this.turbulence, this.inertia);
    }

    public boolean includes(boolean bl, boolean bl2) {
        return !((Boolean)this.onlyWhenHolding.getValue() != false && !bl2 || this.hands.is("Main Only") && !bl || this.hands.is("Off Only") && bl);
    }

    public HandFlames.Parameters parameters() {
        return new HandFlames.Parameters(((Double)this.size.getValue()).floatValue(), ((Double)this.density.getValue()).floatValue(), ((Double)this.lifetime.getValue()).floatValue(), ((Double)this.buoyancy.getValue()).floatValue(), ((Double)this.turbulence.getValue()).floatValue(), ((Double)this.inertia.getValue()).floatValue(), (Integer)this.primaryColor.getValue(), (Integer)this.secondaryColor.getValue(), (String)this.colorMode.getValue());
    }

    @Override
    public void onEnable() {
        this.I();
        BlacklistLog.debug("FlameHands", "Activated hand-attached reference particles", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.I();
        BlacklistLog.debug("FlameHands", "Cleared both hand particle histories", new Object[0]);
    }

    @Override
    public void onTick() {
        FlameHands.checkHands();
    }

    public static void capture(Arm arm, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, boolean bl) {
        FlameHands flameHands = K;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (flameHands == null || !flameHands.isRuntimeActive() || minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.options.getPerspective().isFirstPerson()) {
            return;
        }
        HandFlames handFlames = flameHands.W();
        if (handFlames != null) {
            handFlames.capture(flameHands, arm, matrixStack, orderedRenderCommandQueue, bl);
        }
    }

    public static void checkHands() {
        HandFlames handFlames;
        FlameHands flameHands = K;
        HandFlames handFlames2 = handFlames = flameHands == null ? null : flameHands.Y();
        if (handFlames != null) {
            handFlames.checkContext();
        }
    }

    public static void clearHands() {
        FlameHands flameHands = K;
        if (flameHands != null) {
            flameHands.I();
        }
    }

    private void I() {
        HandFlames handFlames = this.Y();
        if (handFlames != null) {
            handFlames.clear();
        }
    }

    private HandFlames W() {
        return s ? (t == null ? null : t.get()) : this.T;
    }

    private HandFlames Y() {
        return s ? (G == null ? null : G.get()) : this.T;
    }

    public static void useStreamedFlames(Supplier<HandFlames> supplier, Supplier<HandFlames> supplier2) {
        if (!s) {
            throw new IllegalStateException("The streamed Flame Hands host requires its bootstrap marker");
        }
        t = Objects.requireNonNull(supplier);
        G = Objects.requireNonNull(supplier2);
    }
}

