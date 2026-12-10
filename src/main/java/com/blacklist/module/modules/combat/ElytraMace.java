/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.ElytraMaceFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.SilentAim;
import com.blacklist.loader.ElytraMaceRun;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public final class ElytraMace
extends Module {
    private static ElytraMace Q;
    public static final double RETURN_SPEED = 35.0;
    private final NumberSetting Y = this.addSetting(new NumberSetting("Drop Height", "How high above the target the elytra comes off at the end of the dive. Only the fall after that counts for the smash, so higher hits harder", 25.0, 8.0, 60.0, 1.0));
    private final NumberSetting r = this.addSetting(new NumberSetting("Min Rockets", "Stop when fewer plain rockets than this are left in your hotbar. Your offhand keeps its totem", 3.0, 1.0, 32.0, 1.0));
    private final SilentAim G = new SilentAim();
    private final ElytraMaceRun.Host j = new ElytraMaceRun.Host(){

        @Override
        public Module module() {
            return ElytraMace.this;
        }

        @Override
        public NumberSetting dropHeight() {
            return ElytraMace.this.Y;
        }

        @Override
        public NumberSetting minRockets() {
            return ElytraMace.this.r;
        }

        @Override
        public SilentAim returnTurn() {
            return ElytraMace.this.G;
        }

        @Override
        public void status(String string) {
            ElytraMace.this.n = string;
        }

        @Override
        public void finalStatus(String string) {
            ElytraMace.this.h = string;
        }

        @Override
        public String takeInterruption() {
            String string = ElytraMace.this.M;
            ElytraMace.this.M = null;
            return string;
        }

        @Override
        public void interrupted(String string) {
            ElytraMace.this.M = string;
        }
    };
    private static final boolean D;
    private static Supplier<ElytraMaceRun> L;
    private static Supplier<ElytraMaceRun> w;
    private ElytraMaceRun C;
    private ElytraMaceRun i;
    private boolean l;
    private String n = "";
    private String M;
    private String h;

    public ElytraMace() {
        super("Elytra Mace", "Flies up on your elytra, drops onto the nearest enemy and smashes them with your mace, then flies back up and repeats until they die", Category.COMBAT, -1);
        Q = this;
    }

    public static ElytraMace getInstance() {
        return Q;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public boolean allowsScreenInteractions() {
        return mc == null || !(ElytraMace.mc.currentScreen instanceof HandledScreen);
    }

    @Override
    public String getStatus() {
        if (!this.isEnabled()) {
            return this.h == null ? "" : this.h;
        }
        return this.n;
    }

    public State state() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun == null ? State.TAKEOFF : elytraMaceRun.state();
    }

    public boolean running() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun != null && elytraMaceRun.running();
    }

    public int cycles() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun == null ? 0 : elytraMaceRun.cycles();
    }

    public int smashes() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun == null ? 0 : elytraMaceRun.smashes();
    }

    public int plainHits() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun == null ? 0 : elytraMaceRun.plainHits();
    }

    @Override
    public void onEnable() {
        this.h = null;
        this.l = false;
        if (this.V() == null) {
            this.n = "Waiting for the feature to load";
        }
    }

    @Override
    public void onDisable() {
        ElytraMaceRun elytraMaceRun = this.C();
        if (elytraMaceRun != null) {
            elytraMaceRun.disable();
        }
        this.l = false;
    }

    @Override
    public void onTick() {
        ElytraMaceRun elytraMaceRun = this.V();
        if (elytraMaceRun == null) {
            this.n = "Waiting for the feature to load";
            return;
        }
        if (this.isRuntimeActive()) {
            elytraMaceRun.tick();
        }
    }

    private ElytraMaceRun V() {
        ElytraMaceRun elytraMaceRun;
        if (D) {
            elytraMaceRun = L == null ? null : L.get();
        } else {
            if (this.C == null) {
                this.C = null;
            }
            elytraMaceRun = this.C;
        }
        if (elytraMaceRun != this.i) {
            this.i = elytraMaceRun;
            this.l = false;
            if (elytraMaceRun != null) {
                elytraMaceRun.attach(this.j);
            }
        }
        if (elytraMaceRun != null && !this.l && this.isRuntimeActive()) {
            this.l = true;
            elytraMaceRun.enable();
        }
        return elytraMaceRun;
    }

    private ElytraMaceRun C() {
        ElytraMaceRun elytraMaceRun = D ? (w == null ? null : w.get()) : this.C;
        return elytraMaceRun != null && elytraMaceRun == this.i ? elytraMaceRun : null;
    }

    public static void useStreamedRun(Supplier<ElytraMaceRun> supplier, Supplier<ElytraMaceRun> supplier2) {
        if (!D) {
            throw new IllegalStateException("The streamed Elytra Mace host requires its bootstrap marker");
        }
        L = Objects.requireNonNull(supplier);
        w = Objects.requireNonNull(supplier2);
    }

    public boolean wantsView() {
        ElytraMaceRun elytraMaceRun = this.C();
        return elytraMaceRun != null && elytraMaceRun.running() && this.isRuntimeActive();
    }

    public SilentAim returnTurn() {
        return this.G;
    }

    public double returnSpeed() {
        return 35.0;
    }

    public static PlayerInput steeringKeys() {
        ElytraMace elytraMace = Q;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (elytraMace == null) {
            return null;
        }
        ElytraMaceRun elytraMaceRun = elytraMace.C();
        if (elytraMaceRun == null || !elytraMaceRun.running() || !elytraMace.isRuntimeActive() || minecraftClient.player == null || CameraState.free()) {
            return null;
        }
        return elytraMaceRun.steeringKeys(minecraftClient);
    }

    static {
        D = ElytraMace.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    public static enum State {

        TAKEOFF,
        CLIMB,
        DIVE,
        DROP,
        FALL,
        RECOVER;

    }
}

