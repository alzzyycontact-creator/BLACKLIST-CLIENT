/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.loader;

import com.blacklist.render.Render3D;
import com.blacklist.render.emote.EmoteCatalog;
import java.util.function.DoubleSupplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public interface EmotePlayback
extends AutoCloseable {
    public boolean play(EmoteCatalog.Entry var1, int var2, boolean var3, DoubleSupplier var4);

    public boolean startIdle(EmoteCatalog.Entry var1);

    public boolean emoting();

    public boolean playing();

    public boolean idle();

    public String label();

    public void tick();

    public void stop(String var1);

    public void end(String var1);

    public void extract(PlayerEntityRenderState var1, float var2, boolean var3, boolean var4);

    public void clearProps();

    public void prepareProps(float var1, boolean var2);

    public void renderProps(Render3D var1, boolean var2);

    public boolean handProp(PlayerEntityModel var1, PlayerEntityRenderState var2, MatrixStack var3, OrderedRenderCommandQueue var4, int var5);

    @Override
    default public void close() {
        this.end("feature closed");
        this.clearProps();
    }
}

