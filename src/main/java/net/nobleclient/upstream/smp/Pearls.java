/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Math;
import java.lang.Object;
import net.minecraft.data.loottable.vanilla.VanillaChestLootTableGenerator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.nobleclient.upstream.smp.Aim;
import net.nobleclient.upstream.smp.Nav;

final class Pearls {
    Pearls() {
    }

    static Flight fly(World w, Vec3d pos, Vec3d v, Entity owner, Box avoid) {
        for (int tick = 1; tick <= 120; ++tick) {
            v = new Vec3d(v.x, v.y - 0.03, v.z).multiply(0.99);
            Vec3d next = pos.add(v);
            if (avoid != null && avoid.raycast(pos, next).isPresent()) {
                return null;
            }
            BlockHitResult hit = w.raycast(new RaycastContext(pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, owner));
            if (hit.getType() == HitResult.Type.BLOCK) {
                return new Flight(hit, tick);
            }
            pos = next;
            if (!(pos.y < (double)w.getBottomY())) continue;
            return null;
        }
        return null;
    }

    static Flight land(PlayerEntity p, float yaw, float pitch, Box avoid) {
        float yr = yaw * ((float)Math.PI / 180);
        float xr = pitch * ((float)Math.PI / 180);
        Vec3d v = new Vec3d((double)(-MathHelper.sin((double)yr) * MathHelper.cos((double)xr)), (double)(-MathHelper.sin((double)xr)), (double)(MathHelper.cos((double)yr) * MathHelper.cos((double)xr))).normalize().multiply(1.5);
        Vec3d m = p.getVelocity();
        v = v.add(m.x, p.isOnGround() ? 0.0 : m.y, m.z);
        return Pearls.fly(p.getEntityWorld(), new Vec3d(p.getX(), p.getEyeY() - 0.1, p.getZ()), v, (Entity)p, avoid);
    }

    static Flight predict(EnderPearlEntity pearl) {
        return Pearls.fly(pearl.getEntityWorld(), pearl.getEntityPos(), pearl.getVelocity(), (Entity)pearl, null);
    }

    static Vec3d safeGround(World w, BlockHitResult hit) {
        BlockPos at = hit.getBlockPos().offset(hit.getSide());
        Vec3d spot = hit.getPos();
        for (int k = 0; k <= 3; ++k) {
            BlockPos feet = at.down(k);
            if (!Nav.bodySafe(w, spot.x, feet.getY(), spot.z, 1.3)) {
                return null;
            }
            if (!Nav.passable((BlockView)w, feet)) {
                return null;
            }
            if (!Nav.solid((BlockView)w, feet.down())) continue;
            return Nav.standable((BlockView)w, feet) ? Vec3d.ofBottomCenter((Vec3i)feet) : null;
        }
        return null;
    }

    static float[] escape(PlayerEntity p, Entity enemy, Vec3d enemyLanding, double minFar) {
        float away = Aim.angles(enemy.getEntityPos(), p.getEntityPos())[0];
        Box avoid = enemy.getBoundingBox().expand(1.6);
        float[] best = null;
        double bestScore = -1.7976931348623157E308;
        for (int turn = -105; turn <= 105; turn += 15) {
            for (int pitch = -45; pitch <= 0; pitch += 5) {
                Vec3d g;
                Flight f = Pearls.land(p, away + (float)turn, pitch, avoid);
                Vec3d VanillaChestLootTableGenerator = g = f == null ? null : Pearls.safeGround(p.getEntityWorld(), f.hit());
                if (g == null) continue;
                double far = g.distanceTo(enemy.getEntityPos());
                if (enemyLanding != null) {
                    far = Math.min((double)far, (double)g.distanceTo(enemyLanding));
                }
                if (far < minFar) continue;
                double turnNeeded = Math.abs((float)MathHelper.wrapDegrees((float)(away + (float)turn - p.getYaw()))) + Math.abs((float)((float)pitch - p.getPitch()));
                double score = Math.min((double)far, (double)(minFar + 8.0)) - (double)f.ticks() * 0.15 - (double)Math.abs((int)turn) * 0.03 - Math.max((double)0.0, (double)(p.getY() - g.y)) * 0.8 - turnNeeded * 0.02;
                if (!(score > bestScore)) continue;
                bestScore = score;
                best = new float[]{away + (float)turn, pitch};
            }
        }
        return best;
    }

    static float[] chaseTo(PlayerEntity p, Vec3d spot, Box avoid) {
        float toward = Aim.angles(p.getEntityPos(), spot)[0];
        float[] best = null;
        double bestErr = 2.5;
        for (int turn = -12; turn <= 12; turn += 3) {
            for (float pitch = -45.0f; pitch <= 15.0f; pitch += 2.5f) {
                double err;
                Vec3d g;
                Flight f = Pearls.land(p, toward + (float)turn, pitch, avoid);
                Vec3d VanillaChestLootTableGenerator = g = f == null ? null : Pearls.safeGround(p.getEntityWorld(), f.hit());
                if (g == null || !((err = Math.abs((double)(g.distanceTo(spot) - 3.0))) < bestErr)) continue;
                bestErr = err;
                best = new float[]{toward + (float)turn, pitch};
            }
        }
        return best;
    }

    record Flight(BlockHitResult hit, int ticks) {
    }
}
