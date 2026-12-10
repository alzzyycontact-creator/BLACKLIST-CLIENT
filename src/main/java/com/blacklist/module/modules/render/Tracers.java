/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.TracerFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 */
package com.blacklist.module.modules.render;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.EntityTracers;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public class Tracers
extends Module {
    private static final boolean v = Tracers.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<EntityTracers> T;
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Players", "Trace players", true));
    private final BooleanSetting g = this.addSetting(new BooleanSetting("Mobs", "Trace hostile mobs", false));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Animals", "Trace animals", false));
    private final NumberSetting N = this.addSetting(new NumberSetting("Range", "Max tracer range", 96.0, 16.0, 256.0, 8.0));
    private final NumberSetting R = this.addSetting(new NumberSetting("Max Entities", "Nearest targets drawn", 64.0, 8.0, 256.0, 8.0));
    private final EspStyle O;
    private final EntityTracers.Settings G;

    public Tracers() {
        super("Tracers", "Draws lines to entities", Category.RENDER, -1);
        Tracers tracers = this;
        this.O = new EspStyle(setting -> tracers.addSetting(setting), false);
        this.G = new EntityTracers.Settings(this.b, this.g, this.i, this.N, this.R, this.O);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.n());
    }

    @SignedBody
    private void n() {
        if (!this.isOperational() || !this.isInGame()) {
            return;
        }
        EntityTracers entityTracers = Tracers.d();
        if (entityTracers != null) {
            entityTracers.draw(this.G);
        }
    }

    private static EntityTracers d() {
        return v ? (T == null ? null : T.get()) : com.blacklist.loader.features.render.rj.q;
    }

    public static void useStreamedTracers(Supplier<EntityTracers> supplier) {
        if (!v) {
            throw new IllegalStateException("The streamed Tracers host requires its bootstrap marker");
        }
        T = Objects.requireNonNull(supplier);
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.b, this.g, this.i);
    }

    public List<Setting<?>> appearanceSettings() {
        ArrayList<Setting<?>> arrayList = new ArrayList<Setting<?>>(List.of(this.N));
        arrayList.addAll(this.O.paletteSettings());
        arrayList.addAll(this.O.lineSettings());
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.R);
    }
}

