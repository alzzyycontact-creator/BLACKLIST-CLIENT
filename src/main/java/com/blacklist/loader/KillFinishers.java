/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.loader;

import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public interface KillFinishers
extends AutoCloseable {
    public void clear();

    public void track(ClientWorld var1, ClientPlayerEntity var2, int var3);

    default void attack(Entity target) {}

    public void damage(EntityDamageS2CPacket var1);

    public void entityEvent(EntityStatusS2CPacket var1, Options var2);

    public void tick();

    public void endFrame();

    public void prepare(CameraRenderState var1, double var2);

    public boolean hasFinishers();

    public void tag(Entity var1, EntityRenderState var2);

    public boolean replaces(EntityRenderState var1, Object var2, int var3);

    public boolean glowing();

    public void render(Render3D var1, MatrixStack var2, RenderBatch var3, boolean var4);

    @Override
    default public void close() {
        this.clear();
    }

    public record Options(String style, String colors, int primary, int secondary, boolean bloom, boolean sound, double volume, double distance) {
    }
}

