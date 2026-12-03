/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.Framebuffer
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.CustomSky;
import net.minecraft.client.gl.Framebuffer;

public interface CustomSkyPass
extends AutoCloseable {
    public boolean available(String var1);

    public void requestRetry();

    public void beginFrame(boolean var1);

    public boolean render(Framebuffer var1, CustomSky var2);

    @Override
    public void close();
}

