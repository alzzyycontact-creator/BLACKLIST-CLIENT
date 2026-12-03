/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.NametagFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.RenderTickCounter
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.NameplateLabels;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class Nametags
extends Module {
    private static final boolean Q = Nametags.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<NameplateLabels> B;
    private static Supplier<NameplateLabels> v;
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Players", "Show for players", true));
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Self Nametag", "Show your own tag in third person or a detached camera", false));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Mobs", "Show for hostile mobs", false));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Animals", "Show for animals", false));
    private final BooleanSetting g = this.addSetting(new BooleanSetting("Health", "Show current health", true));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Distance", "Show distance", true));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Items", "Show armor and held-item icons above the name", true));
    private final NumberSetting x = this.addSetting(new NumberSetting("Range", "Max render range", 128.0, 8.0, 512.0, 8.0));
    private final NumberSetting c = this.addSetting(new NumberSetting("Scale", "Nametag scale", 1.0, 0.5, 2.0, 0.1));
    private final NumberSetting r = this.addSetting(new NumberSetting("Height", "Gap above the entity", 0.25, 0.1, 1.5, 0.05));
    private final NumberSetting f = this.addSetting(new NumberSetting("Opacity", "Background opacity", 0.65, 0.0, 1.0, 0.05));
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Background", "Draw label background", true));
    private final NameplateLabels.Settings k = new NameplateLabels.Settings(this.p, this.S, this.s, this.M, this.g, this.n, this.H, this.x, this.c, this.r, this.f, this.T);
    private final NameplateLabels U = Q ? null : new com.blacklist.loader.features.render.rk();

    public Nametags() {
        super("Nametags", "Shows names, health and gear above entities", Category.RENDER, -1);
        this.f.visibleWhen(this.T::getValue);
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"nametags"), this::C);
        this.S.onChange(bl -> BlacklistLog.debug("Nametags", "Self nametag {} in third person or a detached camera", bl != false ? "enabled" : "disabled"));
    }

    public boolean replacesLabel(Entity entity2) {
        if (!this.isOperational()) {
            return false;
        }
        NameplateLabels nameplateLabels = this.S();
        return nameplateLabels != null && nameplateLabels.drew(entity2.getId());
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.p, this.S, this.s, this.M);
    }

    public List<Setting<?>> contentSettings() {
        return List.of(this.g, this.n, this.H);
    }

    public List<Setting<?>> layoutSettings() {
        return List.of(this.x, this.c, this.r, this.T, this.f);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("Nametags", "Replacement labels suppress native names and below-name scoreboard text", new Object[0]);
    }

    @Override
    public void onDisable() {
        NameplateLabels nameplateLabels = this.K();
        if (nameplateLabels != null) {
            nameplateLabels.clear();
        }
    }

    private void C(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        NameplateLabels nameplateLabels = this.K();
        if (nameplateLabels != null) {
            nameplateLabels.clear();
        }
        if (!this.isOperational() || !this.isInGame() || Nametags.mc.options.hudHidden) {
            return;
        }
        if ((drawContext = StreamProofRuntime.route(drawContext, true, false)) == null) {
            return;
        }
        NameplateLabels nameplateLabels2 = this.S();
        if (nameplateLabels2 != null) {
            nameplateLabels2.render(this.k, drawContext, renderTickCounter.getTickProgress(false));
        }
    }

    private NameplateLabels S() {
        return Q ? (B == null ? null : B.get()) : this.U;
    }

    private NameplateLabels K() {
        return Q ? (v == null ? null : v.get()) : this.U;
    }

    public static void useStreamedLabels(Supplier<NameplateLabels> supplier, Supplier<NameplateLabels> supplier2) {
        if (!Q) {
            throw new IllegalStateException("The streamed Nametags host requires its bootstrap marker");
        }
        B = Objects.requireNonNull(supplier);
        v = Objects.requireNonNull(supplier2);
    }
}

