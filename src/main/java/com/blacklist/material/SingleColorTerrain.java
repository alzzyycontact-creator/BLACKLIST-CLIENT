/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.shaders.ShaderType
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Identifier
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.material;

import com.blacklist.material.SodiumTerrain;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderServices;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class SingleColorTerrain {
    private static final Identifier j = SingleColorTerrain.v("performance/single_color");
    static final Identifier SODIUM = SingleColorTerrain.v("performance/sodium_single_color");
    private static final String C = "BlacklistSingleColor";
    private static final IdentityHashMap<RenderPipeline, RenderPipeline> X = new IdentityHashMap();
    private static GpuBuffer G;
    private static int H;
    private static int Q;
    private static boolean Z;
    private static boolean x;
    private static boolean z;
    private static boolean n;

    static void initialize() {
        if (Z) {
            return;
        }
        Z = true;
        FabricLoader fabricLoader = FabricLoader.getInstance();
        boolean bl = x = fabricLoader.isModLoaded("iris") || fabricLoader.isModLoaded("sodium");
        if (x) {
            BlacklistLog.info("SingleColor", "Iris or Sodium is loaded; Single Color Blocks keeps native terrain on 1.21.11", new Object[0]);
        }
        WorldRenderEvents.START_MAIN.register(worldTerrainRenderContext -> SingleColorTerrain.C());
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> SingleColorTerrain.release());
    }

    public static boolean available() {
        return !x && !z;
    }

    static boolean drawing() {
        return n && !z && RenderServices.singleColorBlocks();
    }

    private static void C() {
        if (Q != PostEffects.resourceGeneration) {
            Q = PostEffects.resourceGeneration;
            X.clear();
            if (z) {
                BlacklistLog.info("SingleColor", "Resources reloaded; retrying Single Color Blocks", new Object[0]);
            }
            z = false;
        }
        if (x || z || !RenderServices.singleColorBlocks()) {
            if (G != null) {
                SingleColorTerrain.release();
            }
            return;
        }
        String string = "uniform";
        try {
            int n;
            if (G == null) {
                G = RenderSystem.getDevice().createBuffer(() -> "Blacklist single color blocks", 136, 16L);
                H = ~RenderServices.singleColorBlockColor();
                BlacklistLog.info("SingleColor", "Single Color Blocks active on vanilla terrain", new Object[0]);
            }
            if ((n = RenderServices.singleColorBlockColor()) != H) {
                try (MemoryStack memoryStack = MemoryStack.stackPush();){
                    ByteBuffer byteBuffer = memoryStack.malloc(16);
                    byteBuffer.putFloat((float)(n >> 16 & 0xFF) / 255.0f).putFloat((float)(n >> 8 & 0xFF) / 255.0f).putFloat((float)(n & 0xFF) / 255.0f).putFloat(1.0f).flip();
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(G.slice(), byteBuffer);
                }
                H = n;
            }
            string = "vanilla-compile";
            SingleColorTerrain.U(RenderPipelines.SOLID_TERRAIN);
            SingleColorTerrain.U(RenderPipelines.CUTOUT_TERRAIN);
            SingleColorTerrain.n = true;
        }
        catch (RuntimeException runtimeException) {
            SingleColorTerrain.l(string, runtimeException);
        }
    }

    static RenderPipeline replacement(RenderPipeline renderPipeline) {
        if (!SingleColorTerrain.drawing()) {
            return null;
        }
        return X.get(renderPipeline);
    }

    static boolean bind(RenderPass renderPass, RenderPipeline renderPipeline) {
        if (G == null || !SingleColorTerrain.B(renderPipeline)) {
            return false;
        }
        renderPass.setUniform(C, G.slice());
        return true;
    }

    private static boolean B(RenderPipeline renderPipeline) {
        return X.containsValue(renderPipeline);
    }

    private static RenderPipeline U(RenderPipeline renderPipeline2) {
        return X.computeIfAbsent(renderPipeline2, renderPipeline -> {
            RenderPipeline renderPipeline22d = ShaderManager.copy(renderPipeline).withLocation(SingleColorTerrain.v("pipeline/performance/single_color/" + renderPipeline.getLocation().getPath())).withVertexShader(j).withFragmentShader(j).withUniform(C, UniformType.UNIFORM_BUFFER).build();
            ShaderManager.check(renderPipeline22d);
            return renderPipeline22d;
        });
    }

    public static String patchSodiumVertex(String string, String string2) {
        for (String string3 : List.of("_vert_color", "u_LightTex")) {
            if (string.contains(string3)) continue;
            throw new IllegalStateException("Sodium vertex chunk shader no longer provides " + string3);
        }
        return SodiumTerrain.patch(string, string2, ShaderType.VERTEX, "blacklist_single_block");
    }

    private static void l(String string, RuntimeException runtimeException) {
        z = true;
        n = false;
        BlacklistLog.error("SingleColor", "stage=" + string + "; keeping native terrain until the next resource reload", runtimeException);
    }

    public static void release() {
        n = false;
        if (G != null) {
            G.close();
            G = null;
            BlacklistLog.info("SingleColor", "Single Color Blocks released; native terrain restored", new Object[0]);
        }
    }

    private static Identifier v(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    private SingleColorTerrain() {
    }

    static {
        Q = -1;
    }
}

