/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.auth.LoaderDelivery;
import com.blacklist.loader.FeatureSlot;
import com.blacklist.loader.RetainedGroup;
import com.blacklist.loader.TimeTransform;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public final class TimeChangerPilot {
    private final BooleanSupplier U;
    private ScheduledThreadPoolExecutor e;
    private FeatureSlot<RetainedGroup> N;
    private RetainedGroup V;
    private TimeTransform Z;
    private boolean Y;
    private boolean d;
    private ClientWorld i;

    public TimeChangerPilot(BooleanSupplier booleanSupplier) {
        this.U = booleanSupplier;
        ClientTickEvents.END_CLIENT_TICK.register(this::s);
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            try {
                this.z(true);
                if (this.N != null) {
                    this.N.close();
                }
            }
            finally {
                if (this.e != null) {
                    this.e.shutdownNow();
                }
            }
        });
    }

    public TimeTransform current() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || !minecraftClient.isOnThread() || this.N == null || this.i == null || this.i != minecraftClient.world || minecraftClient.player == null || !this.U.getAsBoolean() || this.Y) {
            return null;
        }
        RetainedGroup retainedGroup = this.N.active();
        if (retainedGroup == null) {
            return null;
        }
        if (this.Z == null || this.V != retainedGroup) {
            this.z(false);
            try {
                this.Z = Objects.requireNonNull(retainedGroup.create(TimeTransform.class));
                this.V = retainedGroup;
            }
            catch (Exception | LinkageError throwable) {
                this.Y = true;
                TimeChangerPilot.A(new FeatureSlot.Failure(FeatureSlot.Stage.ATTACH, throwable));
                return null;
            }
        }
        return this.Z;
    }

    public void suspend() {
        this.z(true);
    }

    private void z(boolean bl) {
        TimeTransform timeTransform = this.Z;
        this.Z = null;
        this.V = null;
        if (bl) {
            this.Y = false;
        }
        if (timeTransform == null) {
            return;
        }
        try {
            timeTransform.close();
        }
        catch (Exception exception) {
            TimeChangerPilot.A(new FeatureSlot.Failure(FeatureSlot.Stage.DETACH, exception));
        }
    }

    private void s(MinecraftClient minecraftClient) {
        boolean bl = this.U.getAsBoolean() && minecraftClient.world != null && minecraftClient.player != null;
        boolean bl2 = LoaderDelivery.authorization().allowed();
        if (this.N == null) {
            if (!bl2) {
                return;
            }
            this.e = new ScheduledThreadPoolExecutor(1, runnable -> {
                Thread thread = new Thread(runnable, "Blacklist-time-delivery");
                thread.setDaemon(true);
                return thread;
            });
            this.e.setRemoveOnCancelPolicy(true);
            this.N = new FeatureSlot<RetainedGroup>("time-changer", this.e, LoaderDelivery::authorization, LoaderDelivery::fetch, RetainedGroup::new, TimeChangerPilot::A);
        }
        if (this.i != minecraftClient.world) {
            this.suspend();
            this.i = minecraftClient.world;
        }
        if (!bl) {
            this.z(true);
        }
        if (bl && !this.d && this.N.state() == FeatureSlot.State.FAILED) {
            this.N.retry();
        }
        this.d = bl;
        this.N.update(bl2);
        if (this.Z != null && this.V != this.N.active()) {
            this.z(false);
        }
    }

    private static void A(FeatureSlot.Failure failure) {
        BlacklistLog.error("TimeChanger", "Loader " + String.valueOf((Object)failure.stage()) + " failed", failure.cause());
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (failure.stage() != FeatureSlot.Stage.DETACH && minecraftClient.player != null) {
            minecraftClient.getMessageHandler().onGameMessage((Text)Text.literal((String)"TimeChanger could not load. Toggle it to retry."), false);
        }
    }
}

