/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.OrbitFactory
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.render;

import com.blacklist.auth.AuthManager;
import com.blacklist.control.CameraState;
import com.blacklist.control.InputBinding;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.FreelookOrbit;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;

public class Freelook
extends Module {
    private final NumberSetting c = this.addSetting(new NumberSetting("Distance", "Camera distance", 4.0, 1.0, 10.0, 0.5));
    private final ModeSetting L = this.addSetting(new ModeSetting("Activation", "Toggle the module key or keep it held to look around", "Toggle", "Toggle", "Hold"));
    private static final boolean t = Freelook.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FreelookOrbit> S;
    private static Freelook D;
    private boolean l;

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.CAMERA;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    public Freelook() {
        super("Freelook", "Lets you look around without turning your player", Category.RENDER, -1);
        D = this;
        this.L.onChange(string -> {
            if (this.isHoldMode() || this.l) {
                this.setEnabled(false);
            }
        });
    }

    public boolean isHoldMode() {
        return this.L.is("Hold");
    }

    private boolean G() {
        int n = this.getKeyBind();
        return InputBinding.bound(n) && InputBinding.down(Freelook.getMc().getWindow().getHandle(), n);
    }

    public static boolean holdContinues(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        return bl && !bl2 && bl3 && bl4;
    }

    public boolean activateHeldKey() {
        if (!this.isHoldMode() || !this.G()) {
            return false;
        }
        this.l = true;
        this.enable();
        return this.isEnabled();
    }

    @Override
    public void enable() {
        if (!this.isHoldMode() || this.l) {
            super.enable();
        }
    }

    @Override
    public void disable() {
        this.l = false;
        super.disable();
    }

    @Override
    public void suspendForDisconnect() {
        if (this.isHoldMode()) {
            this.disable();
        } else {
            super.suspendForDisconnect();
        }
    }

    public static void validateHoldInput() {
        boolean bl;
        Freelook freelook = D;
        if (freelook == null || !freelook.isHoldMode() || !freelook.isEnabled()) {
            return;
        }
        MinecraftClient minecraftClient = Freelook.getMc();
        boolean bl2 = minecraftClient != null && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player.isAlive();
        if (!Freelook.holdContinues(bl2, bl = !bl2 || minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null || !minecraftClient.isWindowFocused(), AuthManager.isAuthenticated(), !bl && freelook.G())) {
            freelook.setEnabled(false);
            BlacklistLog.debug("Freelook", "Hold ended by release, screen, focus or world change; camera returned", new Object[0]);
        }
    }

    @Override
    public void setKeyBind(int n) {
        if (this.isHoldMode() && n != this.getKeyBind()) {
            this.setEnabled(false);
        }
        super.setKeyBind(n);
    }

    @Override
    public void onEnable() {
        this.L();
        BlacklistLog.debug("Freelook", "Camera passes through blocks at the selected orbit distance; activation={}", this.L.getValue());
    }

    @Override
    public void onDisable() {
        this.l = false;
        CameraState.release(CameraState.Owner.FREELOOK);
    }

    @Override
    public void onTick() {
        Freelook.validateHoldInput();
        if (this.isRuntimeActive()) {
            this.L();
        }
    }

    private void L() {
        if (Freelook.orbit() == null) {
            CameraState.release(CameraState.Owner.FREELOOK);
            return;
        }
        if (!MovementControl.enabled("Freecam")) {
            CameraState.acquire(CameraState.Owner.FREELOOK);
        }
    }

    public static FreelookOrbit orbit() {
        return t ? (S == null ? null : S.get()) : com.blacklist.loader.features.visuals.y.E;
    }

    public static void useStreamedOrbit(Supplier<FreelookOrbit> supplier) {
        if (!t) {
            throw new IllegalStateException("The streamed Freelook host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
    }

    public static boolean isActiveCamera() {
        return CameraState.owner() == CameraState.Owner.FREELOOK;
    }

    public static float getCamYaw() {
        return CameraState.yaw();
    }

    public static float getCamPitch() {
        return CameraState.pitch();
    }

    public static float getCamDist() {
        return D == null ? 4.0f : ((Double)Freelook.D.c.getValue()).floatValue();
    }
}

