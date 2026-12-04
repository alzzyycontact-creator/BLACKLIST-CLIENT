/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.auth.LoaderDelivery;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudRenderFeature;
import com.blacklist.loader.FeatureSlot;
import com.blacklist.loader.RetainedGroup;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class HudLoader {
    private static HudLoader x;
    private final HudModule p;
    private ScheduledThreadPoolExecutor m;
    private FeatureSlot<RetainedGroup> y;
    private RetainedGroup Y;
    private HudRenderFeature E;
    private boolean f;
    private boolean d;
    private ClientWorld v;
    private Object s;
    private boolean X;

    private HudLoader(HudModule hudModule) {
        this.p = hudModule;
        HudOverlay.useRenderer(() -> {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            return this.y == null || this.v == null || this.v != minecraftClient.world || this.s != minecraftClient.player || minecraftClient.player == null || !minecraftClient.player.isAlive() ? null : this.G();
        });
        new HudOverlay().init();
        ClientTickEvents.END_CLIENT_TICK.register(this::c);
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            try {
                this.k(true);
                if (this.y != null) {
                    this.y.close();
                }
            }
            finally {
                if (this.m != null) {
                    this.m.shutdownNow();
                }
            }
        });
    }

    public static void start(HudModule hudModule) {
        if (x == null) {
            x = new HudLoader(hudModule);
        }
    }

    public static void suspend() {
        if (x != null) {
            x.k(true);
        }
        HudOverlay.clearRendered();
    }

    public static String status() {
        if (x == null || HudLoader.x.y == null) {
            return "";
        }
        return switch (HudLoader.x.y.state()) {
            case FETCHING -> "Loading";
            case FAILED -> "Unavailable";
            case ACTIVE -> "Ready";
            default -> "";
        };
    }

    private static boolean X() {
        return LoaderDelivery.authorization().allowed();
    }

    private HudRenderFeature G() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.y == null || this.f || minecraftClient == null || !minecraftClient.isOnThread()) {
            return null;
        }
        RetainedGroup retainedGroup = this.y.active();
        if (retainedGroup == null) {
            return null;
        }
        if (this.E == null || this.Y != retainedGroup) {
            this.k(false);
            try {
                this.E = Objects.requireNonNull(retainedGroup.create(HudRenderFeature.class));
                this.Y = retainedGroup;
                BlacklistLog.info("HUD", "Verified renderer attached ({})", this.E.getClass().getName());
            }
            catch (Exception | LinkageError throwable) {
                this.f = true;
                BlacklistLog.error("HUD", "Renderer attach failed. Toggle HUD to retry", throwable);
                return null;
            }
        }
        return this.E;
    }

    private void k(boolean bl) {
        HudRenderFeature hudRenderFeature = this.E;
        this.E = null;
        this.Y = null;
        if (bl) {
            this.f = false;
        }
        if (hudRenderFeature == null) {
            return;
        }
        try {
            hudRenderFeature.close();
        }
        catch (Exception exception) {
            BlacklistLog.error("HUD", "Renderer cleanup failed", exception);
        }
    }

    private void c(MinecraftClient minecraftClient) {
        boolean bl;
        boolean bl2;
        boolean bl3 = bl2 = minecraftClient.world != null && minecraftClient.player != null && minecraftClient.player.isAlive();
        if (this.y == null) {
            if (!HudLoader.X()) {
                return;
            }
            this.m = new ScheduledThreadPoolExecutor(1, runnable -> {
                Thread thread = new Thread(runnable, "Blacklist-hud-delivery");
                thread.setDaemon(true);
                return thread;
            });
            this.m.setRemoveOnCancelPolicy(true);
            this.y = new FeatureSlot<RetainedGroup>("hud", this.m, LoaderDelivery::authorization, LoaderDelivery::fetch, featureGroup -> {
                BlacklistLog.info("HUD", "HUD feature group ready; kept loaded while signed in", new Object[0]);
                return new RetainedGroup(featureGroup);
            }, failure -> BlacklistLog.error("HUD", "Renderer " + String.valueOf((Object)failure.stage()) + " failed", failure.cause()));
        }
        boolean bl4 = bl = minecraftClient.player != null && minecraftClient.player.isAlive();
        if (this.v != minecraftClient.world || this.s != minecraftClient.player || this.X != bl) {
            HudLoader.suspend();
            this.v = minecraftClient.world;
            this.s = minecraftClient.player;
            this.X = bl;
        }
        if (!bl2) {
            this.k(true);
        }
        if (bl2 && !this.d && this.y.state() == FeatureSlot.State.FAILED) {
            this.y.retry();
        }
        this.d = bl2;
        this.y.update(HudLoader.X());
        if (this.E != null && this.Y != this.y.active()) {
            this.k(false);
        }
        HudOverlay.tickMetrics(minecraftClient);
    }
}

