/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
 *  net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.NativeImageBackedTexture
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.texture.TextureManager
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.text.Text
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.auth.LoaderDelivery;
import com.blacklist.loader.FeatureGroup;
import com.blacklist.loader.FeatureSlot;
import com.blacklist.loader.PrismArtwork;
import com.blacklist.render.BlacklistLog;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;

public final class PrismPilot
implements ClientModInitializer {
    private static Controls F;
    private static final String m = "prism-hud";
    private static final Identifier u;
    private static final Identifier r;
    private FeatureSlot<ArtworkTexture> Q;
    private ScheduledThreadPoolExecutor x;
    private ClientWorld W;
    private boolean V;

    public static void useControls(Controls controls) {
        F = Objects.requireNonNull(controls);
    }

    public void onInitializeClient() {
        if (!LoaderDelivery.configured()) {
            return;
        }
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, value) -> commandDispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal((String)"blacklistprism").executes(commandContext -> {
            if (F == null) {
                this.V = !this.V;
            } else {
                F.toggle();
            }
            if (!this.u() && this.Q != null) {
                this.Q.update(false);
            }
            ((FabricClientCommandSource)commandContext.getSource()).sendFeedback((Text)Text.literal((String)(this.u() ? "Prism enabled. BlacklistClient downloads the feature when your Blacklist account is active." : "Prism disabled.")));
            return 1;
        })));
        ClientTickEvents.END_CLIENT_TICK.register(this::V);
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            try {
                if (this.Q != null) {
                    this.Q.close();
                }
            }
            finally {
                if (this.x != null) {
                    this.x.shutdownNow();
                }
            }
        });
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)u, (drawContext, renderTickCounter) -> this.K(drawContext));
    }

    private void V(MinecraftClient minecraftClient) {
        if (this.Q == null) {
            if (!this.u() || minecraftClient.world == null) {
                return;
            }
            this.x = new ScheduledThreadPoolExecutor(1, runnable -> {
                Thread thread = new Thread(runnable, "Blacklist-prism-delivery");
                thread.setDaemon(true);
                return thread;
            });
            this.x.setRemoveOnCancelPolicy(true);
            this.Q = new FeatureSlot<ArtworkTexture>(m, this.x, LoaderDelivery::authorization, LoaderDelivery::fetch, PrismPilot::Q, PrismPilot::I);
        }
        if (this.W != minecraftClient.world) {
            this.Q.update(false);
            this.W = minecraftClient.world;
        }
        this.Q.update(this.u() && this.W != null && minecraftClient.player != null);
    }

    private boolean u() {
        return F == null ? this.V : F.enabled();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static ArtworkTexture Q(FeatureGroup featureGroup) throws IOException, ReflectiveOperationException {
        PrismArtwork prismArtwork = featureGroup.createFactory(PrismArtwork.class);
        int[] nArray = PrismArtwork.composeBundled(prismArtwork);
        try {
            if (nArray == null || nArray.length != 1024) {
                throw new IOException("Unexpected Prism artwork size");
            }
            TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
            NativeImage nativeImage = new NativeImage(32, 32, false);
            NativeImageBackedTexture nativeImageBackedTexture = null;
            try {
                for (int i = 0; i < 32; ++i) {
                    for (int j = 0; j < 32; ++j) {
                        nativeImage.setColorArgb(j, i, nArray[i * 32 + j]);
                    }
                }
                nativeImageBackedTexture = new NativeImageBackedTexture(() -> ((Identifier)r).toString(), nativeImage);
                textureManager.registerTexture(r, (AbstractTexture)nativeImageBackedTexture);
            }
            catch (LinkageError | RuntimeException throwable) {
                if (nativeImageBackedTexture == null) {
                    nativeImage.close();
                } else {
                    nativeImageBackedTexture.close();
                }
                throw throwable;
            }
            BlacklistLog.info("Prism", "Artwork loaded", new Object[0]);
            ArtworkTexture artworkTexture = new ArtworkTexture(textureManager);
            return artworkTexture;
        }
        finally {
            if (nArray != null) {
                Arrays.fill(nArray, 0);
            }
        }
    }

    private void K(DrawContext drawContext) {
        if (!this.u() || this.Q == null || this.W == null || this.W != MinecraftClient.getInstance().world || this.Q.active() == null) {
            return;
        }
        int n = 22;
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, r, 8, 24, 0.0f, 0.0f, n, n, 32, 32, 32, 32);
    }

    private static void I(FeatureSlot.Failure failure) {
        BlacklistLog.error("Prism", "Feature loading failed at " + String.valueOf((Object)failure.stage()), failure.cause());
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (failure.stage() != FeatureSlot.Stage.DETACH && minecraftClient.player != null) {
            minecraftClient.getMessageHandler().onGameMessage((Text)Text.literal((String)"Prism is unavailable. Toggle it to retry."), false);
        }
    }

    static {
        u = Identifier.of((String)"blacklist-client", (String)"prism");
        r = Identifier.of((String)"blacklist-client", (String)"pilot/prism");
    }

    public static interface Controls {
        public boolean enabled();

        public void toggle();
    }

    private record ArtworkTexture(TextureManager manager) implements AutoCloseable
    {
        @Override
        public void close() {
            this.manager.destroyTexture(r);
            BlacklistLog.info("Prism", "Artwork released", new Object[0]);
        }
    }
}

