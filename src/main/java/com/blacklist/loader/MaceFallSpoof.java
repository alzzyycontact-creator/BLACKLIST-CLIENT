/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;

public interface MaceFallSpoof
extends AutoCloseable {
    public void beforeAttack(MinecraftClient var1, Entity var2, String var3, String var4, String var5, double var6, double var8, float var10);

    @Override
    default public void close() {
    }
}

