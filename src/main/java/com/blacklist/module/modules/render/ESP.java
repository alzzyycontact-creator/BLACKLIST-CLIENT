/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.EspFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.RenderTickCounter
 */
package com.blacklist.module.modules.render;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.EntityHighlight;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class ESP
extends Module {
    private static final boolean G = ESP.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<EntityHighlight> s;
    private static Supplier<EntityHighlight> H;
    private final ModeSetting p = this.addSetting(new ModeSetting("Mode", "Box/corners/fill, schematic skeleton, or entity silhouette", "Corners", "Box", "Corners", "Filled", "Skeleton", "Outline", "3D Box"));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Players", "Show players", true));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Mobs", "Show hostile mobs", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Animals", "Show animals", false));
    private final NumberSetting S = this.addSetting(new NumberSetting("Range", "Max render distance", 128.0, 8.0, 512.0, 8.0));
    private final EspStyle j;
    private final NumberSetting n;
    private final BooleanSetting N;
    private final NumberSetting M;
    private final BooleanSetting l;
    private static ESP k;
    private final BooleanSetting U;
    private final EntityHighlight.Settings B;
    private final EntityHighlight f;

    public ESP() {
        super("ESP", "Lets you see entities through walls", Category.RENDER, -1);
        ESP eSP = this;
        this.j = new EspStyle(setting -> eSP.addSetting(setting));
        this.n = this.addSetting(new NumberSetting("Max Entities", "Nearest entities drawn", 128.0, 16.0, 512.0, 16.0));
        this.N = this.addSetting(new BooleanSetting("Health Bars", "High-contrast screen-space health bar", true));
        this.M = this.addSetting(new NumberSetting("Health Width", "Health bar width in GUI pixels", 3.0, 2.0, 6.0, 1.0));
        this.l = this.addSetting(new BooleanSetting("Health Text", "Show numeric HP beneath the health bar", true));
        this.U = this.addSetting(new BooleanSetting("Notifications", "Notify when new player enters range", false));
        this.B = new EntityHighlight.Settings(this.p, this.D, this.A, this.Y, this.S, this.j, this.n, this.N, this.M, this.l, this.U);
        this.f = G ? null : new com.blacklist.loader.features.render.wc();
        k = this;
        this.M.visibleWhen(this.N::getValue);
        this.l.visibleWhen(this.N::getValue);
        this.j.visibility(() -> true, () -> !this.p.is("Outline"), () -> !this.p.is("Outline") || (Boolean)this.N.getValue() != false, () -> this.p.is("Filled"));
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(this::R);
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"entity_esp"), this::Q);
    }

    @Override
    public void onEnable() {
        EntityHighlight entityHighlight = this.v();
        if (entityHighlight != null) {
            entityHighlight.clear();
        }
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.D, this.A, this.Y);
    }

    public List<Setting<?>> shapeSettings() {
        return List.of(this.p, this.S);
    }

    public List<Setting<?>> colorSettings() {
        return this.j.paletteSettings();
    }

    public List<Setting<?>> strokeSettings() {
        ArrayList arrayList = new ArrayList(this.j.lineSettings());
        arrayList.addAll(this.j.fillSettings());
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> healthSettings() {
        return List.of(this.N, this.M, this.l);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.n, this.U);
    }

    @Override
    public void onDisable() {
        EntityHighlight entityHighlight = this.v();
        if (entityHighlight != null) {
            entityHighlight.clear();
        }
    }

    @Override
    public void onTick() {
        EntityHighlight entityHighlight = this.K();
        if (entityHighlight != null) {
            entityHighlight.tick(this.B, this.isInGame());
        }
    }

    public static boolean outlineRequested() {
        if (k == null || !k.isEnabled()) {
            return false;
        }
        EntityHighlight entityHighlight = k.v();
        return entityHighlight != null && entityHighlight.outlining();
    }

    public static int outlineColor(LivingEntity livingEntity) {
        if (!(k != null && k.isOperational() && ESP.k.p.is("Outline") && k.isInGame() && livingEntity != ESP.mc.player && livingEntity.isAlive())) {
            return 0;
        }
        EntityHighlight entityHighlight = k.K();
        return entityHighlight == null ? 0 : entityHighlight.outlineColor(ESP.k.B, livingEntity);
    }

    @SignedBody
    private void R(WorldRenderContext worldRenderContext) {
        if (!(this.isOperational() && this.isInGame() && this.p.is("3D Box"))) {
            return;
        }
        EntityHighlight entityHighlight = this.K();
        if (entityHighlight != null) {
            entityHighlight.renderBoxes(this.B);
        }
    }

    private void Q(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        if (!this.isOperational() || !this.isInGame() || ESP.mc.options.hudHidden) {
            return;
        }
        if ((drawContext = StreamProofRuntime.route(drawContext, true, false)) == null) {
            return;
        }
        EntityHighlight entityHighlight = this.K();
        if (entityHighlight != null) {
            entityHighlight.renderScreen(this.B, drawContext, renderTickCounter.getTickProgress(false));
        }
    }

    private EntityHighlight K() {
        return G ? (s == null ? null : s.get()) : this.f;
    }

    private EntityHighlight v() {
        return G ? (H == null ? null : H.get()) : this.f;
    }

    public static void useStreamedHighlight(Supplier<EntityHighlight> supplier, Supplier<EntityHighlight> supplier2) {
        if (!G) {
            throw new IllegalStateException("The streamed ESP host requires its bootstrap marker");
        }
        s = Objects.requireNonNull(supplier);
        H = Objects.requireNonNull(supplier2);
    }
}

