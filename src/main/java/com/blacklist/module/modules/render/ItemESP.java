/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.ItemEspFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 */
package com.blacklist.module.modules.render;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.DropHighlight;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public class ItemESP
extends Module {
    private static final boolean U = ItemESP.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<DropHighlight> z;
    private final NumberSetting u = this.addSetting(new NumberSetting("Range", "Max render range", 48.0, 8.0, 128.0, 8.0));
    private final NumberSetting C = this.addSetting(new NumberSetting("Max Items", "Nearest drops drawn", 128.0, 16.0, 512.0, 16.0));
    private final ModeSetting v = this.addSetting(new ModeSetting("Mode", "Drop highlight style", "Corners", "Box", "Corners", "Filled"));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("XP Orbs", "Include experience orbs", false));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Labels", "Item name, count and distance within 24 blocks", true));
    private final EspStyle x;
    private final DropHighlight.Settings A;

    public ItemESP() {
        super("ItemESP", "Highlights dropped items and XP orbs", Category.RENDER, -1);
        ItemESP itemESP = this;
        this.x = new EspStyle(setting -> itemESP.addSetting(setting));
        this.A = new DropHighlight.Settings(this.u, this.C, this.v, this.Y, this.M, this.x);
        this.x.visibility(() -> true, () -> true, () -> true, () -> this.v.is("Filled"));
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.j());
    }

    @SignedBody
    private void j() {
        if (!this.isOperational() || !this.isInGame()) {
            return;
        }
        DropHighlight dropHighlight = ItemESP.h();
        if (dropHighlight != null) {
            dropHighlight.draw(this.A);
        }
    }

    private static DropHighlight h() {
        return U ? (z == null ? null : z.get()) : com.blacklist.loader.features.render.x.O;
    }

    public static void useStreamedDrops(Supplier<DropHighlight> supplier) {
        if (!U) {
            throw new IllegalStateException("The streamed ItemESP host requires its bootstrap marker");
        }
        z = Objects.requireNonNull(supplier);
    }

    public List<Setting<?>> dropSettings() {
        return List.of(this.v, this.u, this.Y, this.M);
    }

    public List<Setting<?>> appearanceSettings() {
        ArrayList arrayList = new ArrayList(this.x.paletteSettings());
        arrayList.addAll(this.x.lineSettings());
        arrayList.addAll(this.x.fillSettings());
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.C);
    }
}

