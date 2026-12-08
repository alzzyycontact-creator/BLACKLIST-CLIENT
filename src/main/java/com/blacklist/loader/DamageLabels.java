/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.loader;

import java.util.function.Predicate;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public interface DamageLabels
extends AutoCloseable {
    public void clear();

    public void bind(Object var1, Object var2);

    public void attack(LivingEntity var1);

    public void damage(ClientWorld var1, PlayerEntity var2, EntityDamageS2CPacket var3, boolean var4, boolean var5, Predicate<Entity> var6);

    public void animation(ClientWorld var1, EntityAnimationS2CPacket var2, Predicate<Entity> var3);

    public void tick(ClientWorld var1, PlayerEntity var2, boolean var3, boolean var4, double var5, Predicate<Entity> var7);

    public void prepare(CameraRenderState var1, double var2, boolean var4, int var5);

    public void render(MatrixStack var1, CameraRenderState var2, Object var3);

    public void endFrame();

    @Override
    default public void close() {
        this.clear();
    }
}

