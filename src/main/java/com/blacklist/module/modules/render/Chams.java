/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.ChamsFactory
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.Frustum
 */
package com.blacklist.module.modules.render;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.ChamsModels;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.Frustum;

public class Chams
extends Module {
    private static final boolean G = Chams.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ChamsModels> o;
    private static Supplier<ChamsModels> D;
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Players", "Apply to players", true));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("Mobs", "Apply to mobs", false));
    private final NumberSetting W = this.addSetting(new NumberSetting("Red", "Red color component", 1.0, 0.0, 1.0, 0.05));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Green", "Green color component", 0.3, 0.0, 1.0, 0.05));
    private final NumberSetting O = this.addSetting(new NumberSetting("Blue", "Blue color component", 0.3, 0.0, 1.0, 0.05));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Theme Colors", "Use the live Blacklist accent instead of RGB", true));
    private final NumberSetting F = this.addSetting(new NumberSetting("Range", "Maximum material distance", 128.0, 16.0, 512.0, 16.0));
    private final NumberSetting v = this.addSetting(new NumberSetting("Visible Opacity", "Material strength on visible surfaces", 0.3, 0.0, 1.0, 0.05));
    private final NumberSetting T = this.addSetting(new NumberSetting("Hidden Opacity", "Material strength behind walls", 0.55, 0.0, 1.0, 0.05));
    private final ColorSetting r = this.addSetting(new ColorSetting("Hidden Color", "Color of occluded surfaces", -1077331));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Through Walls", "Draw the occluded material pass", true));
    private final BooleanSetting z = this.addSetting(new BooleanSetting("Outline", "Add a vanilla silhouette outline", false));
    private final NumberSetting k = this.addSetting(new NumberSetting("Max Entities", "Nearest models drawn", 32.0, 8.0, 128.0, 8.0));
    public final GradientChamsSettings appearance;
    private final BooleanSetting l;
    private final BooleanSetting d;
    public final ModeSetting style;
    public final NumberSetting styleOpacity;
    public final NumberSetting patternScale;
    private final ChamsModels.Settings m;
    private final ChamsModels U;
    private static Chams L;

    public Chams() {
        super("Chams", "Puts animated outlines, glow and colored surfaces on entities", Category.RENDER, -1);
        Chams chams = this;
        this.appearance = new GradientChamsSettings(setting -> chams.addSetting(setting));
        this.l = this.addSetting(new BooleanSetting("Render Self", "Include your model in third person", false));
        this.d = this.addSetting(new BooleanSetting("Team Colors", "Use entity team colors instead of the gradient", false));
        this.style = this.addSetting(new ModeSetting("Style", "Surface look inside the outline", "Gradient", "Gradient", "Plasma", "Force Field", "Fracture", "Galaxy", "Wireframe"));
        this.styleOpacity = this.addSetting(new NumberSetting("Style Opacity", "Style strength over the model", 0.85, 0.0, 1.0, 0.05));
        this.patternScale = this.addSetting(new NumberSetting("Pattern Scale", "Pattern cells per skin area; higher is finer", 1.0, 0.25, 4.0, 0.05));
        this.m = new ChamsModels.Settings(this.p, this.f, this.F, this.k, this.appearance, this.l, this.d, this.style, this.styleOpacity, this.patternScale, this.H);
        this.U = G ? null : new com.blacklist.loader.features.render.rr();
        L = this;
        for (Setting setting2 : List.of(this.W, this.Y, this.O, this.A, this.v, this.T, this.r, this.z)) {
            setting2.visibleWhen(() -> false);
        }
        this.appearance.color1.visibleWhen(() -> (Boolean)this.d.getValue() == false);
        this.appearance.color2.visibleWhen(() -> (Boolean)this.d.getValue() == false);
        this.appearance.fillOpacity.visibleWhen(() -> this.style.is("Gradient"));
        this.styleOpacity.visibleWhen(() -> !this.style.is("Gradient"));
        this.patternScale.visibleWhen(() -> !this.style.is("Gradient"));
        this.style.onChange(string -> BlacklistLog.info("Chams", "Style: {}", string));
    }

    public static Chams getInstance() {
        return L;
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Chams", "Enabled with style {}; nearest model surfaces, stable wall visibility and native skin retained", this.style.getValue());
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.p, this.f, this.l);
    }

    public List<Setting<?>> materialSettings() {
        return List.of(this.d, this.appearance.color1, this.appearance.color2);
    }

    public List<Setting<?>> occlusionSettings() {
        return List.of(this.H);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.F, this.k);
    }

    public boolean showPlayers() {
        return this.isOperational() && (Boolean)this.p.getValue() != false;
    }

    public boolean showMobs() {
        return this.isOperational() && (Boolean)this.f.getValue() != false;
    }

    public float getRed() {
        return ((Double)this.W.getValue()).floatValue();
    }

    public float getGreen() {
        return ((Double)this.Y.getValue()).floatValue();
    }

    public float getBlue() {
        return ((Double)this.O.getValue()).floatValue();
    }

    @SignedBody
    public int outlineColor(LivingEntity livingEntity) {
        return 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SignedBody
    public void prepare(float f, Frustum frustum) {
        long l = RenderProfiler.begin();
        try {
            ChamsModels chamsModels;
            boolean bl = this.isRuntimeActive() && this.isInGame();
            ChamsModels chamsModels2 = chamsModels = bl ? this.M() : this.A();
            if (chamsModels != null) {
                chamsModels.prepare(this.m, f, frustum, bl);
            }
        }
        finally {
            RenderProfiler.end("Chams prepare", l);
        }
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, float f) {
        ChamsModels chamsModels;
        ChamsModels chamsModels2 = chamsModels = this.isRuntimeActive() && this.isInGame() ? this.M() : null;
        if (chamsModels == null || !chamsModels.render(matrixStack, renderBatch, Chams.mc.world, Chams.mc.player)) {
            this.clear();
        }
    }

    public void clear() {
        ChamsModels chamsModels = this.A();
        if (chamsModels != null) {
            chamsModels.clear();
        }
        this.appearance.resetPhase();
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            this.clear();
            return;
        }
        ChamsModels chamsModels = this.A();
        if (chamsModels != null && chamsModels.stale(Chams.mc.world, Chams.mc.player)) {
            this.clear();
        }
    }

    private ChamsModels M() {
        return G ? (o == null ? null : o.get()) : this.U;
    }

    private ChamsModels A() {
        return G ? (D == null ? null : D.get()) : this.U;
    }

    public static void useStreamedModels(Supplier<ChamsModels> supplier, Supplier<ChamsModels> supplier2) {
        if (!G) {
            throw new IllegalStateException("The streamed Chams host requires its bootstrap marker");
        }
        o = Objects.requireNonNull(supplier);
        D = Objects.requireNonNull(supplier2);
    }
}

