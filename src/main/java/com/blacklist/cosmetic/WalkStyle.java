/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.WalkStyleFactory
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.cosmetic;

import com.blacklist.loader.WalkChoreography;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class WalkStyle
extends Module {
    private static final boolean v = WalkStyle.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WalkChoreography> D;
    private static WalkStyle n;
    private final WalkChoreography f = v ? null : new com.blacklist.loader.features.render.gy();
    private final ModeSetting U = this.addSetting(new ModeSetting("Style", "Local walking choreography", "Natural", "Natural", "Swagger", "Robot", "Sneaky", "Hands in pockets", "Ninja run", "Zombie", "Bouncy", "Runway"));
    private final NumberSetting B = this.addSetting(new NumberSetting("Strength", "Animation strength in percent", 100.0, 30.0, 150.0, 5.0));
    private int F = Integer.MIN_VALUE;
    private boolean W;

    public WalkStyle() {
        super("Walk Style", "Walking animations where your knees and elbows actually bend", Category.RENDER, -1);
        n = this;
    }

    public static WalkStyle getInstance() {
        return n;
    }

    @Override
    public void onTick() {
        this.F = this.isInGame() ? WalkStyle.getMc().player.getId() : Integer.MIN_VALUE;
        this.W = this.isInGame() && !WalkStyle.getMc().options.getPerspective().isFirstPerson();
    }

    @Override
    public void onEnable() {
        this.onTick();
        BlacklistLog.debug("WalkStyle", "Local articulated walking activated", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.F = Integer.MIN_VALUE;
    }

    public float[] pose(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
        if (!this.isRuntimeActive() || !this.W || playerEntityRenderState.id != this.F || playerEntityRenderState.hasVehicle || playerEntityRenderState.isGliding || playerEntityRenderState.isSwimming || Emotes.posing(playerEntityRenderState)) {
            return null;
        }
        WalkChoreography walkChoreography = this.T();
        return walkChoreography == null ? null : walkChoreography.pose((String)this.U.getValue(), ((Double)this.B.getValue()).floatValue(), playerEntityModel, playerEntityRenderState);
    }

    private WalkChoreography T() {
        return v ? (D == null ? null : D.get()) : this.f;
    }

    public static void useStreamedChoreography(Supplier<WalkChoreography> supplier) {
        if (!v) {
            throw new IllegalStateException("The streamed Walk Style host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
    }
}

