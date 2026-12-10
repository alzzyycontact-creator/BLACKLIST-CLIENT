/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.Framebuffer
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.SkyShader;
import net.minecraft.client.gl.Framebuffer;

public interface BlacklistSkyPass
extends AutoCloseable {
    public void clear();

    public void suspend();

    public boolean available(String var1);

    public boolean render(Framebuffer var1, String var2, SkyShader var3);

    public int horizon(String var1, int var2, float var3);

    @Override
    default public void close() {
        this.clear();
    }
}

