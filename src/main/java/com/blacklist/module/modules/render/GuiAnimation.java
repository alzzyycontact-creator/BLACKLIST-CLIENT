/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.client.option.Perspective
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.CameraState;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.SmoothCamera;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.BlacklistLog;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.option.Perspective;

public final class GuiAnimation
extends Module {
    private static GuiAnimation u;
    private final BooleanSetting U = this.C("Player List", "Slide the player list in and out", true);
    private final BooleanSetting P = this.C("Inventory", "Animate container entrances with aligned input", true);
    private final BooleanSetting w = this.C("Camera Zoom", "Smooth changes in camera field of view", false);
    public final BooleanSetting chunkUpdate = this.addSetting(new BooleanSetting(this, "Chunk Update", "Keep vanilla chunk appearance; turn off to animate newly visible chunks", true){

        @Override
        public String getDisplayName() {
            return "Native Chunks";
        }
    });
    private final BooleanSetting r = this.C("Perspective Change", "Ease camera distance when switching perspective", false);
    private final BooleanSetting Q = this.C("Chat Messages", "Ease received chat, typed chat and client search text into view", true);
    private final BooleanSetting d = this.C("Items", "Animate hovered inventory items", true);
    private final ModeSetting D = this.addSetting(new ModeSetting("Chunk Animation", "Curve for chunk appearance", "Quart", "Quart", "Circ", "Sine", "Cubic"));
    private final NumberSetting p = this.addSetting(new NumberSetting(this, "Speed", "Inventory and chunk entrance duration in tenths of a second", 6.0, 2.0, 10.0, 1.0){

        @Override
        public String getDisplayName() {
            return "Duration";
        }

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.1f s", (Double)this.getValue() / 10.0);
        }

        @Override
        public String getEditValueAsString() {
            return BigDecimal.valueOf((Double)this.getValue() / 10.0).stripTrailingZeros().toPlainString();
        }

        @Override
        public void setFromEditString(String string) {
            super.setFromEditString(Double.toString(Double.parseDouble(string.strip().replace("s", "")) * 10.0));
        }
    });
    private final Animation f = new Animation(0.0);
    private final Animation H = new Animation(0.0);
    private final Map<Slot, Hover> O = new WeakHashMap<Slot, Hover>();
    private Object M;
    private float A = Float.NaN;
    private long k;

    public GuiAnimation() {
        super("GUI Animation", "Adds animations to menus, chat, camera changes and chunks loading in", Category.RENDER, -1);
        u = this;
        this.D.visibleWhen(() -> (Boolean)this.chunkUpdate.getValue() == false);
        this.p.visibleWhen(() -> (Boolean)this.chunkUpdate.getValue() == false || (Boolean)this.P.getValue() != false);
    }

    private BooleanSetting C(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    public static GuiAnimation getInstance() {
        return u;
    }

    public List<Setting<?>> interfaceSettings() {
        return List.of(this.U, this.P, this.Q, this.d);
    }

    public List<Setting<?>> cameraSettings() {
        return List.of(this.w, this.r);
    }

    public List<Setting<?>> chunkSettings() {
        return List.of(this.chunkUpdate, this.D, this.p);
    }

    public boolean inventory() {
        return this.isRuntimeActive() && (Boolean)this.P.getValue() != false;
    }

    public boolean items() {
        return this.isRuntimeActive() && (Boolean)this.d.getValue() != false;
    }

    public boolean chat() {
        return this.isRuntimeActive() && (Boolean)this.Q.getValue() != false;
    }

    public boolean chunks() {
        return this.isRuntimeActive() && (Boolean)this.chunkUpdate.getValue() == false;
    }

    public boolean perspective() {
        SmoothCamera smoothCamera = SmoothCamera.getInstance();
        return this.isRuntimeActive() && (Boolean)this.r.getValue() != false && CameraState.owner() == CameraState.Owner.NONE && (smoothCamera == null || !smoothCamera.isRuntimeActive());
    }

    public float tabProgress() {
        if (!this.isRuntimeActive() || !((Boolean)this.U.getValue()).booleanValue()) {
            return GuiAnimation.getMc().options.playerListKey.isPressed() ? 1.0f : 0.0f;
        }
        boolean bl = GuiAnimation.getMc().options.playerListKey.isPressed();
        return (float)Math.clamp(this.f.to(bl ? 1.0 : 0.0, bl ? 240 : 190), 0.0, 1.0);
    }

    public boolean animateTab() {
        return this.isRuntimeActive() && (Boolean)this.U.getValue() != false;
    }

    public long durationMillis() {
        return Math.round((Double)this.p.getValue() * 100.0);
    }

    public float inventoryScale(long l) {
        if (!this.inventory()) {
            return 1.0f;
        }
        double d = Math.clamp((double)(System.nanoTime() - l) / ((double)this.durationMillis() * 1000000.0), 0.0, 1.0);
        return (float)(0.86 + 0.14 * Animation.Ease.BACK_OUT.apply(d));
    }

    public double inputCoordinate(double d, double d2, float f) {
        return d2 + (d - d2) / (double)Math.max(0.01f, f);
    }

    public float itemScale(Slot slot, boolean bl) {
        long l = System.nanoTime();
        Hover hover = this.O.get(slot);
        float f = hover == null ? 1.0f : hover.scale;
        double d = hover == null ? 0.0 : Math.clamp((double)(l - hover.time) * 1.0E-9, 0.0, 0.1);
        float f2 = (float)((double)f + ((bl ? 1.12 : 1.0) - (double)f) * (1.0 - Math.exp(-(bl ? 6.5 : 5.0) * d)));
        this.O.put(slot, new Hover(f2, l));
        return f2;
    }

    public double chunkProgress(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return switch ((String)this.D.getValue()) {
            case "Circ" -> Math.sqrt(1.0 - (d - 1.0) * (d - 1.0));
            case "Sine" -> Math.sin(d * Math.PI / 2.0);
            case "Cubic" -> 1.0 - Math.pow(1.0 - d, 3.0);
            default -> 1.0 - Math.pow(1.0 - d, 4.0);
        };
    }

    public float perspectiveProgress(boolean bl) {
        Perspective perspective2 = GuiAnimation.getMc().options.getPerspective();
        if (!this.perspective()) {
            this.M = perspective2;
            this.H.reset(bl ? 1.0 : 0.0);
            return bl ? 1.0f : 0.0f;
        }
        if (this.M == null) {
            this.H.reset(bl ? 1.0 : 0.0);
        } else if (this.M != perspective2 && bl && this.M != Perspective.FIRST_PERSON) {
            this.H.reset(0.0);
        }
        this.M = perspective2;
        return (float)this.H.to(bl ? 1.0 : 0.0, 320);
    }

    public float smoothFov(float f) {
        if (!this.isRuntimeActive() || !((Boolean)this.w.getValue()).booleanValue() || CameraState.owner() != CameraState.Owner.NONE) {
            this.A = Float.NaN;
            return f;
        }
        long l = System.nanoTime();
        this.A = Float.isNaN(this.A) ? f : (this.A += (f - this.A) * (float)(1.0 - Math.exp(-12.0 * Math.clamp((double)(l - this.k) * 1.0E-9, 0.0, 0.1))));
        this.k = l;
        return this.A;
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("GUI", "GUI Animation active: chat and typed input={}, native editing remains immediate", this.Q.getValue());
    }

    @Override
    public void onDisable() {
        BlacklistLog.debug("GUI", "GUI Animation inactive; text motion settles on the next extraction", new Object[0]);
        this.f.reset(0.0);
        this.H.reset(0.0);
        this.O.clear();
        this.M = null;
        this.A = Float.NaN;
        this.k = 0L;
    }

    private record Hover(float scale, long time) {
    }
}

