/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.GlyphFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.GlyphField;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderBatch;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;

public final class LineGlyphs
extends Module {
    private static final boolean Y = LineGlyphs.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<GlyphField> o;
    private static Supplier<GlyphField> P;
    private static LineGlyphs h;
    private final NumberSetting D = this.addSetting(new NumberSetting("Count", "Active line glyphs", 70.0, 10.0, 200.0, 5.0));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Slow Speed", "Slow the segment growth", false));
    private final ModeSetting B = this.addSetting(new ModeSetting("Color", "Glyph palette", "Theme", "Theme", "Rainbow", "Single"));
    private final GlyphField s = Y ? null : new com.blacklist.loader.features.render.b0();

    public LineGlyphs() {
        super("Line Glyphs", "Draws animated sharp lines around you", Category.VISUALS, -1);
        h = this;
    }

    public static LineGlyphs getInstance() {
        return h;
    }

    public void clear() {
        GlyphField glyphField = this.Y();
        if (glyphField != null) {
            glyphField.clear();
        }
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("LineGlyphs", "Enabled; bounded world-fixed glyphs, count={}", this.D.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    @Override
    public void onTick() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            this.clear();
            return;
        }
        GlyphField glyphField = this.U();
        if (glyphField != null) {
            glyphField.tick((Entity)this.getPlayer(), LineGlyphs.getMc().world, ((Double)this.D.getValue()).intValue(), (Boolean)this.p.getValue(), ((Integer)LineGlyphs.getMc().options.getFov().getValue()).intValue());
        }
    }

    public boolean glowing(double d) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return false;
        }
        GlyphField glyphField = this.U();
        return glyphField != null && glyphField.glowing(LineGlyphs.getMc().world, d, (Boolean)this.p.getValue(), (String)this.B.getValue());
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState, double d, boolean bl) {
        if (!this.isRuntimeActive()) {
            return;
        }
        GlyphField glyphField = this.U();
        if (glyphField != null) {
            glyphField.render(matrixStack, renderBatch, cameraRenderState, LineGlyphs.getMc().world, d, bl, (Boolean)this.p.getValue(), (String)this.B.getValue());
        }
    }

    private GlyphField U() {
        return Y ? (o == null ? null : o.get()) : this.s;
    }

    private GlyphField Y() {
        return Y ? (P == null ? null : P.get()) : this.s;
    }

    public static void useStreamedField(Supplier<GlyphField> supplier, Supplier<GlyphField> supplier2) {
        if (!Y) {
            throw new IllegalStateException("The streamed Line Glyphs host requires its bootstrap marker");
        }
        o = Objects.requireNonNull(supplier);
        P = Objects.requireNonNull(supplier2);
    }
}

