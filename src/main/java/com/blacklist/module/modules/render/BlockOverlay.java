/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.BlockOverlayFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.SelectionOverlay;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;

public final class BlockOverlay
extends Module {
    private static final boolean S = BlockOverlay.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SelectionOverlay> D;
    private static Supplier<SelectionOverlay> k;
    private static BlockOverlay o;
    private final NumberSetting n = this.addSetting(new NumberSetting("Transition", "Time to glide to another block, in milliseconds; 0 is instant", 240.0, 0.0, 300.0, 10.0));
    private final ModeSetting h = this.addSetting(new ModeSetting("Color Mode", "Use your interface accent or a custom color", "Theme", "Theme", "Custom"));
    private final ColorSetting d = this.addSetting(new ColorSetting("Color", "Custom highlight color", -1381654));
    private final NumberSetting O = this.addSetting(BlockOverlay.L("Outline Opacity", "Outline visibility", 0.85, 0.1, 1.0, 0.05));
    private final NumberSetting u = this.addSetting(new NumberSetting(this, "Outline Thickness", "Stroke width in blocks", 0.015, 0.005, 0.05, 0.005){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
        }
    });
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Fill", "Subtle tint over the selected shape", true));
    private final NumberSetting B = this.addSetting(BlockOverlay.L("Fill Opacity", "Keep the block texture visible", 0.15, 0.01, 0.3, 0.01));
    private final NumberSetting A = this.addSetting(BlockOverlay.L("Glow", "Soft edge halo and shared quality-controlled bloom", 1.5, 0.0, 1.5, 0.05));
    // --- Shape, taken from the reference client's three styles -------------------
    // Prism and Orbit draw sculpted material and orbital bands; Focus is the plain
    // targeting bracket. The shape work itself lives in the selection overlay, so these
    // settings only choose which one it is asked for.
    private final ModeSetting style = this.addSetting(new ModeSetting(
            "Style", "Prism sculpts the corners, Orbit adds rings, Focus is a plain bracket",
            "Prism", "Prism", "Orbit", "Focus"));
    private final NumberSetting detailScale = this.addSetting(new NumberSetting(
            "Detail Scale", "Size of the sculpted details, as a percentage", 100.0, 60.0, 150.0, 5.0));
    private final NumberSetting spacing = this.addSetting(BlockOverlay.L(
            "Detail Spacing", "Gap between the block face and the floating details", 0.4, 0.1, 1.2, 0.05));
    private final BooleanSetting faceMarker = this.addSetting(new BooleanSetting(
            "Face Marker", "A layered reticle on the exact block face under the crosshair", true));
    private final BooleanSetting orbitRings = this.addSetting(new BooleanSetting(
            "Orbit Rings", "Segmented bands circling the selection", true));
    private final BooleanSetting sparkles = this.addSetting(new BooleanSetting(
            "Sparkles", "Small satellites travelling along the bands", true));
    private final BooleanSetting rainbow = this.addSetting(new BooleanSetting(
            "Rainbow", "Flow a rainbow through the sculpted parts", false));
    private final SelectionOverlay.Settings T = new SelectionOverlay.Settings(this.n, this.h, this.d, this.O, this.u, this.j, this.B, this.A);
    private final SelectionOverlay l = S ? null : new com.blacklist.loader.features.render.rm();

    public BlockOverlay() {
        super("Block Overlay", "Highlight the block you aim at", Category.VISUALS, -1);
        o = this;
        this.d.visibleWhen(() -> this.h.is("Custom"));
        this.B.visibleWhen(this.j::getValue);
        this.orbitRings.visibleWhen(() -> !this.style.is("Focus"));
        this.sparkles.visibleWhen(() -> !this.style.is("Focus") && this.orbitRings.getValue());
        this.detailScale.visibleWhen(() -> !this.style.is("Focus"));
        this.spacing.visibleWhen(() -> !this.style.is("Focus"));
    }

    private static NumberSetting L(String string, String string2, double d, double d2, double d3, double d4) {
        return new NumberSetting(string, string2, d, d2, d3, d4){

            @Override
            public String getValueAsString() {
                return this.getEditValueAsString() + "%";
            }

            @Override
            public String getEditValueAsString() {
                return Long.toString(Math.round((Double)this.getValue() * 100.0));
            }

            @Override
            public void setFromEditString(String string) {
                this.setValue(Double.parseDouble(string) / 100.0);
            }
        };
    }

    @Override
    public List<String> getSearchAliases() { return List.of("Custom Block Outline", "Block Highlight"); }

    public static BlockOverlay getInstance() {
        return o;
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.h, this.d, this.O, this.u, this.j, this.B, this.A, this.rainbow);
    }

    public List<Setting<?>> shapeSettings() {
        return List.of(this.style, this.detailScale, this.spacing,
                this.faceMarker, this.orbitRings, this.sparkles);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.n);
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("BlockOverlay", "Selection overlay enabled; cached native shapes, interruptible {} ms transition, shared glow", this.n.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        SelectionOverlay selectionOverlay = this.g();
        if (selectionOverlay != null) {
            selectionOverlay.clear();
        }
    }

    public void extract(WorldExtractionContext worldExtractionContext, HitResult hitResult) {
        SelectionOverlay selectionOverlay;
        MinecraftClient minecraftClient = BlockOverlay.getMc();
        boolean bl = !com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this) && this.isRuntimeActive() && minecraftClient.currentScreen == null && !minecraftClient.options.hudHidden && minecraftClient.isWindowFocused() && minecraftClient.player != null && minecraftClient.player.isAlive();
        SelectionOverlay selectionOverlay2 = selectionOverlay = bl ? this.Z() : this.g();
        if (selectionOverlay != null) {
            selectionOverlay.extract(this.T, worldExtractionContext, hitResult, bl);
        }
    }

    public boolean replaces(BlockPos blockPos, WorldRenderState worldRenderState) {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return isRuntimeActive() && com.blacklist.render.vamp.Modules.hideVanillaOutline();
        if (!this.isRuntimeActive()) {
            return false;
        }
        SelectionOverlay selectionOverlay = this.Z();
        return selectionOverlay != null && selectionOverlay.replaces(blockPos, worldRenderState);
    }

    public boolean glowing(WorldRenderState worldRenderState) {
        if(com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return false;
        if (!this.isRuntimeActive()) {
            return false;
        }
        SelectionOverlay selectionOverlay = this.Z();
        return selectionOverlay != null && selectionOverlay.glowing(worldRenderState);
    }

    public void render(Render3D render3D, boolean bl, WorldRenderState worldRenderState) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isRuntimeActive()) {
            return;
        }
        SelectionOverlay selectionOverlay = this.Z();
        if (selectionOverlay != null) {
            selectionOverlay.render(render3D, bl, worldRenderState);
        }
    }

    private SelectionOverlay Z() {
        return S ? (D == null ? null : D.get()) : this.l;
    }

    private SelectionOverlay g() {
        return S ? (k == null ? null : k.get()) : this.l;
    }

    public static void useStreamedOverlay(Supplier<SelectionOverlay> supplier, Supplier<SelectionOverlay> supplier2) {
        if (!S) {
            throw new IllegalStateException("The streamed Block Overlay host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
        k = Objects.requireNonNull(supplier2);
    }
}

