/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.loader.TriggerAim
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.InteractionGeometry;
import com.blacklist.loader.TriggerAim;
import com.blacklist.loader.features.gameplay.g;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class n
implements TriggerAim {
    private final g l = new g();

    public Entity target(ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, boolean bl) {
        Vec3d vec3d;
        double d2;
        Vec3d vec3d2;
        Vec3d vec3d3 = clientPlayerEntity.getEyePos();
        Entity entity = n.y(clientPlayerEntity, vec3d3, vec3d2 = clientPlayerEntity.getRotationVector(), d2 = clientPlayerEntity.getEntityInteractionRange(), clientWorld.getOtherEntities(clientPlayerEntity, new Box(vec3d3, vec3d = vec3d3.add(vec3d2.multiply(d2))).expand(1.0)));
        return this.valid(entity, clientPlayerEntity, clientWorld, bl) ? entity : null;
    }

    public boolean valid(Entity entity, ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, boolean bl) {
        LivingEntity livingEntity;
        return entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).isAlive() && !entity.isRemoved() && entity.getEntityWorld() == clientWorld && entity != clientPlayerEntity && (!bl || entity instanceof PlayerEntity);
    }

    public boolean ready(Entity entity, long l5, int n2) {
        return this.l.j(entity, l5, n2);
    }

    public void completed(Entity entity, long l5) {
        this.l.E(entity, l5);
    }

    public void clear() {
        this.l.clear();
    }

    private static Entity y(Entity entity, Vec3d vec3d, Vec3d vec3d2, double d2, Iterable<Entity> iterable) {
        Entity entity2 = null;
        double d3 = d2 * d2 + 1.0E-7;
        for (Entity entity3 : iterable) {
            double d4;
            Box box;
            Optional optional;
            if (entity3 == entity || !entity3.canHit() || entity3.isSpectator() || entity3.isRemoved() || entity3.getRootVehicle() == entity.getRootVehicle() || (optional = InteractionGeometry.hit((Vec3d)vec3d, (Vec3d)vec3d2, (Box)(box = entity3.getBoundingBox().expand(entity3.getTargetingMargin())), (double)d2)).isEmpty() || !((d4 = vec3d.squaredDistanceTo((Vec3d)optional.get())) < d3)) continue;
            entity2 = entity3;
            d3 = d4;
        }
        return entity2;
    }
}

