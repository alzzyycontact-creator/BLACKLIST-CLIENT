package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Cosmetic hats for players: striped party cone with pom-pom, a golden
 * crown, or a top hat with a coloured band. Drawn in world space through
 * the shared Render3D batch, independently of the streamed headwear set.
 */
public final class PartyHat extends Module {
    private static final int GOLD = 0xFFFFC94D;
    private static final int GOLD_LIGHT = 0xFFFFE29A;
    private static final int BLACK = 0xFF17171C;
    private static final int WHITE = 0xFFFFFFFF;

    private static PartyHat instance;
    private static boolean registered;

    private final ModeSetting style = this.addSetting(new ModeSetting("Style", "Hat shape", "Party", "Party", "Crown", "Top Hat", "Halo", "Cap"));
    private final ColorSetting color = this.addSetting(new ColorSetting("Hat Color", "Main hat / accent color", 0xFFAA6DEF));
    private final BooleanSetting self = this.addSetting(new BooleanSetting("On Self", "Draw the hat on yourself", true));
    private final BooleanSetting others = this.addSetting(new BooleanSetting("On Players", "Draw hats on other players", true));
    private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Hat radius", 0.42, 0.2, 0.8, 0.02));
    private final NumberSetting height = this.addSetting(new NumberSetting("Height", "Hat height", 0.5, 0.15, 1.0, 0.02));

    public PartyHat() {
        super("Party Hat", "Cosmetic hats: party cone, golden crown, top hat, halo ring or cap", Category.VISUALS, -1);
        instance = this;
        if (!registered) {
            registered = true;
            WorldRenderEvents.END_MAIN.register(PartyHat::render);
        }
    }

    public static PartyHat getInstance() {
        return instance;
    }

    private static void render(WorldRenderContext ctx) {
        PartyHat hat = instance;
        if (hat == null || !hat.isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        RenderBatch batch = new RenderBatch();
        try {
            Render3D render = new Render3D(ctx.matrices(), batch, ctx.worldState().cameraRenderState);
            for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
                boolean isSelf = player == mc.player;
                if (isSelf && !Boolean.TRUE.equals(hat.self.getValue())) continue;
                if (!isSelf && !Boolean.TRUE.equals(hat.others.getValue())) continue;
                hat.drawHat(render, player);
            }
            batch.draw();
        } catch (RuntimeException error) {
            BlacklistLog.once("PartyHat", "Hat rendering failed; hats hidden this frame", error);
        } finally {
            batch.close();
        }
    }

