/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.loader;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public interface WalkChoreography
extends AutoCloseable {
    public float[] pose(String var1, float var2, PlayerEntityModel var3, PlayerEntityRenderState var4);

    @Override
    default public void close() {
    }
}

