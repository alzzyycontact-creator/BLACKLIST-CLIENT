/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.RenderSetup
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.resource.ResourceManager
 *  org.joml.Matrix4f
 *  org.joml.Quaternionfc
 */
package com.blacklist.render;

import com.blacklist.cosmetic.BitcoinMesh;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class BitcoinRenderer {
    public static final String STYLE = "Bitcoin";
    public static final double SCALE = 0.6;
    public static final double SPIN = 1.6;
    public static final int SPARK = -552166;
    private static final String a = "models/pets/";
    private static final RenderPipeline N = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET}).withLocation(BitcoinRenderer.W("bitcoin_pet")).withFragmentShader(BitcoinRenderer.W("particle/sprite")).withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(true).withoutBlend().withCull(true).build();
    public static final List<Coin> COINS = List.of(BitcoinRenderer.Y("Bitcoin", "bitcoin", 0.6, -552166), BitcoinRenderer.Y("Solana", "solana", 0.6, -6732289), BitcoinRenderer.Y("Ethereum", "ethereum", 0.6, -10322198), BitcoinRenderer.Y("Litecoin", "litecoin", 0.6, -13345379), BitcoinRenderer.Y("Monero", "monero", 0.6, -39424));
    private static BitcoinMesh.Data C;
    private static long n;
    private static long B;

    private static Identifier W(String string) {
        return Identifier.of((String)"blacklist-client", (String)string);
    }

    private static Coin Y(String string, String string2, double d, int n) {
        return new Coin(string, string2, d, n, RenderLayer.of((String)("blacklist_" + string2 + "_pet"), (RenderSetup)RenderSetup.builder((RenderPipeline)N).texture("Sampler0", BitcoinRenderer.W(a + string2 + "/albedo.png")).build()), string + " triangles");
    }

    public static Coin coin(String string) {
        for (Coin coin : COINS) {
            if (!coin.style().equals(string)) continue;
            return coin;
        }
        return null;
    }

    public static boolean ready() {
        return C != null && n == (long)PostEffects.resourceGeneration;
    }

    public static void prepare() {
        if (BitcoinRenderer.ready()) {
            return;
        }
        C = null;
        ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
        try (InputStream inputStream = resourceManager.getResourceOrThrow(BitcoinRenderer.W("models/pets/bitcoin/mesh.bin")).getInputStream();){
            for (Coin coin : COINS) {
                resourceManager.getResourceOrThrow(BitcoinRenderer.W(a + coin.folder() + "/albedo.png"));
            }
            BitcoinMesh.Data data = BitcoinMesh.load(inputStream);
            ShaderManager.check(N);
            C = data;
            n = PostEffects.resourceGeneration;
            BlacklistLog.debug("Pets", "Crypto coins ready: {} faces, {} triangles, resource generation {}", COINS.size(), C.triangles(), n);
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Crypto coin asset load failed; reload resources to retry", iOException);
        }
    }

    public static boolean tryPrepare(String string) {
        if (BitcoinRenderer.ready()) {
            return true;
        }
        if (B == (long)PostEffects.resourceGeneration) {
            return false;
        }
        try {
            BitcoinRenderer.prepare();
            return true;
        }
        catch (RuntimeException runtimeException) {
            B = PostEffects.resourceGeneration;
            BlacklistLog.error(string, "Crypto coins unavailable; using fallback until resource reload", runtimeException);
            return false;
        }
    }

    public static BitcoinMesh.Data mesh() {
        return BitcoinRenderer.ready() ? C : null;
    }

    public static void render(Render3D render3D, Coin coin, Matrix4f matrix4f) {
        if (!BitcoinRenderer.ready()) {
            return;
        }
        render3D.texturedModel(coin.type(), matrix4f, C.vertices(), C.colors());
        RenderProfiler.add(coin.profile(), C.triangles());
    }

    public static void render(Render3D render3D, Coin coin, Vec3d vec3d, Quaternionfc quaternionfc, float f) {
        if (!BitcoinRenderer.ready()) {
            return;
        }
        render3D.texturedModel(coin.type(), vec3d, quaternionfc, f, C.vertices(), C.colors());
        RenderProfiler.add(coin.profile(), C.triangles());
    }

    private BitcoinRenderer() {
    }

    static {
        n = -1L;
        B = -1L;
    }

    public record Coin(String style, String folder, double scale, int spark, RenderLayer type, String profile) {
    }
}

