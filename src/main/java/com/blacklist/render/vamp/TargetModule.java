package com.blacklist.render.vamp;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/** Your reticle image fades in on players you look near, and fades out when you look away. */
final class TargetModule extends VisualModule {
    private static final Sprite RETICLE = Sprite.load("/assets/blacklist-client/textures/visuals/reticle.png", 64);

    private final Map<Integer, Double> alpha = new HashMap<>();
    private long last = System.nanoTime();

    @Override public void reset() { alpha.clear();last=System.nanoTime(); }

    TargetModule() {
        super("Target Reticle", "Reticle image fades in on players you look at.");
        bool("Players", true);
        bool("Mobs", false);
        num("Range", 40, 5, 100, 1);
        num("Angle", 18, 3, 60, 1);   // how close to the crosshair (degrees) counts as "looking near"
        num("Size", 1.0, 0.4, 3, 0.05);
        num("Opacity", 0.9, 0.1, 1, 0.05);
        num("Fade Speed", 8, 2, 30, 1);
        bool("Rotate", true);
        num("Rotate Speed", 1.0, 0.1, 5, 0.1);
        req("Rotate Speed", "Rotate");
        bool("Pulse", true);
        color(255, 70, 100);
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        long n = System.nanoTime();
        double dt = Math.min(0.1, (n - last) / 1e9);
        last = n;

        double range = v("Range"), maxAngle = Math.toRadians(v("Angle"));
        double k = 1 - Math.exp(-v("Fade Speed") * dt);
        Vec3d look = me.getRotationVec(pt);
        boolean players = b("Players"), mobs = b("Mobs");
        List<Entity> list = level.getOtherEntities((Entity) null, me.getBoundingBox().expand(range),
                e -> e != me && e instanceof LivingEntity && !e.isInvisible() && (e instanceof PlayerEntity ? players : mobs));

        Set<Integer> seen = new HashSet<>();
        for (Entity e : list) {
            Vec3d eye = e.getCameraPosVec(pt);
            double cx = eye.x, cz = eye.z, cy = eye.y - e.getStandingEyeHeight() + e.getHeight() * 0.5;
            double dx = cx - Gfx.cx, dy = cy - Gfx.cy, dz = cz - Gfx.cz;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 1.0 || dist > range) continue;
            double cos = (look.x * dx + look.y * dy + look.z * dz) / dist;
            double ang = Math.acos(Math.max(-1, Math.min(1, cos)));
            double target = ang <= maxAngle ? 1 : 0;
            double cur = alpha.getOrDefault(e.getId(), 0.0);
            cur += (target - cur) * k;
            alpha.put(e.getId(), cur);
            seen.add(e.getId());
            if (cur < 0.02) continue;

            // put the reticle slightly in front of the body, facing the camera
            double push = e.getWidth() * 0.6 + 0.25;
            double px = cx - dx / dist * push, py = cy - dy / dist * push, pz = cz - dz / dist * push;
            Vec3d[] ax = Fx.axes(px, py, pz);
            double half = v("Size") * 0.5 * Math.max(1.0, e.getHeight()) * (b("Pulse") ? 1 + 0.06 * Math.sin(t * 4) : 1);
            double rot = b("Rotate") ? t * v("Rotate Speed") * 1.2 : 0;
            RETICLE.draw(px, py, pz, ax[0], ax[1], half, rot, rgb(0), v("Opacity") * cur);
        }
        // entities that left range or vanished: fade the bookkeeping out
        Iterator<Map.Entry<Integer, Double>> it = alpha.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Double> en = it.next();
            if (!seen.contains(en.getKey())) it.remove();
        }
    }
}
