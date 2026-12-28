package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.effect.EffectBudgets;
import com.blacklist.render.effect.WorldVisualEffect;
import com.blacklist.render.fusion.FusionTimeline;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;

/** Combines Vamp's world lattice with Wyvern-style cube echoes and jump rings using the native render engine. */
public final class VisualFusion extends Module implements WorldVisualEffect {
    public final ModeSetting composition = addSetting(new ModeSetting("Composition", "Starting compositions; switches remain individually editable", "Hybrid", "Hybrid", "Ambient", "Motion"));
    public final BooleanSetting lattice = addSetting(new BooleanSetting("Vamp World Lattice", "World-fixed glowing lattice; crossfades when the centre cell changes", true));
    public final BooleanSetting cubes = addSetting(new BooleanSetting("Wyvern Cube Echoes", "Small fading wire cubes along your movement", true));
    public final BooleanSetting rings = addSetting(new BooleanSetting("Wyvern Jump Rings", "Expanding double rings when leaving the ground; keep off if using JumpFX circles", false));
    public final BooleanSetting theme = addSetting(new BooleanSetting("Theme Colors", "Blend Blacklist's primary and secondary accents", true));
    public final ColorSetting primary = addSetting(new ColorSetting("Primary Color", "Custom first color", 0xFFB388FF));
    public final ColorSetting secondary = addSetting(new ColorSetting("Secondary Color", "Custom second color", 0xFF6CE5E8));
    public final NumberSetting opacity = addSetting(new NumberSetting("Opacity", "Overall decorative effect opacity", .42, .05, .85, .01));
    public final BooleanSetting bloom = addSetting(new BooleanSetting("Bloom", "Use Blacklist's quality-capped glow pass", true));
    public final NumberSetting cellSize = addSetting(new NumberSetting("Lattice Cell", "World-fixed grid spacing in blocks", 12, 6, 18, 1));
    public final NumberSetting radius = addSetting(new NumberSetting("Lattice Radius", "Horizontal radius in cells; bounded to avoid huge grids", 2, 1, 3, 1));
    public final NumberSetting life = addSetting(new NumberSetting("Echo Lifetime", "Seconds before a cube echo disappears", 1.5, .3, 3, .1));
    public final NumberSetting cubeSize = addSetting(new NumberSetting("Cube Size", "Cube width in blocks", .18, .06, .6, .01));
    public final NumberSetting ringRadius = addSetting(new NumberSetting("Ring Radius", "Maximum jump ring radius in blocks", 1.85, .5, 4, .05));
    private final FusionTimeline timeline = new FusionTimeline();
    private Object world, player;
    private int ox, oy, oz, px, py, pz;
    private double shifted;
    private boolean initialized;
    private Vec3d centre = Vec3d.ZERO;

    public VisualFusion() {
        super("Visual Fusion", "Vamp lattice + Wyvern motion effects, blended with Blacklist colors, glow and quality budgets", Category.VISUALS, -1);
        composition.onChange(mode -> {
            lattice.setValue(!mode.equals("Motion"));
            cubes.setValue(!mode.equals("Ambient"));
            rings.setValue(mode.equals("Motion"));
            clear();
        });
        for (var setting : List.of(primary, secondary)) setting.visibleWhen(() -> !theme.getValue());
        cellSize.visibleWhen(lattice::getValue); radius.visibleWhen(lattice::getValue);
        life.visibleWhen(cubes::getValue); cubeSize.visibleWhen(cubes::getValue);
        ringRadius.visibleWhen(rings::getValue);
    }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
    @Override public String effectName() { return "Visual Fusion"; }
    @Override public void onEnable() { clear(); }
    @Override public void onDisable() { clear(); }
    @Override public void clear() { timeline.clear(); world = null; player = null; initialized = false; }