    private void drawHat(Render3D render, AbstractClientPlayerEntity player) {
        Vec3d pos = player.getEntityPos();
        double baseY = pos.y + player.getEyeHeight(player.getPose()) + 0.16;
        double rad = this.size.getValue();
        double h = this.height.getValue();
        int accent = this.color.getValue();
        if (accent == 0) accent = 0xFFAA6DEF;
        String shape = this.style.getValue();
        if ("Crown".equals(shape)) {
            this.band(render, pos.x, baseY, pos.z, rad, 0.24, GOLD);
            this.band(render, pos.x, baseY + 0.19, pos.z, rad + 0.012, 0.055, accent);
            this.cap(render, pos.x, baseY + 0.04, pos.z, rad * 0.92, 0xFF8A6414, 24);
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2.0 * i / 8.0;
                double sx = pos.x + Math.cos(angle) * rad * 0.82;
                double sz = pos.z + Math.sin(angle) * rad * 0.82;
                int tip = i % 2 == 0 ? GOLD : GOLD_LIGHT;
                this.cone(render, sx, baseY + 0.22, sz, rad * 0.24, 0.20, tip, tip, 8);
                this.sphere(render, sx, baseY + 0.45, sz, rad * 0.13, accent);
            }
        } else if ("Top Hat".equals(shape)) {
            this.ring(render, pos.x, baseY, pos.z, rad * 0.60, rad * 1.38, BLACK, 28);
            this.band(render, pos.x, baseY, pos.z, rad * 0.74, h * 1.15, BLACK);
            this.band(render, pos.x, baseY + 0.02, pos.z, rad * 0.755, 0.10, accent);
            this.cap(render, pos.x, baseY + h * 1.15, pos.z, rad * 0.74, BLACK, 28);
            this.ring(render, pos.x, baseY + h * 1.15, pos.z, rad * 0.70, rad * 0.745, GOLD, 28);
        } else if ("Halo".equals(shape)) {
            double bob = Math.sin(System.currentTimeMillis() / 160.0 + player.getId() * 1.7) * 0.03;
            double hy = baseY + 0.34 + bob;
            int light = shade(accent, 0.45);
            this.band(render, pos.x, hy, pos.z, rad * 0.80, 0.035, light);
            this.band(render, pos.x, hy + 0.035, pos.z, rad * 0.80, 0.02, WHITE);
            this.ring(render, pos.x, hy + 0.055, pos.z, rad * 0.74, rad * 0.80, light, 28);
            this.ring(render, pos.x, hy, pos.z, rad * 0.74, rad * 0.80, shade(accent, -0.15), 28);
        } else if ("Cap".equals(shape)) {
            this.hemisphere(render, pos.x, baseY + 0.02, pos.z, rad * 1.02, accent);
            this.band(render, pos.x, baseY + 0.02, pos.z, rad * 1.02, 0.045, shade(accent, -0.2));
            double yawRad = Math.toRadians(player.getYaw());
            double fx = -Math.sin(yawRad), fz = Math.cos(yawRad);
            double rx = fz, rz = -fx;
            double cx = pos.x + fx * rad * 0.55, cz = pos.z + fz * rad * 0.55;
            double by = baseY + 0.10;
            Vec3d center = new Vec3d(cx, by, cz);
            int segs = 10;
            for (int i = 0; i < segs; i++) {
                double a1 = Math.toRadians(-58.0 + 116.0 * i / segs);
                double a2 = Math.toRadians(-58.0 + 116.0 * (i + 1) / segs);
                Vec3d p1 = new Vec3d(cx + (fx * Math.cos(a1) + rx * Math.sin(a1)) * rad * 1.15,
                        by - Math.abs(Math.sin(a1)) * 0.05, cz + (fz * Math.cos(a1) + rz * Math.sin(a1)) * rad * 1.15);
                Vec3d p2 = new Vec3d(cx + (fx * Math.cos(a2) + rx * Math.sin(a2)) * rad * 1.15,
                        by - Math.abs(Math.sin(a2)) * 0.05, cz + (fz * Math.cos(a2) + rz * Math.sin(a2)) * rad * 1.15);
                this.quad(render, center, p1, p2, p2, shade(accent, -0.12));
            }
            this.sphere(render, pos.x, baseY + rad * 1.02 + 0.02, pos.z, rad * 0.16, shade(accent, 0.3));
        } else {
            this.cone(render, pos.x, baseY, pos.z, rad, h, accent, shade(accent, 0.38), 24);
            this.band(render, pos.x, baseY, pos.z, rad * 1.005, 0.055, shade(accent, -0.28));
            this.sphere(render, pos.x, baseY + h + rad * 0.10, pos.z, rad * 0.36, WHITE);
        }
    }

    private void sphere(Render3D render, double cx, double cy, double cz, double rad, int color) {
        this.ball(render, cx, cy, cz, rad, color, Math.PI);
    }

    private void hemisphere(Render3D render, double cx, double cy, double cz, double rad, int color) {
        this.ball(render, cx, cy, cz, rad, color, Math.PI / 2.0);
    }

    private void ball(Render3D render, double cx, double cy, double cz, double rad, int color, double phiMax) {
        int lat = 8, lon = 16;
        for (int i = 0; i < lat; i++) {
            double p1 = phiMax * i / lat, p2 = phiMax * (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                double t1 = Math.PI * 2.0 * j / lon, t2 = Math.PI * 2.0 * (j + 1) / lon;
                this.quad(render,
                        ballPoint(cx, cy, cz, rad, p1, t1), ballPoint(cx, cy, cz, rad, p1, t2),
                        ballPoint(cx, cy, cz, rad, p2, t2), ballPoint(cx, cy, cz, rad, p2, t1), color);
            }
        }
    }

    private static Vec3d ballPoint(double cx, double cy, double cz, double rad, double phi, double theta) {
        return new Vec3d(cx + rad * Math.sin(phi) * Math.cos(theta), cy + rad * Math.cos(phi), cz + rad * Math.sin(phi) * Math.sin(theta));
    }

    private static int shade(int color, double f) {
        int a = (color >>> 24) & 0xFF;
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        if (f >= 0) {
            r = (int)Math.round(r + (255 - r) * f); g = (int)Math.round(g + (255 - g) * f); b = (int)Math.round(b + (255 - b) * f);
        } else {
            r = (int)Math.round(r * (1.0 + f)); g = (int)Math.round(g * (1.0 + f)); b = (int)Math.round(b * (1.0 + f));
        }
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void quad(Render3D render, Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        render.vertex(a.x, a.y, a.z, color);
        render.vertex(b.x, b.y, b.z, color);
        render.vertex(c.x, c.y, c.z, color);
        render.vertex(d.x, d.y, d.z, color);
        render.vertex(b.x, b.y, b.z, color);
        render.vertex(a.x, a.y, a.z, color);
        render.vertex(d.x, d.y, d.z, color);
        render.vertex(c.x, c.y, c.z, color);
    }

    private void cone(Render3D render, double cx, double cy, double cz, double rad, double h, int c1, int c2, int segments) {
        Vec3d apex = new Vec3d(cx, cy + h, cz);
        for (int i = 0; i < segments; i++) {
            double a1 = Math.PI * 2.0 * i / segments;
            double a2 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d p1 = new Vec3d(cx + Math.cos(a1) * rad, cy, cz + Math.sin(a1) * rad);
            Vec3d p2 = new Vec3d(cx + Math.cos(a2) * rad, cy, cz + Math.sin(a2) * rad);
            int color = i % 2 == 0 ? c1 : c2;
            this.quad(render, p1, p2, apex, apex, color);
        }
    }

    private void band(Render3D render, double cx, double cy, double cz, double rad, double h, int color) {
        int segments = 24;
        for (int i = 0; i < segments; i++) {
            double a1 = Math.PI * 2.0 * i / segments;
            double a2 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d b1 = new Vec3d(cx + Math.cos(a1) * rad, cy, cz + Math.sin(a1) * rad);
            Vec3d b2 = new Vec3d(cx + Math.cos(a2) * rad, cy, cz + Math.sin(a2) * rad);
            Vec3d t1 = new Vec3d(cx + Math.cos(a1) * rad, cy + h, cz + Math.sin(a1) * rad);
            Vec3d t2 = new Vec3d(cx + Math.cos(a2) * rad, cy + h, cz + Math.sin(a2) * rad);
            this.quad(render, b1, b2, t2, t1, color);
        }
    }

    private void ring(Render3D render, double cx, double cy, double cz, double inner, double outer, int color, int segments) {
        for (int i = 0; i < segments; i++) {
            double a1 = Math.PI * 2.0 * i / segments;
            double a2 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d i1 = new Vec3d(cx + Math.cos(a1) * inner, cy, cz + Math.sin(a1) * inner);
            Vec3d i2 = new Vec3d(cx + Math.cos(a2) * inner, cy, cz + Math.sin(a2) * inner);
            Vec3d o1 = new Vec3d(cx + Math.cos(a1) * outer, cy, cz + Math.sin(a1) * outer);
            Vec3d o2 = new Vec3d(cx + Math.cos(a2) * outer, cy, cz + Math.sin(a2) * outer);
            this.quad(render, i1, i2, o2, o1, color);
        }
    }

    private void cap(Render3D render, double cx, double cy, double cz, double rad, int color, int segments) {
        Vec3d center = new Vec3d(cx, cy, cz);
        for (int i = 0; i < segments; i++) {
            double a1 = Math.PI * 2.0 * i / segments;
            double a2 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d p1 = new Vec3d(cx + Math.cos(a1) * rad, cy, cz + Math.sin(a1) * rad);
            Vec3d p2 = new Vec3d(cx + Math.cos(a2) * rad, cy, cz + Math.sin(a2) * rad);
            this.quad(render, center, p1, p2, p2, color);
        }
    }
}
