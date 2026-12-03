/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.PulseFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ChatScreen
 */
package com.blacklist.module.modules.render;

import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudServices;
import com.blacklist.loader.PulseRings;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;

public final class ClickPulse
extends Module {
    private static final int T = 12;
    private static final boolean h = ClickPulse.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<PulseRings> n;
    private static ClickPulse o;
    private final ModeSetting S = this.addSetting(new ModeSetting("Trigger", "Which clicks start a pulse", "Both", "Both", "Left", "Right", "On Hit"));
    private final NumberSetting F = this.addSetting(new NumberSetting("Size", "Final ring radius", 14.0, 6.0, 40.0, 1.0));
    private final NumberSetting K = this.addSetting(new NumberSetting("Duration", "Milliseconds until the ring fades out", 350.0, 120.0, 1000.0, 10.0));
    private final NumberSetting U = this.addSetting(new NumberSetting("Thickness", "Ring width in screen pixels", 2.0, 2.0, 8.0, 2.0));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Theme Color", "Follow the interface accent color", true));
    private final ColorSetting D = this.addSetting(new ColorSetting("Color", "Ring color and opacity", -1));
    private final PulseRings b = h ? null : new com.blacklist.loader.features.visuals.x();

    public ClickPulse() {
        super("Click Pulse", "Shows a ring coming out of your crosshair when you click", Category.RENDER, -1);
        o = this;
        this.D.visibleWhen(() -> (Boolean)this.R.getValue() == false);
        this.S.onChange(string -> {
            this.w();
            BlacklistLog.info("ClickPulse", "Trigger selected: {}", string);
        });
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"clickpulse"), (drawContext, renderTickCounter) -> {
            PulseRings pulseRings = this.f();
            if (pulseRings == null || pulseRings.idle()) {
                return;
            }
            MinecraftClient minecraftClient = ClickPulse.getMc();
            if ((drawContext = HudServices.route(drawContext)) == null) {
                pulseRings.clear();
                return;
            }
            HudOverlay.beginFrame(drawContext);
            if (!this.isOperational() || !this.isInGame() || minecraftClient.options.hudHidden || !minecraftClient.options.getPerspective().isFirstPerson() || minecraftClient.currentScreen != null && minecraftClient.currentScreen.getClass() != ChatScreen.class) {
                pulseRings.clear();
                return;
            }
            int n = minecraftClient.getWindow().getScaledWidth();
            int n2 = minecraftClient.getWindow().getScaledHeight();
            HudOverlay.Element element = HudOverlay.element("crosshair");
            if (!HudServices.crosshairActive() || element.hidden()) {
                this.j(pulseRings, drawContext, (double)((n - 15) / 2) + 7.5, (double)((n2 - 15) / 2) + 7.5);
                return;
            }
            element.fit(n, n2);
            element.begin(drawContext, element.x(n), element.y(n2));
            try {
                this.j(pulseRings, drawContext, element.x(n) + element.width / 2, element.y(n2) + element.height / 2);
            }
            finally {
                element.end(drawContext);
            }
        });
    }

    public static ClickPulse getInstance() {
        return o;
    }

    @Override
    public void onEnable() {
        this.w();
    }

    @Override
    public void onDisable() {
        this.w();
    }

    public static void click(int n) {
        ClickPulse clickPulse = o;
        if (clickPulse == null || n > 1 || clickPulse.S.is("On Hit")) {
            return;
        }
        if (clickPulse.S.is("Left") && n != 0 || clickPulse.S.is("Right") && n != 1) {
            return;
        }
        clickPulse.Y();
    }

    public void onAttack(Entity entity) {
        if (entity != null && this.S.is("On Hit")) {
            this.Y();
        }
    }

    public static void useStreamedRings(Supplier<PulseRings> supplier) {
        if (!h) {
            throw new IllegalStateException("The streamed Click Pulse host requires its bootstrap marker");
        }
        n = Objects.requireNonNull(supplier);
    }

    private PulseRings f() {
        return h ? (n == null ? null : n.get()) : this.b;
    }

    private void w() {
        PulseRings pulseRings = this.f();
        if (pulseRings != null) {
            pulseRings.clear();
        }
    }

    private void Y() {
        if (!this.isOperational() || ClickPulse.getMc().player == null || ClickPulse.getMc().currentScreen != null) {
            return;
        }
        PulseRings pulseRings = this.f();
        if (pulseRings != null) {
            pulseRings.queue(System.nanoTime(), 12);
        }
    }

    private int F() {
        return (Boolean)this.R.getValue() != false ? Theme.accent | 0xFF000000 : (Integer)this.D.getValue();
    }

    private void j(PulseRings pulseRings, DrawContext drawContext, double d, double d2) {
        pulseRings.draw(drawContext, d, d2, System.nanoTime(), (Double)this.K.getValue() * 1000000.0, this.F(), (Double)this.F.getValue(), ((Double)this.U.getValue()).intValue(), ClickPulse.getMc().getWindow().getScaleFactor());
    }
}

