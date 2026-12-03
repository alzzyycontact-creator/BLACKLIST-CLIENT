/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 */
package com.blacklist.loader;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;

public interface BodyCurves
extends AutoCloseable {
    public static final int NONE = 0;
    public static final int SKIN = 1;
    public static final int CHEST_ARMOR = 2;
    public static final int LEGGINGS = 3;
    public static final double MIN_SIZE = 0.5;
    public static final double MAX_SIZE = 2.5;
    public static final int CHEST_UP = 0;
    public static final int CHEST_OUT = 1;
    public static final int BUTT_UP = 2;
    public static final int BUTT_OUT = 3;
    public static final int FOLLOW = 4;
    public static final int MOTION = 5;

    public void motion(PlayerLikeEntity var1, PlayerEntityRenderState var2, float var3, float var4, float var5, float[] var6);

    public Object apply(PlayerEntityModel var1, Object var2, int var3, float var4, float var5, float[] var6);

    public Object preview(ModelPart var1, ModelPart var2, ModelPart var3, PlayerEntityRenderState var4, Object var5, float var6, float var7, float var8);

    @Override
    public void close();

    public static interface Target {
        public void blacklist$boobsKind(int var1);
    }

    public static interface Wearer {
        public float blacklist$boobs();

        public void blacklist$boobs(float var1);

        public float blacklist$butt();

        public void blacklist$butt(float var1);

        public float[] blacklist$motion();
    }
}

