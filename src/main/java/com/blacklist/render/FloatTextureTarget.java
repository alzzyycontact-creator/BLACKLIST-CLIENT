/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.client.texture.GlTexture
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.lwjgl.opengl.GL11
 */
package com.blacklist.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11;

public final class FloatTextureTarget
extends SimpleFramebuffer {
    public FloatTextureTarget(String string, int n, int n2, boolean bl) {
        super(string, n, n2, bl);
    }

    public void initFbo(int n, int n2) {
        super.initFbo(n, n2);
        this.getColorAttachmentView().close();
        this.getColorAttachment().close();
        this.colorAttachmentView = null;
        this.colorAttachment = null;
        int n3 = GL11.glGenTextures();
        int n4 = GL11.glGetInteger((int)32873);
        try {
            GL11.glBindTexture((int)3553, (int)n3);
            GL11.glTexParameteri((int)3553, (int)33084, (int)0);
            GL11.glTexParameteri((int)3553, (int)33085, (int)0);
            GL11.glTexImage2D((int)3553, (int)0, (int)34842, (int)n, (int)n2, (int)0, (int)6408, (int)5126, (ByteBuffer)null);
            if (GL11.glGetTexLevelParameteri((int)3553, (int)0, (int)4099) != 34842) {
                throw new IllegalStateException("RGBA16F mask allocation did not retain floating storage");
            }
            this.colorAttachment = new FloatColorTexture(this.name, n, n2, n3);
            this.colorAttachmentView = RenderSystem.getDevice().createTextureView(this.colorAttachment);
        }
        catch (RuntimeException runtimeException) {
            if (this.colorAttachment == null) {
                GL11.glDeleteTextures((int)n3);
            }
            this.delete();
            throw runtimeException;
        }
        finally {
            GL11.glBindTexture((int)3553, (int)n4);
        }
    }

    private static final class FloatColorTexture
    extends GlTexture {
        FloatColorTexture(String string, int n, int n2, int n3) {
            super(14, string, TextureFormat.RGBA8, n, n2, 1, 1, n3);
        }
    }
}

