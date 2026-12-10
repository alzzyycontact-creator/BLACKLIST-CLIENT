/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.EntityTracers
 *  com.blacklist.loader.EntityTracers$Settings
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.EntityTracers;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class rj
implements EntityTracers {
    public static final EntityTracers q = new rj();

    public void draw(EntityTracers.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Camera camera = minecraftClient.gameRenderer.getCamera();
        Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)camera.getRotation());
        Vec3d vec3d = camera.getCameraPos().add((double)vector3f.x * 0.5, (double)vector3f.y * 0.5, (double)vector3f.z * 0.5);
        // A tip that follows the partial tick slides a little on every frame, which
        // reads as a shake while you run. Anchor it to the entity's ticked position
        // instead: the line then moves only when the entity actually moves.
        double d2 = ((Double)settings.range().getValue()).doubleValue();
        EspStyle espStyle = settings.style();
        try {
            for (Entity entity2 : EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, d2, (int)((Double)settings.limit().getValue()).intValue(), entity -> entity instanceof LivingEntity && (entity instanceof PlayerEntity ? (Boolean)settings.players().getValue() != false : (entity instanceof Monster ? (Boolean)settings.mobs().getValue() != false : entity instanceof AnimalEntity && (Boolean)settings.animals().getValue() != false)))) {
                int n2 = entity2 instanceof PlayerEntity ? -4221441 : (entity2 instanceof Monster ? -943189 : -7677757);
                int n3 = espStyle.color(n2, (double)minecraftClient.player.distanceTo(entity2), d2, EspStyle.health((LivingEntity)((LivingEntity)entity2)), entity2.getId());
                espStyle.line(vec3d, new Vec3d(entity2.getX(), entity2.getY() + (double)entity2.getHeight() * 0.5, entity2.getZ()), n3);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Tracer overlay failed", (Throwable)runtimeException);
        }
    }
}