    @Override public void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) { clear(); return; }
        if (client.isPaused()) return;
        if (world != client.world || player != client.player) { clear(); world = client.world; player = client.player; }
        if (EffectBudgets.quality == PostEffects.Quality.Off) { timeline.clear(); return; }
        centre = client.player.getEntityPos();
        timeline.tick(centre.x, centre.y, centre.z, VisualClock.tickTime(), client.player.isOnGround(),
                cubes.getValue(), rings.getValue(), EffectBudgets.detailLimit(96), life.getValue());
        int step = cellSize.getValue().intValue();
        int nx = FusionTimeline.snap(centre.x, step), ny = FusionTimeline.snap(centre.y, step), nz = FusionTimeline.snap(centre.z, step);
        if (!initialized || nx != ox || ny != oy || nz != oz) {
            px = initialized ? ox : nx; py = initialized ? oy : ny; pz = initialized ? oz : nz;
            ox = nx; oy = ny; oz = nz;
            shifted = initialized ? VisualClock.tickTime() : VisualClock.tickTime() - 1;
            initialized = true;
        }
    }
    @Override public void prepare(float partial, CameraRenderState camera) { }
    @Override public boolean glowing() { return isRuntimeActive() && bloom.getValue() && EffectBudgets.quality != PostEffects.Quality.Off && initialized
            && (lattice.getValue() || cubes.getValue() && !timeline.cubes().isEmpty() || rings.getValue() && !timeline.rings().isEmpty()); }

    @Override public void render(Render3D render, boolean glowPass) {
        if (!isRuntimeActive() || !initialized || EffectBudgets.quality == PostEffects.Quality.Off || glowPass && !bloom.getValue()) return;
        double now = VisualClock.time();
        int a = theme.getValue() ? Theme.accent : primary.getValue();
        int b = theme.getValue() ? Theme.secondary : secondary.getValue();
        double alpha = opacity.getValue() * (glowPass ? .45 : 1);
        double line = glowPass ? .055 : .018;
        if (lattice.getValue()) {
            double t = Math.clamp((now - shifted) / .25, 0, 1);
            if (t < 1) grid(render, px, py, pz, a, b, alpha * (1 - t) * .45, line);
            grid(render, ox, oy, oz, a, b, alpha * t * .45, line);
        }
        if (cubes.getValue()) for (var mark : timeline.cubes()) {
            double age = Math.max(0, now - mark.born());
            double fade = FusionTimeline.fade(age, life.getValue());
            double size = cubeSize.getValue() * (1 + age * .3);
            int c = ColorUtil.alpha(ColorUtil.mix(a, b, Math.clamp(age / life.getValue(), 0, 1)), alpha * fade);
            cube(render, mark.x(), mark.y() + age * .12, mark.z(), size, line, c);
        }
        if (rings.getValue()) for (var mark : timeline.rings()) {
            double age = Math.max(0, now - mark.born()), progress = Math.clamp(age / 1.85, 0, 1);
            double r = ringRadius.getValue() * (1 - Math.pow(1 - progress, 3));
            int c = ColorUtil.alpha(a, alpha * FusionTimeline.fade(age, 1.85));
            ring(render, mark.x(), mark.y(), mark.z(), r, line * 1.4, c, ColorUtil.alpha(b, alpha * FusionTimeline.fade(age, 1.85)));
            ring(render, mark.x(), mark.y() + .015, mark.z(), r * .82, line, c, c);
        }
    }

    private void grid(Render3D render, int x, int y, int z, int a, int b, double opacity, double width) {
        if (opacity < .001) return;
        int r = Math.min(radius.getValue().intValue(), EffectBudgets.enhanced() ? 3 : 1);
        int cell = cellSize.getValue().intValue(), c1 = ColorUtil.alpha(a, opacity), c2 = ColorUtil.alpha(b, opacity);
        for (int j = -1; j <= 1; j++) for (int i = -r; i <= r; i++) {
            render.ribbon(x - r * cell, y + j * cell, z + i * cell, x + r * cell, y + j * cell, z + i * cell, width, width, c1, c2);
            render.ribbon(x + i * cell, y + j * cell, z - r * cell, x + i * cell, y + j * cell, z + r * cell, width, width, c1, c2);
        }
        for (int i = -r; i <= r; i++) for (int k = -r; k <= r; k++)
            render.ribbon(x + i * cell, y - cell, z + k * cell, x + i * cell, y + cell, z + k * cell, width, width, c1, c2);
    }
    private static void cube(Render3D render, double x, double y, double z, double size, double width, int color) {
        double h = size / 2;
        for (int side = -1; side <= 1; side += 2) {
            for (int other = -1; other <= 1; other += 2) {
                render.ribbon(x - h, y + side * h, z + other * h, x + h, y + side * h, z + other * h, width, width, color, color);
                render.ribbon(x + side * h, y - h, z + other * h, x + side * h, y + h, z + other * h, width, width, color, color);
                render.ribbon(x + side * h, y + other * h, z - h, x + side * h, y + other * h, z + h, width, width, color, color);
            }
        }
    }
    private static void ring(Render3D render, double x, double y, double z, double radius, double width, int a, int b) {
        int segments = EffectBudgets.enhanced() ? 48 : 24;
        for (int i = 0; i < segments; i++) {
            double p = i * Math.PI * 2 / segments, q = (i + 1) * Math.PI * 2 / segments;
            render.ribbon(x + Math.cos(p) * radius, y, z + Math.sin(p) * radius,
                    x + Math.cos(q) * radius, y, z + Math.sin(q) * radius, width, width,
                    ColorUtil.mix(a, b, (Math.sin(p) + 1) / 2), ColorUtil.mix(a, b, (Math.sin(q) + 1) / 2));
        }
    }
}
