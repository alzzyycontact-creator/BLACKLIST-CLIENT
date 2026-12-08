/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.CustomSky
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.SkyPalette
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.render.Gpu;
import com.blacklist.render.SkyPalette;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.IOException;
import java.nio.ByteBuffer;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

public final class f
extends a {
    private static final Identifier N = Identifier.of("blacklist-client", "textures/sky/nebula/nebula_clouds.png");
    private ResourceTexture r;

    public f() {
        super("nebula", "NebulaClouds");
    }

    @Override
    protected void F(ge ge2) throws IOException {
        this.r = new ResourceTexture(N);
        this.r.reload(this.r.loadContents(MinecraftClient.getInstance().getResourceManager()));
    }

    @Override
    protected void D(ge ge2) {
        this.e += ge2.l * (double)ge2.B.nebulaAnimation();
        this.i = (this.i + ge2.l * Math.toRadians(ge2.B.nebulaRotation())) % (Math.PI * 2);
    }

    @Override
    protected void D(ge ge2, ByteBuffer byteBuffer) {
        CustomSky customSky = ge2.B;
        SkyPalette skyPalette = customSky.palette();
        f.r(byteBuffer, skyPalette.zenith());
        f.r(byteBuffer, skyPalette.horizon());
        f.d(byteBuffer, customSky.time(), 0.0f, customSky.stars(), 0.0f);
        f.d(byteBuffer, customSky.nebulaBrightness(), customSky.nebulaSaturation(), customSky.nebulaIntensity(), customSky.starDensity());
        f.d(byteBuffer, (float)this.e, (float)this.i, 0.0f, 0.0f);
        f.d(byteBuffer, customSky.nebulaFlowing() ? 1.0f : 0.0f, customSky.nebulaFlow(), customSky.nebulaScale(), 0.0f);
        f.r(byteBuffer, customSky.nebulaColor());
    }

    @Override
    public void u(RenderPass renderPass) {
        Gpu.bindTexture((RenderPass)renderPass, (String)"NebulaClouds", (GpuTextureView)this.r.getGlTextureView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
    }

    @Override
    public void close() {
        super.close();
        if (this.r != null) {
            this.r.close();
            this.r = null;
        }
    }
}

