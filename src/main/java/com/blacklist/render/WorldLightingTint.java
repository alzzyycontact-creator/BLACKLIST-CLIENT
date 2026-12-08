/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.util.Identifier
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryStack;

public final class WorldLightingTint {
    private static RenderPipeline r;
    private static RenderPipeline n;
    private static GpuBuffer S;
    private static int k;
    private static int U;
    private static boolean I;

    private WorldLightingTint() {
    }

    public static void prepare(int n, float f) {
        I = false;
        if (f <= 0.0f || (n & 0xFFFFFF) == 0xFFFFFF || U == PostEffects.resourceGeneration) {
            return;
        }
        try {
            if (k != PostEffects.resourceGeneration || S == null) {
                WorldLightingTint.close();
                S = RenderSystem.getDevice().createBuffer(() -> "Blacklist complete lightmap tint", 136, 16L);
                k = PostEffects.resourceGeneration;
            }
            Vector3fc vector3fc = WorldLightingTint.apply((Vector3fc)new Vector3f(1.0f), n, f);
            try (MemoryStack memoryStack = MemoryStack.stackPush();){
                ByteBuffer byteBuffer = memoryStack.malloc(16);
                byteBuffer.putFloat(vector3fc.x()).putFloat(vector3fc.y()).putFloat(vector3fc.z()).putFloat(0.0f).flip();
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(S.slice(), byteBuffer);
            }
            I = true;
        }
        catch (RuntimeException runtimeException) {
            WorldLightingTint.Z("prepare", runtimeException);
        }
    }

    public static RenderPipeline pipeline(RenderPipeline renderPipeline, int n, float f) {
        if (!I || f <= 0.0f || (n & 0xFFFFFF) == 0xFFFFFF || U == PostEffects.resourceGeneration) {
            return renderPipeline;
        }
        try {
            if (r == null) {
                RenderPipeline renderPipeline2 = ShaderManager.copy(renderPipeline).withLocation(Identifier.of((String)"blacklist-client", (String)"lightmap_tint")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"post/lightmap_tint")).withUniform("BlacklistLightTint", UniformType.UNIFORM_BUFFER).build();
                ShaderManager.check(renderPipeline2);
                r = renderPipeline2;
                WorldLightingTint.n = renderPipeline;
                BlacklistLog.debug("WorldColor", "Native lightmap tint ready; sky, block, ambient and night vision", new Object[0]);
            }
            return r;
        }
        catch (RuntimeException runtimeException) {
            WorldLightingTint.Z("pipeline", runtimeException);
            return renderPipeline;
        }
    }

    public static void bind(RenderPass renderPass, RenderPipeline renderPipeline) {
        block3: {
            if (renderPipeline != r || S == null) {
                return;
            }
            try {
                renderPass.setUniform("BlacklistLightTint", S.slice());
            }
            catch (RuntimeException runtimeException) {
                RenderPipeline renderPipeline2 = n;
                WorldLightingTint.Z("uniform binding", runtimeException);
                if (renderPipeline2 == null) break block3;
                renderPass.setPipeline(renderPipeline2);
            }
        }
    }

    private static void Z(String string, RuntimeException runtimeException) {
        U = PostEffects.resourceGeneration;
        try {
            WorldLightingTint.close();
        }
        catch (RuntimeException runtimeException2) {
            runtimeException.addSuppressed(runtimeException2);
        }
        BlacklistLog.error("WorldColor", "Lightmap stage=" + string + "; restored native lighting, retained settings; retry after resource reload", runtimeException);
    }

    public static void close() {
        I = false;
        n = null;
        r = null;
        GpuBuffer gpuBuffer = S;
        S = null;
        if (gpuBuffer != null) {
            gpuBuffer.close();
        }
    }

    public static Vector3fc apply(Vector3fc vector3fc, int n, float f) {
        if (f <= 0.0f || (n & 0xFFFFFF) == 0xFFFFFF) {
            return vector3fc;
        }
        float f2 = Math.clamp(f, 0.0f, 1.0f);
        float f3 = 1.0f + ((float)(n >>> 16 & 0xFF) / 255.0f - 1.0f) * f2;
        float f4 = 1.0f + ((float)(n >>> 8 & 0xFF) / 255.0f - 1.0f) * f2;
        float f5 = 1.0f + ((float)(n & 0xFF) / 255.0f - 1.0f) * f2;
        return WorldLightingTint.l(vector3fc, f3, f4, f5);
    }

    private static Vector3fc l(Vector3fc vector3fc, float f, float f2, float f3) {
        return new Vector3f(vector3fc.x() * f, vector3fc.y() * f2, vector3fc.z() * f3);
    }

    static {
        k = -1;
        U = -1;
    }
}

