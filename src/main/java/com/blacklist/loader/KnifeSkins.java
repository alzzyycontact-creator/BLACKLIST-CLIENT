/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Hand
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.loader.KnifeKind;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public interface KnifeSkins
extends AutoCloseable {
    public void clear();

    public void forgetSwaps();

    public void tick(ClientPlayerEntity var1);

    public boolean available(KnifeKind var1);

    public boolean inspect(Hand var1, double var2, double var4);

    public boolean render(AbstractClientPlayerEntity var1, Hand var2, ItemStack var3, float var4, float var5, float var6, MatrixStack var7, OrderedRenderCommandQueue var8, int var9, Look var10);

    public void reload();

    @Override
    default public void close() {
        this.clear();
    }

    public record Look(KnifeKind kind, int finish, float scale, float x, float y, float z, boolean idle, boolean glint) {
    }
}

