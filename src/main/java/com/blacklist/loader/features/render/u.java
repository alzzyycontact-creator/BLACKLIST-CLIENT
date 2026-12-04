/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.DamageLabels
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.VisualClock
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.DamageLabels;
import com.blacklist.loader.features.render.gr;
import com.blacklist.loader.features.render.ww;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.VisualClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Predicate;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class u
implements DamageLabels {
    private final ww d = new ww(21463920019784013L);
    private final HashMap<LivingEntity, Double> Q = new HashMap();
    private gr D;
    private Object s;
    private Object n;
    private Vec3d l;

    public void clear() {
        this.d.clear();
        this.Q.clear();
        this.n = null;
        this.s = null;
        this.l = null;
        if (this.D != null) {
            this.D.close();
            this.D = null;
        }
    }

    public void bind(Object object, Object object2) {
        if (this.s != object || this.n != object2) {
            this.clear();
            this.s = object;
            this.n = object2;
        }
    }

    public void attack(LivingEntity livingEntity) {
        this.d.a(livingEntity.getId(), livingEntity, livingEntity.getHealth(), VisualClock.tickTime());
    }

    public void damage(ClientWorld clientWorld, PlayerEntity playerEntity, EntityDamageS2CPacket entityDamageS2CPacket, boolean bl, boolean bl2, Predicate<Entity> predicate) {
        LivingEntity livingEntity;
        Entity entity;
        block5: {
            block4: {
                entity = clientWorld.getEntityById(entityDamageS2CPacket.entityId());
                if (!(entity instanceof LivingEntity)) break block4;
                livingEntity = (LivingEntity)entity;
                if (entity != playerEntity || bl) break block5;
            }
            return;
        }
        Entity entity2 = entityDamageS2CPacket.createDamageSource(clientWorld).getAttacker();
        if (entity == playerEntity || entity2 == playerEntity || bl2 && predicate.test(entity2)) {
            this.d.a(entity.getId(), entity, livingEntity.getHealth(), VisualClock.tickTime());
        }
    }

    public void animation(ClientWorld clientWorld, EntityAnimationS2CPacket entityAnimationS2CPacket, Predicate<Entity> predicate) {
        LivingEntity livingEntity;
        if (entityAnimationS2CPacket.getAnimationId() != 0 && entityAnimationS2CPacket.getAnimationId() != 3) {
            return;
        }
        Entity entity = clientWorld.getEntityById(entityAnimationS2CPacket.getEntityId());
        if (entity instanceof LivingEntity && predicate.test(livingEntity = (LivingEntity)entity) && (this.Q.size() < 128 || this.Q.containsKey(livingEntity))) {
            this.Q.put(livingEntity, VisualClock.tickTime() + 2.5);
        }
    }

    public void tick(ClientWorld clientWorld, PlayerEntity playerEntity, boolean bl, boolean bl2, double d2, Predicate<Entity> predicate) {
        Vec3d vec3d = playerEntity.getEntityPos();
        if (this.l != null && vec3d.squaredDistanceTo(this.l) > 256.0) {
            this.clear();
            this.s = clientWorld;
            this.n = playerEntity;
        }
        this.l = vec3d;
        double d3 = VisualClock.tickTime();
        this.Q.entrySet().removeIf(entry -> d3 > (Double)entry.getValue() || ((LivingEntity)entry.getKey()).isRemoved());
        this.d.x(d3, object -> ((Entity)object).isRemoved());
        for (Entity entity : clientWorld.getEntities()) {
            boolean bl3 = false;
            if (!(entity instanceof LivingEntity)) continue;
            LivingEntity livingEntity = (LivingEntity)entity;
            if (entity.isRemoved() || entity.squaredDistanceTo(playerEntity) > 64.0) continue;
            LivingEntity livingEntity2 = livingEntity.getAttacker();
            if (livingEntity2 == null) {
                livingEntity2 = livingEntity.getAttackingPlayer();
            }
            boolean bl4 = entity == playerEntity ? bl : (bl3 = livingEntity2 == playerEntity);
            if (entity != playerEntity && bl2 && !(bl3 |= predicate.test(livingEntity2))) {
                for (LivingEntity livingEntity3 : this.Q.keySet()) {
                    if (!(entity.squaredDistanceTo(livingEntity3) <= 16.0)) continue;
                    bl3 = true;
                    break;
                }
            }
            if (entity == playerEntity && !bl) {
                this.d.f(entity.getId());
            }
            Vec3d vec3d2 = entity.getEntityPos();
            this.d.W(entity.getId(), entity, livingEntity.getHealth(), vec3d2.x, vec3d2.y, vec3d2.z, livingEntity.getHeight(), bl3, d3, d2);
        }
    }

    public void prepare(CameraRenderState cameraRenderState, double d2, boolean bl, int n2) {
        if (this.D == null) {
            this.D = new gr();
        }
        ArrayList<gr.s> arrayList = new ArrayList<gr.s>();
        double d3 = VisualClock.time();
        Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)cameraRenderState.orientation);
        double d4 = Math.max(0.01, (double)Math.abs(RenderFrameContext.projection().m11()));
        double d5 = Math.max(1, MinecraftClient.getInstance().getWindow().getScaledHeight());
        for (ww.t t2 : this.d.u(d3)) {
            double d6;
            double d7;
            double d8 = t2.t() - cameraRenderState.pos.x;
            double d9 = d8 * (double)vector3f.x + (d7 = t2.G() - cameraRenderState.pos.y) * (double)vector3f.y + (d6 = t2.Z() - cameraRenderState.pos.z) * (double)vector3f.z;
            if (d9 <= 0.05) continue;
            int n3 = bl ? n2 : ww.e(t2.F());
            double d10 = 0.5 * d9 / (d5 * d4 * 0.01890625);
            arrayList.add(new gr.s(t2.U(), t2.t(), t2.G(), t2.Z(), d10 * d2 * t2.l(), ColorUtil.alpha((int)n3, (double)t2.T())));
        }
        this.D.J(arrayList, cameraRenderState);
    }

    public void render(MatrixStack matrixStack, CameraRenderState cameraRenderState, Object object) {
        if (this.D != null && this.s == object) {
            this.D.L(matrixStack, cameraRenderState, true);
        }
    }

    public void endFrame() {
        if (this.D != null) {
            this.D.endFrame();
        }
    }
}

