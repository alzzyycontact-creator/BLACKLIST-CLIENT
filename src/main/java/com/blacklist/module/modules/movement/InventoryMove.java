/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.InventoryWalkFactory
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.CameraState;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.InventoryWalk;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.gui.screen.Screen;

public final class InventoryMove
extends Module {
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Sneak", "Allow sneaking in inventories", true));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Sprint", "Allow sprinting in inventories", true));
    private String L = "";
    private static final boolean x = InventoryMove.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<InventoryWalk> C;
    private static Supplier<InventoryWalk> G;
    private final InventoryWalk A;
    private InventoryWalk P = this.A = x ? null : new com.blacklist.loader.features.gameplay.m2();
    private final InventoryWalk.Host Y = new InventoryWalk.Host(){

        @Override
        public boolean sneak() {
            return (Boolean)InventoryMove.this.U.getValue();
        }

        @Override
        public boolean sprint() {
            return (Boolean)InventoryMove.this.i.getValue();
        }

        @Override
        public String blocked() {
            if (!InventoryMove.this.isInGame() || !MovementControl.canMove()) {
                return CameraState.free() ? "Paused while Freecam is on" : "Waiting";
            }
            return null;
        }

        @Override
        public void report(String string) {
            InventoryMove.this.b(string);
        }
    };

    public InventoryMove() {
        super("InventoryMove", "Keep walking and jumping while an inventory is open", Category.MOVEMENT, -1);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.CAMERA;
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? this.L : "";
    }

    private InventoryWalk x() {
        InventoryWalk inventoryWalk;
        if (!x) {
            return this.A;
        }
        InventoryWalk inventoryWalk2 = inventoryWalk = C == null ? null : C.get();
        if (inventoryWalk != this.P) {
            this.P = inventoryWalk;
            if (inventoryWalk != null) {
                BlacklistLog.debug("InventoryMove", "Inventory movement attached", new Object[0]);
            }
        }
        return inventoryWalk;
    }

    private InventoryWalk a() {
        if (!x) {
            return this.A;
        }
        InventoryWalk inventoryWalk = G == null ? null : G.get();
        return inventoryWalk != null && inventoryWalk == this.P ? inventoryWalk : null;
    }

    public static void useStreamedWalk(Supplier<InventoryWalk> supplier, Supplier<InventoryWalk> supplier2) {
        if (!x) {
            throw new IllegalStateException("The streamed InventoryMove host requires its bootstrap marker");
        }
        C = Objects.requireNonNull(supplier);
        G = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        this.L = "";
        BlacklistLog.debug("InventoryMove", "Enabled; sneak={} sprint={}", this.U.getValue(), this.i.getValue());
    }

    @Override
    public void onDisable() {
        InventoryWalk inventoryWalk = this.a();
        if (inventoryWalk != null) {
            inventoryWalk.release(InventoryMove.i());
        }
        this.L = "";
        BlacklistLog.debug("InventoryMove", "Disabled; movement keys returned to the game", new Object[0]);
    }

    @Override
    public void onTick() {
        InventoryWalk inventoryWalk = this.x();
        if (inventoryWalk == null) {
            this.b("Waiting for the feature to load");
            return;
        }
        inventoryWalk.tick(this.Y, InventoryMove.i());
    }

    private void b(String string) {
        if (string.equals(this.L)) {
            return;
        }
        BlacklistLog.debug("InventoryMove", "{} (was {})", string, this.L.isEmpty() ? "idle" : this.L);
        this.L = string;
    }

    private static Screen i() {
        return InventoryMove.getMc().currentScreen;
    }
}

