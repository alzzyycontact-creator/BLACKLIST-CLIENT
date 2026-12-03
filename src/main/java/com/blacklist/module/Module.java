/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module;

import com.blacklist.protection.ReleaseLicense;
import com.blacklist.auth.AuthManager;
import com.blacklist.control.InputBinding;
import com.blacklist.module.Category;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public abstract class Module {
    private final String a;
    private final String V;
    private final Category X;
    private int I;
    private boolean y;
    private boolean E;
    public boolean e;
    private ModeSetting Z;
    private final List<Setting<?>> q = new ArrayList();
    protected static MinecraftClient mc = null;

    protected static MinecraftClient getMc() {
        if (mc == null) {
            mc = MinecraftClient.getInstance();
        }
        return mc;
    }

    public Module(String string, String string2, Category category, int n) {
        this.a = string;
        this.V = string2;
        this.X = category;
        this.I = n;
        this.y = false;
    }

    public void toggle() {
        if (this.y) {
            this.disable();
        } else {
            this.enable();
        }
    }

    public void enable() {
        if (this.y) {
            return;
        }
        this.y = true;
        this.E = true;
        this.activatePending();
        if (this.y) {
            BlacklistLog.info("Module", "Enabled {}", this.a);
        }
    }

    public void activatePending() {
        boolean bl;
        boolean bl2;
        boolean bl3 = false;
        if (!this.y || !this.E) {
            return;
        }
        int n = (this.y ? 1 : 0) | (this.E ? 2 : 0) | (bl3 ? 4 : 0) | ((bl2 = (bl3 = this.isOperational()) && this.isInGame()) ? 8 : 0) | ((bl = bl2 && (Module.getMc().player.isAlive() || this.canActivateWhileDead())) ? 16 : 0);
        if (!ReleaseLicense.activation(n)) {
            return;
        }
        this.W();
    }

    private void W() {
        this.E = false;
        try {
            this.onEnable();
        }
        catch (ReleaseLicense.ActivationDeferred activationDeferred) {
            this.E = true;
            BlacklistLog.debug("Auth", "Deferred {} activation until authorization renews", this.a);
        }
        catch (RuntimeException runtimeException) {
            this.y = false;
            try {
                this.onDisable();
            }
            catch (RuntimeException runtimeException2) {
                runtimeException.addSuppressed(runtimeException2);
            }
            BlacklistLog.error("Module", "Enable failed: " + this.a, runtimeException);
        }
    }

    public void disable() {
        this.e = false;
        if (!this.y) {
            return;
        }
        this.y = false;
        try {
            if (!this.E) {
                this.onDisable();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Module", "Disable failed: " + this.a, runtimeException);
        }
        this.E = false;
        BlacklistLog.info("Module", "Disabled {}", this.a);
    }

    public void suspendForDisconnect() {
        if (this.e) {
            this.disable();
            return;
        }
        if (!this.y || this.E) {
            return;
        }
        try {
            this.onDisable();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Module", "Disconnect cleanup failed: " + this.a, runtimeException);
        }
        this.E = true;
    }

    protected boolean canActivateWhileDead() {
        return false;
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick() {
    }

    public boolean allowsScreenInteractions() {
        return false;
    }

    public boolean allowsDetachedCamera() {
        return false;
    }

    public TickPhase getTickPhase() {
        return TickPhase.SIMULATION;
    }

    protected <T extends Setting<?>> T addSetting(T t) {
        this.q.add(t);
        return t;
    }

    public List<Setting<?>> getSettings() {
        return this.q;
    }

    public boolean hasSettings() {
        return !this.q.isEmpty();
    }

    protected ClientPlayerEntity getPlayer() {
        MinecraftClient minecraftClient = Module.getMc();
        return minecraftClient != null ? minecraftClient.player : null;
    }

    protected boolean isInGame() {
        MinecraftClient minecraftClient = Module.getMc();
        return minecraftClient != null && minecraftClient.player != null && minecraftClient.world != null;
    }

    public String getName() {
        return this.a;
    }

    public String getDisplayName() {
        return this.a;
    }

    public List<String> getSearchAliases() {
        return List.of();
    }

    public String getDescription() {
        return this.V;
    }

    public Category getCategory() {
        return this.X;
    }

    public int getKeyBind() {
        return this.I;
    }

    public void setKeyBind(int n) {
        if (n != this.I) {
            this.I("Keybind changed");
        }
        this.I = n;
    }

    public final void offerHoldKeybind() {
        if (this.keybindMode() != null) {
            return;
        }
        this.Z = this.addSetting(new ModeSetting("Keybind Mode", "Toggle switches the module with each press; Hold keeps it on only while the key is held", "Toggle", "Toggle", "Hold"));
        this.Z.onChange(string -> this.I("Keybind Mode changed"));
    }

    public ModeSetting keybindMode() {
        return this.Z;
    }

    public boolean holdsKeybind() {
        return this.Z != null && this.Z.is("Hold");
    }

    public boolean activateHeldBind() {
        MinecraftClient minecraftClient = Module.getMc();
        if (!this.holdsKeybind() || minecraftClient == null || minecraftClient.getWindow() == null || !InputBinding.down(minecraftClient.getWindow().getHandle(), this.I)) {
            return false;
        }
        boolean bl = this.y;
        this.e = true;
        if (bl) {
            BlacklistLog.debug("Input", "{} shortcut now holds the enabled module", this.a);
            return false;
        }
        this.enable();
        if (!this.y) {
            this.e = false;
        }
        return this.y;
    }

    public void validateHeldBind() {
        if (!this.e) {
            return;
        }
        if (!this.y) {
            this.e = false;
            return;
        }
        MinecraftClient minecraftClient = Module.getMc();
        String string = null;
        if (!this.holdsKeybind()) {
            string = "Keybind Mode changed";
        } else if (minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.player.isAlive()) {
            string = "no live player";
        } else if (minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null) {
            string = "screen opened";
        } else if (!minecraftClient.isWindowFocused()) {
            string = "window lost focus";
        } else if (!AuthManager.isAuthenticated()) {
            string = "authorization unavailable";
        } else if (!InputBinding.down(minecraftClient.getWindow().getHandle(), this.I)) {
            string = "key released";
        }
        if (string != null) {
            this.I(string);
        }
    }

    private void I(String string) {
        if (!this.e) {
            return;
        }
        BlacklistLog.debug("Input", "{} hold ended: {}", this.a, string);
        this.disable();
    }

    public boolean isEnabledPreference() {
        return this.y && !this.e;
    }

    public boolean isRuntimeActive() {
        return this.isOperational() && !this.E;
    }

    public boolean isOperational() {
        return this.y && ModuleEnvironment.permits(this);
    }

    public String getStatus() {
        return "";
    }

    public Set<NetworkImpact> getCurrentNetworkImpacts() {
        return this.getNetworkImpacts();
    }

    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of();
    }

    public boolean isEnabled() {
        return this.y;
    }

    public void setEnabled(boolean bl) {
        if (bl) {
            this.enable();
        } else {
            this.disable();
        }
    }

    public static enum TickPhase {

        CAMERA,
        INTENT,
        SIMULATION,
        CONSTRAINT;

    }
}

