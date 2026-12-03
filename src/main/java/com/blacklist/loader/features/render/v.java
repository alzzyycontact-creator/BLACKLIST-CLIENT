/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.SkyShader
 *  com.blacklist.render.Gpu
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.RenderFrameContext
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderFrameContext;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Set;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;

public final class v
extends a {
    private static final Set<String> q = Set.of("nebula", "core_nebula", "sunset");
    private static final Identifier J = Identifier.of("blacklist-client", "textures/sky/blacklist_noise.png");
    private final SkyShader V;
    private final String R;
    private ResourceTexture g;

    public v(String string, SkyShader skyShader) {
        String[] stringArray;
        String string2 = "blacklist/" + string;
        if (v.c(string)) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "BlacklistNoise";
        } else {
            stringArray = new String[]{};
        }
        super(string2, stringArray);
        this.V = skyShader;
        this.R = string;
    }

    public static boolean c(String string) {
        return q.contains(string);
    }

    @Override
    protected void F(ge ge2) throws IOException {
        if (!v.c(this.R)) {
            return;
        }
        this.g = new ResourceTexture(J);
        this.g.reload(this.g.loadContents(MinecraftClient.getInstance().getResourceManager()));
        BlacklistLog.info((String)"SkyShader", (String)"{} uses the noise lattice texture", (Object[])new Object[]{this.R});
    }

    @Override
    public void u(RenderPass renderPass) {
        if (this.g == null) {
            return;
        }
        Gpu.bindTexture((RenderPass)renderPass, (String)"BlacklistNoise", (GpuTextureView)this.g.getGlTextureView(), (GpuSampler)RenderSystem.getSamplerCache().get(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, false));
    }

    @Override
    protected void D(ge ge2) {
        this.e += ge2.l * (double)this.V.speed();
    }

    @Override
    protected void D(ge ge2, ByteBuffer byteBuffer) {
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        v.d(byteBuffer, (float)this.e, ge2.u.textureWidth, ge2.u.textureHeight, 0.0f);
        int n2 = this.V.tint();
        v.d(byteBuffer, (float)(n2 >> 16 & 0xFF) / 255.0f, (float)(n2 >> 8 & 0xFF) / 255.0f, (float)(n2 & 0xFF) / 255.0f, this.V.alpha());
        v.d(byteBuffer, 1.0f, this.V.scale(), this.V.intensity(), this.V.lightningRate());
        v.d(byteBuffer, (float)Math.toRadians(camera.getYaw()), (float)Math.toRadians(camera.getPitch()), RenderFrameContext.fov(), 0.0f);
    }

    @Override
    public void close() {
        super.close();
        if (this.g != null) {
            this.g.close();
            this.g = null;
        }
    }
}

