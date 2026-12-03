/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.donut.ChestStealerFactory
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.ChestLoot;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.function.Supplier;

public class ChestStealer
extends Module {
    private static final boolean D = ChestStealer.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ChestLoot> b;
    private static Supplier<ChestLoot> M;
    private final NumberSetting p = this.addSetting(new NumberSetting("Delay", "Ticks between items", 2.0, 0.0, 10.0, 1.0));
    private final ChestLoot.Host d = new ChestLoot.Host(){

        @Override
        public Module module() {
            return ChestStealer.this;
        }

        @Override
        public boolean inGame() {
            return ChestStealer.this.isInGame();
        }

        @Override
        public int delay() {
            return ((Double)ChestStealer.this.p.getValue()).intValue();
        }
    };
    private ChestLoot f;
    private ChestLoot o;

    public ChestStealer() {
        super("ChestStealer", "Grabs the items out of chests you open", Category.PLAYER, -1);
    }

    @Override
    public void onDisable() {
        ChestLoot chestLoot = this.U();
        if (chestLoot != null) {
            chestLoot.reset();
        }
    }

    @Override
    public void onTick() {
        ChestLoot chestLoot = this.l();
        if (chestLoot != null) {
            chestLoot.tick();
        }
    }

    private ChestLoot l() {
        ChestLoot chestLoot;
        if (D) {
            chestLoot = b == null ? null : b.get();
        } else {
            if (this.f == null) {
                this.f = null;
            }
            chestLoot = this.f;
        }
        if (chestLoot != this.o) {
            this.o = chestLoot;
            if (chestLoot != null) {
                chestLoot.attach(this.d);
            }
        }
        return chestLoot;
    }

    private ChestLoot U() {
        ChestLoot chestLoot = D ? (M == null ? null : M.get()) : this.f;
        return chestLoot != null && chestLoot == this.o ? chestLoot : null;
    }

    public static void useStreamedLoot(Supplier<ChestLoot> supplier, Supplier<ChestLoot> supplier2) {
        if (!D) {
            throw new IllegalStateException("The streamed ChestStealer host requires its bootstrap marker");
        }
        b = Objects.requireNonNull(supplier);
        M = Objects.requireNonNull(supplier2);
    }
}

