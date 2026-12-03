/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.ZoomFactory
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.InputBinding;
import com.blacklist.gui.UiServices;
import com.blacklist.loader.ZoomMotion;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;

public final class Zoom
extends Module {
    private static final boolean u = Zoom.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ZoomMotion> Q;
    private static Zoom P;
    public final KeybindSetting zoomKey = this.addSetting(new KeybindSetting("Zoom Key", "Key used while this module is enabled", 67));
    public final ModeSetting activation = this.addSetting(new ModeSetting("Activation", "Hold the zoom key or press it to toggle the zoom", "Hold", "Hold", "Toggle"));
    public final NumberSetting magnification = this.addSetting(new NumberSetting("Magnification", "Optical magnification before scroll adjustment", 4.0, 1.25, 16.0, 0.25));
    public final BooleanSetting scrollZoom = this.addSetting(new BooleanSetting("Scroll Zoom", "Adjust magnification with the mouse wheel while zoomed", true));
    public final BooleanSetting retainScroll = this.addSetting(new BooleanSetting("Remember Magnification", "Keep the last wheel adjustment for the next zoom", false));
    public final BooleanSetting reduceSensitivity = this.addSetting(new BooleanSetting("Reduce Sensitivity", "Scale mouse motion with optical magnification", true));
    public final BooleanSetting smooth = this.addSetting(new BooleanSetting("Smooth Transition", "Ease into and out of zoom without delaying input", true));
    public final NumberSetting transition = this.addSetting(new NumberSetting("Transition Time", "Seconds to reach approximately 99 percent of a new zoom", 0.15, 0.0, 0.5, 0.01));
    private final ZoomMotion z = u ? null : new com.blacklist.loader.features.visuals.m();
    private Object m;
    private Object S;
    private boolean D;

    public Zoom() {
        super("Zoom", "Hold a key to zoom in. Scroll to change how far, and your mouse slows down so you can aim", Category.RENDER, -1);
        P = this;
        this.transition.visibleWhen(this.smooth::getValue);
        this.retainScroll.visibleWhen(this.scrollZoom::getValue);
        this.zoomKey.onChange(n -> this.B());
        this.activation.onChange(string -> this.B());
        this.magnification.onChange(d -> this.B());
    }

    public static Zoom getInstance() {
        return P;
    }

    public List<Setting<?>> inputSettings() {
        return List.of(this.zoomKey, this.activation, this.scrollZoom, this.retainScroll);
    }

    public List<Setting<?>> viewSettings() {
        return List.of(this.magnification, this.reduceSensitivity, this.smooth, this.transition);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public void onEnable() {
        this.B();
        BlacklistLog.debug("Zoom", "Ready; activation={}, key={}", this.activation.getValue(), this.zoomKey.getValue());
    }

    @Override
    public void onDisable() {
        this.B();
    }

    @Override
    public void onTick() {
        this.h();
    }

    private void B() {
        ZoomMotion zoomMotion = this.u();
        if (zoomMotion != null) {
            zoomMotion.reset(true);
        }
        this.S = null;
        this.m = null;
        this.D = false;
    }

    private ZoomMotion u() {
        return u ? (Q == null ? null : Q.get()) : this.z;
    }

    public static void useStreamedMotion(Supplier<ZoomMotion> supplier) {
        if (!u) {
            throw new IllegalStateException("The streamed Zoom host requires its bootstrap marker");
        }
        Q = Objects.requireNonNull(supplier);
    }

    private boolean l() {
        MinecraftClient minecraftClient = Zoom.getMc();
        return this.isRuntimeActive() && minecraftClient != null && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player.isAlive() && !minecraftClient.player.isSleeping() && !minecraftClient.player.isUsingSpyglass() && minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused();
    }

    private void h() {
        MinecraftClient minecraftClient = Zoom.getMc();
        if (!this.l()) {
            this.B();
            return;
        }
        ZoomMotion zoomMotion = this.u();
        if (zoomMotion == null) {
            return;
        }
        if (this.m != minecraftClient.player || this.S != minecraftClient.world) {
            zoomMotion.reset(true);
            this.m = minecraftClient.player;
            this.S = minecraftClient.world;
        }
        boolean bl = InputBinding.down(minecraftClient.getWindow().getHandle(), (Integer)this.zoomKey.getValue());
        zoomMotion.input(true, bl, this.activation.is("Hold"), (Double)this.magnification.getValue(), (Boolean)this.retainScroll.getValue());
        if (this.D != zoomMotion.active()) {
            this.D = zoomMotion.active();
            BlacklistLog.debug("Zoom", "{}; magnification={}", this.D ? "Engaged" : "Released", zoomMotion.magnification());
        }
        boolean bl2 = (Boolean)this.smooth.getValue() != false && UiServices.motion();
        zoomMotion.sample(System.nanoTime(), (Double)this.transition.getValue(), bl2);
    }

    public static float fieldOfView(float f, boolean bl) {
        Zoom zoom = P;
        if (zoom == null || bl) {
            return f;
        }
        zoom.h();
        ZoomMotion zoomMotion = zoom.u();
        return zoomMotion == null ? f : zoomMotion.fieldOfView(f);
    }

    public static double sensitivityScale() {
        Zoom zoom = P;
        if (zoom == null) {
            return 1.0;
        }
        zoom.h();
        ZoomMotion zoomMotion = zoom.u();
        return zoomMotion != null && (Boolean)zoom.reduceSensitivity.getValue() != false ? zoomMotion.factor() : 1.0;
    }

    public static boolean scroll(double d) {
        Zoom zoom = P;
        if (zoom == null) {
            return false;
        }
        zoom.h();
        ZoomMotion zoomMotion = zoom.u();
        return zoomMotion != null && (Boolean)zoom.scrollZoom.getValue() != false && zoomMotion.scroll(d);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Idle";
        }
        ZoomMotion zoomMotion = this.u();
        if (zoomMotion == null) {
            return "Loading";
        }
        return zoomMotion.active() ? String.format(Locale.ROOT, "%.2fx", zoomMotion.magnification()) : "Waiting for zoom key";
    }
}

