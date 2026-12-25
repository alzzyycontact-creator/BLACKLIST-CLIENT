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

    private final ModeSetting style = this.addSetting(new ModeSetting("Style", "Hat shape", "Party", "Party", "Crown", "Top Hat"));
    private final ColorSetting color = this.addSetting(new ColorSetting("Hat Color", "Main hat / accent color", 0xFFAA6DEF));
    private final BooleanSetting self = this.addSetting(new BooleanSetting("On Self", "Draw the hat on yourself", true));
    private final BooleanSetting others = this.addSetting(new BooleanSetting("On Players", "Draw hats on other players", true));
    private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Hat radius", 0.42, 0.2, 0.8, 0.02));
    private final NumberSetting height = this.addSetting(new NumberSetting("Height", "Hat height", 0.5, 0.15, 1.0, 0.02));

    public PartyHat() {
        super("Party Hat", "Cosmetic hats: party cone, crown or top hat", Category.VISUALS, -1);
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
        String shape = this.style.getValue();
        if ("Crown".equals(shape)) {
            this.band(render, pos.x, baseY, pos.z, rad, 0.22, accent == 0 ? GOLD : GOLD);
            this.band(render, pos.x, baseY + 0.10, pos.z, rad + 0.012, 0.05, accent);
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2.0 * i / 8.0;
                double sx = pos.x + Math.cos(angle) * rad * 0.82;
                double sz = pos.z + Math.sin(angle) * rad * 0.82;
                this.cone(render, sx, baseY + 0.20, sz, rad * 0.24, 0.17, i % 2 == 0 ? GOLD : GOLD_LIGHT, i % 2 == 0 ? GOLD : GOLD_LIGHT, 6);
            }
        } else if ("Top Hat".equals(shape)) {
            this.ring(render, pos.x, baseY, pos.z, rad * 0.62, rad * 1.28, BLACK, 16);
            this.band(render, pos.x, baseY, pos.z, rad * 0.78, h, BLACK);
            this.band(render, pos.x, baseY, pos.z, rad * 0.795, 0.10, accent);
            this.cap(render, pos.x, baseY + h, pos.z, rad * 0.78, BLACK, 16);
        } else {
            this.cone(render, pos.x, baseY, pos.z, rad, h, accent, WHITE, 12);
            this.cone(render, pos.x, baseY + h, pos.z, rad * 0.34, h * 0.24, WHITE, accent, 8);
        }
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
        int segments = 16;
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
