/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.CustomSky
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ShaderManager
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.d;
import com.blacklist.loader.features.render.ge;
import com.blacklist.loader.features.render.wd;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryStack;

public abstract class a
implements wd {
    private final RenderPipeline t;
    private boolean n;
    protected double e;
    protected double i;

    protected a(String string, String ... stringArray) {
        this.t = d.E(string, stringArray);
    }

    public final RenderPipeline g() {
        return this.t;
    }

    @Override
    public final void k(ge ge2) throws IOException {
        if (!this.n) {
            ShaderManager.check((RenderPipeline)this.t);
            this.F(ge2);
            this.n = true;
            BlacklistLog.info((String)"Sky", (String)"Shader compiled and resources ready: {}", (Object[])new Object[]{Gpu.fragmentShader((RenderPipeline)this.t)});
        }
        this.D(ge2);
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            ByteBuffer byteBuffer = memoryStack.calloc(160);
            this.D(ge2, byteBuffer);
            byteBuffer.position(0).limit(160);
            ge2.R.m(ge2, this, byteBuffer);
        }
    }

    protected void D(ge ge2) {
        this.e += ge2.l * (double)ge2.B.animationSpeed();
        this.i = (this.i + ge2.l * Math.toRadians(ge2.B.rotationSpeed())) % (Math.PI * 2);
    }

    protected void F(ge ge2) throws IOException {
    }

    public void u(RenderPass renderPass) {
    }

    protected abstract void D(ge var1, ByteBuffer var2);

    protected void l(ge ge2, ByteBuffer byteBuffer) {
        this.c(ge2, byteBuffer, 1.0f, 1.0f);
    }

    protected void c(ge ge2, ByteBuffer byteBuffer, float f2, float f3) {
        CustomSky customSky = ge2.B;
        a.r(byteBuffer, customSky.palette().zenith());
        a.r(byteBuffer, customSky.palette().horizon());
        a.d(byteBuffer, (float)this.e, (float)this.i, customSky.exposure(), customSky.horizonBlend() ? 1.0f : 0.0f);
        a.d(byteBuffer, customSky.stars() * f2, customSky.starDensity() * f3, 0.0f, customSky.quality());
        a.r(byteBuffer, customSky.primaryColor());
        a.r(byteBuffer, customSky.secondaryColor());
    }

    protected static void d(ByteBuffer byteBuffer, float f2, float f3, float f4, float f5) {
        byteBuffer.putFloat(f2).putFloat(f3).putFloat(f4).putFloat(f5);
    }

    protected static void r(ByteBuffer byteBuffer, int n2) {
        a.d(byteBuffer, (float)(n2 >> 16 & 0xFF) / 255.0f, (float)(n2 >> 8 & 0xFF) / 255.0f, (float)(n2 & 0xFF) / 255.0f, 1.0f);
    }

    @Override
    public final void reload() {
        this.close();
    }

    @Override
    public void close() {
        this.n = false;
    }
}

