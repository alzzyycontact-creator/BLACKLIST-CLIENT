/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.EchoHandFactory
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.HandEcho;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import java.awt.Color;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;

public final class EchoHand
extends Module {
    private static final boolean z = EchoHand.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<HandEcho> S;
    private static Supplier<HandEcho> s;
    private static EchoHand j;
    public final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "History material", "Echo Trail", "Echo Trail", "Flame"));
    public final BooleanSetting echoTrail = this.addSetting(new BooleanSetting("Echo Trail", "Enable the echo trail material", true));
    public final NumberSetting strength = this.N("Strength", 0.75, 0.05, 1.5, 0.05, false);
    public final NumberSetting radius = this.N("Radius", 11.0, 2.0, 28.0, 0.5, false);
    public final NumberSetting trail = this.N("Trail", 0.84, 0.55, 0.96, 0.01, false);
    public final NumberSetting lag = this.N("Lag", 1.15, 0.0, 3.0, 0.05, false);
    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Echo color and opacity", -924394030));
    public final BooleanSetting outsideOnly = this.addSetting(new BooleanSetting("Outside Only", "Keep echoes outside the current hand silhouette", true));
    public final ModeSetting flameColor = this.addSetting(new ModeSetting("Flame Color", "Flame color source", "Custom", "Custom", "Client", "Rainbow"));
    public final ColorSetting flameColorValue = this.addSetting(new ColorSetting("Flame Color Value", "Flame color and opacity", -419430401));
    public final NumberSetting flameStrength = this.N("Flame Strength", 0.85, 0.0, 2.0, 0.05, true);
    public final NumberSetting riseSpeed = this.N("Rise Speed", 0.0, 0.0, 2.0, 0.05, true);
    public final NumberSetting wobble = this.N("Wobble", 0.65, 0.0, 2.0, 0.05, true);
    public final NumberSetting length = this.N("Length", 0.95, 0.1, 2.5, 0.05, true);
    public final NumberSetting flameBrightness = this.N("Flame Brightness", 0.9, 0.0, 2.0, 0.05, true);
    public final NumberSetting width = this.N("Width", 1.0, 0.1, 3.0, 0.05, true);
    public final NumberSetting fire = this.N("Fire", 1.0, 0.0, 3.0, 0.05, true);
    public final NumberSetting turbulence = this.N("Turbulence", 1.0, 0.0, 3.0, 0.05, true);
    public final BooleanSetting onlyItems = this.addSetting(new BooleanSetting("Only Items", "Require an item in either hand for the flame material", false));
    private final HandEcho w = z ? null : new com.blacklist.loader.features.render.gc();

    public EchoHand() {
        super("EchoHand", "Leaves colored afterimages behind your hands and items in first person", Category.RENDER, -1);
        j = this;
        this.echoTrail.visibleWhen(() -> !this.flame());
        for (Setting setting : List.of(this.strength, this.radius, this.trail, this.lag, this.color, this.outsideOnly)) {
            setting.visibleWhen(() -> !this.flame() && (Boolean)this.echoTrail.getValue() != false);
        }
        this.flameColor.visibleWhen(this::flame);
        this.flameColorValue.visibleWhen(() -> this.flame() && ((String)this.flameColor.getValue()).equals("Custom"));
        this.onlyItems.visibleWhen(this::flame);
        this.mode.onChange(string -> this.w());
        this.echoTrail.onChange(bl -> this.w());
    }

    private NumberSetting N(String string, double d, double d2, double d3, final double d4, boolean bl) {
        NumberSetting var11_7 = this.addSetting(new NumberSetting(this, string, string + " of the history material", d, d2, d3, d4){

            @Override
            public String getValueAsString() {
                return String.format(Locale.ROOT, d4 >= 0.5 ? "%.1f" : "%.2f", this.getValue());
            }
        });
        var11_7.visibleWhen(() -> this.flame() == bl);
        return var11_7;
    }

    public boolean flame() {
        return ((String)this.mode.getValue()).equals("Flame");
    }

    public List<Setting<?>> materialSettings() {
        return List.of(this.mode, this.echoTrail, this.onlyItems);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.strength, this.color, this.outsideOnly, this.flameColor, this.flameColorValue, this.flameStrength, this.flameBrightness, this.length, this.width);
    }

    public List<Setting<?>> tuningSettings() {
        return List.of(this.radius, this.trail, this.lag, this.riseSpeed, this.wobble, this.fire, this.turbulence);
    }

    public static EchoHand getInstance() {
        return j;
    }

    public int effectColor() {
        if (!this.flame()) {
            return (Integer)this.color.getValue();
        }
        return switch ((String)this.flameColor.getValue()) {
            case "Client" -> 0xE6000000 | Theme.accent & 0xFFFFFF;
            case "Rainbow" -> 0xE6000000 | Color.HSBtoRGB((float)(VisualClock.time() / 4.0 % 1.0), 0.72f, 1.0f) & 0xFFFFFF;
            default -> (Integer)this.flameColorValue.getValue();
        };
    }

    public boolean eligible() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return !(!this.isRuntimeActive() || minecraftClient.world == null || minecraftClient.player == null || !minecraftClient.options.getPerspective().isFirstPerson() || minecraftClient.options.hudHidden || minecraftClient.player.isSleeping() || minecraftClient.player.isSpectator() || !this.flame() && (Boolean)this.echoTrail.getValue() == false || this.flame() && (Boolean)this.onlyItems.getValue() != false && minecraftClient.player.getMainHandStack().isEmpty() && minecraftClient.player.getOffHandStack().isEmpty());
    }

    @Override
    public void onDisable() {
        this.w();
    }

    @Override
    public void onTick() {
        if (!this.eligible()) {
            this.w();
            return;
        }
        HandEcho handEcho = this.L();
        if (handEcho != null) {
            handEcho.validateContext();
        }
    }

    public static boolean beforeHand() {
        EchoHand echoHand = j;
        if (echoHand == null) {
            return false;
        }
        if (!echoHand.eligible()) {
            echoHand.w();
            return false;
        }
        HandEcho handEcho = echoHand.L();
        return handEcho != null && handEcho.beforeHand(echoHand);
    }

    public static void afterHand() {
        HandEcho handEcho;
        EchoHand echoHand = j;
        HandEcho handEcho2 = handEcho = echoHand == null ? null : echoHand.P();
        if (handEcho != null) {
            handEcho.afterHand(echoHand);
        }
    }

    public static void abortHand() {
        HandEcho handEcho;
        EchoHand echoHand = j;
        HandEcho handEcho2 = handEcho = echoHand == null ? null : echoHand.P();
        if (handEcho != null) {
            handEcho.abortHand();
        }
    }

    public static void closeHands() {
        EchoHand echoHand = j;
        if (echoHand != null) {
            echoHand.w();
        }
    }

    private void w() {
        HandEcho handEcho = this.P();
        if (handEcho != null) {
            handEcho.close();
        }
    }

    private HandEcho L() {
        return z ? (S == null ? null : S.get()) : this.w;
    }

    private HandEcho P() {
        return z ? (s == null ? null : s.get()) : this.w;
    }

    public static void useStreamedEcho(Supplier<HandEcho> supplier, Supplier<HandEcho> supplier2) {
        if (!z) {
            throw new IllegalStateException("The streamed EchoHand host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
    }
}

