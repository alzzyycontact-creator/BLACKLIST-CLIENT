/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.shape.VoxelShapes
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.render.block;

import com.blacklist.control.PlacementControl;
import com.blacklist.control.PlacementPreview;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GradientChamsPass;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.block.BlockHighlightRenderer;
import com.blacklist.render.block.BlockOverlayGeometry;
import com.blacklist.render.block.PlacementHighlightMotion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class PlacementHighlight
implements PlacementPreview {
    private static final BlockOverlayGeometry U = BlockOverlayGeometry.build(VoxelShapes.fullCube());
    private static final GradientChamsPass S = new GradientChamsPass("PlacementHighlight");
    private static final Map<Look, List<SurfaceBox>> p = new LinkedHashMap<Look, List<SurfaceBox>>();
    private static final GradientChamsSettings.Phase M = new GradientChamsSettings.Phase();
    private static final GradientChamsSettings.Phase k = new GradientChamsSettings.Phase();
    private static final double E = 0.53;
    private static final float N = 2.0f;
    private static final float u = 0.5f;
    private static final double j = 4.0;
    private static final int h = 12;
    private static final double r = 0.5;
    private final Module e;
    private final BooleanSetting w = new BooleanSetting("Highlight", "Show the next placement with a soft block outline", true);
    private final ModeSetting m;
    private final ModeSetting Q;
    private final ModeSetting z = new ModeSetting("Highlight Color Mode", "Follow your theme or choose a custom color", "Theme", "Theme", "Custom");
    private final ColorSetting l = new ColorSetting("Highlight Color", "Custom placement highlight color", Theme.accent);
    private final NumberSetting o = PlacementHighlight.X("Highlight Opacity", "Box visibility; Galaxy boxes stay see-through", 0.85, 0.1, 1.0, 0.05);
    private final NumberSetting W = new NumberSetting("Highlight Thickness", "Outline width in blocks", 0.015, 0.005, 0.04, 0.005){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
        }
    };
    private final BooleanSetting X = new BooleanSetting("Highlight Fill", "Subtle tint inside the placement box", true);
    private final NumberSetting c = PlacementHighlight.X("Highlight Fill Opacity", "Keep the scene visible through the fill", 0.08, 0.01, 0.3, 0.01);
    private final NumberSetting V = PlacementHighlight.X("Highlight Glow", "Soft edge halo and shared quality-controlled bloom", 0.65, 0.0, 1.5, 0.05);
    private final NumberSetting F;
    private final NumberSetting Z;
    private final List<Setting<?>> Y;
    private final PlacementHighlightMotion n;
    private final double I;
    private final RenderStateDataKey<Frame> K;
    private String T;
    private List<BlockPos> v = List.of();
    private Object f;
    private Object i;
    private Object R;
    private Object q;
    private int t;
    private int a = -1;
    private Vec3d y;
    private static final Comparator<SurfaceBox> C = Comparator.comparingDouble(box -> {
        Box box2 = box.bounds();
        double d = (box2.minX + box2.maxX) * 0.5;
        double d2 = (box2.minY + box2.maxY) * 0.5;
        double d3 = (box2.minZ + box2.maxZ) * 0.5;
        return d * d + d2 * d2 + d3 * d3;
    });

    public static PlacementHighlight of(Module module) {
        PlacementHighlight placementHighlight;
        PlacementPreview.Source source;
        PlacementPreview placementPreview;
        if (module instanceof Source) {
            Source source2 = (Source)((Object)module);
            return source2.placementHighlight();
        }
        return module instanceof PlacementPreview.Source && (placementPreview = (source = (PlacementPreview.Source)((Object)module)).placementPreview()) instanceof PlacementHighlight ? (placementHighlight = (PlacementHighlight)placementPreview) : null;
    }

    public PlacementHighlight(Module module, Consumer<Setting<?>> consumer) {
        this(module, consumer, -1.0, -1.0, false);
    }

    public PlacementHighlight(Module module, Consumer<Setting<?>> consumer, double d, double d2) {
        this(module, consumer, d, d2, false);
    }

    public PlacementHighlight(Module module, Consumer<Setting<?>> consumer, double d, double d2, boolean bl2) {
        this.e = module;
        this.m = bl2 ? new ModeSetting("Highlight Style", "Galaxy fills the box with the Chams Galaxy sky inside a gradient outline; Outline draws a thin glowing edge", "Galaxy", "Galaxy", "Outline") : null;
        this.Q = bl2 ? new ModeSetting("Highlight Galaxy Look", "Chams copies the Chams colors, outline, glow and speed; Own uses the highlight color and glow", "Chams", "Chams", "Own") : null;
        this.n = bl2 ? new PlacementHighlightMotion(12) : new PlacementHighlightMotion();
        this.I = bl2 ? 0.5 : 1.0;
        this.F = d < 0.0 ? null : PlacementHighlight.l("Highlight Hold", "Seconds to retain the previous placement box", d, 0.0, 3.0);
        this.Z = d2 < 0.0 ? null : PlacementHighlight.l("Highlight Fade", "Seconds for the previous box to fade out", d2, 0.1, 2.0);
        ArrayList<Setting> arrayList = new ArrayList<Setting>();
        arrayList.add(this.w);
        if (this.m != null) {
            arrayList.add(this.m);
            arrayList.add(this.Q);
        }
        arrayList.addAll(List.of(this.z, this.l, this.o, this.W, this.X, this.c, this.V));
        if (this.F != null) {
            arrayList.add(this.F);
            arrayList.add(this.Z);
        }
        this.Y = List.copyOf(arrayList);
        this.K = RenderStateDataKey.create(() -> module.getName() + " placement highlight");
        this.Y.forEach(consumer);
        for (Setting<?> setting : this.Y) {
            if (setting == this.w) continue;
            setting.visibleWhen(this.w::getValue);
        }
        if (this.Q != null) {
            this.Q.visibleWhen(() -> (Boolean)this.w.getValue() != false && this.galaxy());
        }
        this.z.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.chamsLook());
        this.l.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.chamsLook() && this.z.is("Custom"));
        this.V.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.chamsLook());
        this.W.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.galaxy());
        this.X.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.galaxy());
        this.c.visibleWhen(() -> (Boolean)this.w.getValue() != false && !this.galaxy() && (Boolean)this.X.getValue() != false);
        this.w.onChange(bl -> this.clear());
        if (this.m != null) {
            this.m.onChange(string -> {
                if (string.equals(this.T)) {
                    return;
                }
                this.T = string;
                this.clear();
                BlacklistLog.info(module.getName(), "Highlight style: {}", string);
            });
        }
        this.T = this.m == null ? null : (String)this.m.getValue();
    }

    @Override
    public boolean enabled() {
        return (Boolean)this.w.getValue();
    }

    public boolean galaxy() {
        return this.m != null && this.m.is("Galaxy");
    }

    public boolean chamsLook() {
        return this.galaxy() && this.Q.is("Chams");
    }

    public String stageName() {
        return this.e.getName() + " highlight";
    }

    public List<Setting<?>> settings() {
        return this.Y;
    }

    @Override
    public void select(BlockPos blockPos) {
        this.select(blockPos, null);
    }

    @Override
    public void select(BlockPos blockPos, BlockPos blockPos2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.v = (Boolean)this.w.getValue() == false || blockPos == null && blockPos2 == null ? List.of() : (blockPos == null || blockPos2 == null || blockPos2.equals((Object)blockPos) ? List.of((blockPos != null ? blockPos : blockPos2).toImmutable()) : List.of(blockPos.toImmutable(), blockPos2.toImmutable()));
        this.f = minecraftClient.world;
        this.i = minecraftClient.player;
        this.t = minecraftClient.player == null ? 0 : minecraftClient.player.age;
    }

    @Override
    public void clear() {
        this.v = List.of();
        this.q = null;
        this.R = null;
        this.i = null;
        this.f = null;
        this.y = null;
        this.n.clear();
    }

    @Override
    public void onEnable() {
        this.clear();
        Object[] objectArray = new Object[4];
        Object object = objectArray[0] = (Boolean)this.w.getValue() != false ? "enabled" : "disabled";
        objectArray[1] = this.m == null ? "Outline" : (String)this.m.getValue() + (String)(this.galaxy() ? "/" + (String)this.Q.getValue() : "");
        objectArray[2] = this.F == null ? 0.06 : (Double)this.F.getValue();
        objectArray[3] = this.Z == null ? 0.18 : (Double)this.Z.getValue();
        BlacklistLog.info(this.e.getName(), "Placement highlight {}; style={}, hold={} s, fade={} s, theme/custom color, world-fixed fades, depth-tested", objectArray);
    }

    public void extract(WorldExtractionContext worldExtractionContext) {
        float f;
        double d;
        boolean bl;
        WorldRenderState worldRenderState = worldExtractionContext.worldState();
        worldRenderState.setData(this.K, null);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!(this.e.isRuntimeActive() && ((Boolean)this.w.getValue()).booleanValue() && minecraftClient.player != null && minecraftClient.player.isAlive() && minecraftClient.currentScreen == null && !minecraftClient.options.hudHidden && minecraftClient.isWindowFocused())) {
            this.clear();
            return;
        }
        Vec3d vec3d = worldExtractionContext.camera().getCameraPos();
        boolean bl2 = bl = this.y != null && this.y.distanceTo(vec3d) > 8.0;
        if (this.R != worldExtractionContext.world() || this.q != minecraftClient.player || this.a != PostEffects.resourceGeneration || bl) {
            this.n.clear();
            if (bl) {
                this.v = List.of();
            }
            this.R = worldExtractionContext.world();
            this.q = minecraftClient.player;
            this.a = PostEffects.resourceGeneration;
        }
        this.y = vec3d;
        List<BlockPos> list = PlacementControl.intentCurrent(this.f, minecraftClient.world, this.i, minecraftClient.player, this.t, minecraftClient.player.age) ? this.v : List.of();
        double d2 = VisualClock.time();
        List<PlacementHighlightMotion.Sample> list2 = this.n.update(list, d2, this.F == null ? 0.06 : (Double)this.F.getValue(), this.Z == null ? 0.18 : (Double)this.Z.getValue(), this.I);
        int n = this.z.is("Theme") ? Theme.accent : (Integer)this.l.getValue();
        Chams chams = this.chamsLook() ? Chams.getInstance() : null;
        double d3 = d = chams != null ? (Double)chams.appearance.speed.getValue() : 0.5;
        Galaxy galaxy = !this.galaxy() ? null : (chams != null ? PlacementHighlight.i(chams, (Double)this.o.getValue()) : this.Q(n));
        float f2 = galaxy != null ? M.advance(d2, d) : 0.0f;
        float f3 = f = galaxy != null ? k.advance(d2, d / 4.0) : 0.0f;
        if (!list2.isEmpty()) {
            worldRenderState.setData(this.K, new Frame(list2, n, (Double)this.o.getValue(), (Double)this.W.getValue(), (Boolean)this.X.getValue() != false ? (Double)this.c.getValue() : 0.0, (Double)this.V.getValue(), galaxy, vec3d, minecraftClient.player.getBoundingBox(), f2, f));
        }
    }

    private static Galaxy i(Chams chams, double d) {
        GradientChamsSettings gradientChamsSettings = chams.appearance;
        int n = 0xFF000000 | (Integer)gradientChamsSettings.color1.getValue();
        int n2 = 0xFF000000 | (Integer)gradientChamsSettings.color2.getValue();
        return new Galaxy(n, n2, (Integer)gradientChamsSettings.color1.getValue(), (Integer)gradientChamsSettings.color2.getValue(), ((Double)gradientChamsSettings.lineWidth.getValue()).floatValue(), (float)(d * 0.53), ((Double)gradientChamsSettings.outlineOpacity.getValue()).floatValue(), ((Double)gradientChamsSettings.glowRadius.getValue()).floatValue(), ((Double)gradientChamsSettings.glowIntensity.getValue()).floatValue(), (Double)chams.patternScale.getValue());
    }

    private Galaxy Q(int n) {
        int n2 = 0xFF000000 | n;
        double d = (double)(n >>> 24) / 255.0;
        double d2 = Math.clamp((Double)this.V.getValue(), 0.0, 1.5);
        return new Galaxy(n2, PlacementHighlight.P(n2), n2, ColorUtil.mix(n2, -1, 0.55), 2.0f, (float)((Double)this.o.getValue() * 0.53 * d), (float)Math.min(1.0, ((Double)this.o.getValue() + 0.15) * d), d2 > 0.0 ? (float)(6.0 + 14.0 * d2) : 0.0f, (float)Math.min(1.0, 0.35 + 0.6 * d2), 1.0);
    }

    private Frame w(WorldRenderState worldRenderState) {
        return (Frame)worldRenderState.getData(this.K);
    }

    public boolean glowing(WorldRenderState worldRenderState) {
        Frame frame = this.w(worldRenderState);
        return this.e.isRuntimeActive() && (Boolean)this.w.getValue() != false && frame != null && frame.galaxy == null && frame.glow > 0.0;
    }

    public void render(Render3D render3D, boolean bl, WorldRenderState worldRenderState) {
        Frame frame = this.w(worldRenderState);
        if (!this.e.isRuntimeActive() || !((Boolean)this.w.getValue()).booleanValue() || frame == null || frame.galaxy != null || bl && frame.glow <= 0.0) {
            return;
        }
        long l = RenderProfiler.begin();
        for (PlacementHighlightMotion.Sample sample : frame.boxes) {
            BlockHighlightRenderer.draw(render3D, bl, U, new Box(sample.pos()).expand(0.002), sample.alpha(), frame.color, frame.opacity, frame.width, frame.fillOpacity, frame.glow);
        }
        RenderProfiler.end(this.e.getName() + (bl ? " highlight glow" : " highlight base"), l);
    }

    public static void beginSurfaces() {
        p.clear();
    }

    public void collectSurface(WorldRenderState worldRenderState) {
        Frame frame = this.w(worldRenderState);
        if (!this.e.isRuntimeActive() || !((Boolean)this.w.getValue()).booleanValue() || frame == null || frame.galaxy == null) {
            return;
        }
        Galaxy galaxy = frame.galaxy;
        Look look2 = new Look(new GradientChamsSettings.Frame(galaxy.line1, galaxy.line2, galaxy.lineWidth, 1.0f, galaxy.fill, galaxy.outline, galaxy.radius, galaxy.intensity, frame.outlinePhase, false), galaxy.primary, galaxy.space, galaxy.patternScale, frame.skyPhase);
        for (PlacementHighlightMotion.Sample sample : frame.boxes) {
            Box box2 = new Box(sample.pos());
            Box box3 = box2.expand(0.002);
            if (box3.expand(0.15).contains(frame.camera) || box2.intersects(frame.self)) continue;
            p.computeIfAbsent(look2, look -> new ArrayList()).add(new SurfaceBox(box3.offset(-frame.camera.x, -frame.camera.y, -frame.camera.z), sample.alpha()));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void drawSurfaces(MatrixStack matrixStack) {
        if (p.isEmpty()) {
            S.idle();
            return;
        }
        long l = RenderProfiler.begin();
        try {
            for (Map.Entry<Look, List<SurfaceBox>> entry : p.entrySet()) {
                Look look = entry.getKey();
                List<SurfaceBox> list = entry.getValue();
                list.sort(C);
                S.surfaces((renderBatch, material) -> {
                    ModelVisualRenderer.surfaceParameters(look.space(), look.patternScale(), look.sky());
                    int n = 0;
                    for (SurfaceBox box : list) {
                        n += ModelVisualRenderer.surfaceBox(renderBatch, matrixStack.peek(), material, box.bounds(), ColorUtil.fade(look.primary(), box.alpha()));
                    }
                    RenderProfiler.add("PlacementHighlight galaxy faces", n);
                }, look.style(), false, ModelVisualRenderer.Material.SURFACE_GALAXY);
                RenderProfiler.add("PlacementHighlight galaxy boxes", list.size());
            }
        }
        finally {
            p.clear();
            RenderProfiler.end("PlacementHighlight galaxy", l);
        }
    }

    public static void closeSurfaces() {
        p.clear();
        S.close();
    }

    private static int P(int n) {
        return 0xFF000000 | (int)((double)(n >> 16 & 0xFF) * 0.3) << 16 | (int)((double)(n >> 8 & 0xFF) * 0.3) << 8 | (int)((double)(n & 0xFF) * 0.3);
    }

    private static NumberSetting l(String string, String string2, double d, double d2, double d3) {
        return new NumberSetting(string, string2, d, d2, d3, 0.05){

            @Override
            public String getValueAsString() {
                return this.getEditValueAsString() + " s";
            }
        };
    }

    private static NumberSetting X(String string, String string2, double d, double d2, double d3, double d4) {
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

    public static interface Source {
        public PlacementHighlight placementHighlight();
    }

    private record Galaxy(int primary, int space, int line1, int line2, float lineWidth, float fill, float outline, float radius, float intensity, double patternScale) {
    }

    private record Frame(List<PlacementHighlightMotion.Sample> boxes, int color, double opacity, double width, double fillOpacity, double glow, Galaxy galaxy, Vec3d camera, Box self, float outlinePhase, float skyPhase) {
    }

    private record Look(GradientChamsSettings.Frame style, int primary, int space, double patternScale, float sky) {
    }

    private record SurfaceBox(Box bounds, double alpha) {
    }
}

