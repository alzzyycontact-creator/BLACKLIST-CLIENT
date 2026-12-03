/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.world;

import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.control.RotationController;
import com.blacklist.world.NativeMining;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.Screen;

public abstract class WorldAutomation
extends Module {
    private String j = "Waiting";
    private Object f;
    private long R;
    private int P;
    private int S;

    protected WorldAutomation(String string, String string2) {
        super(string, string2, Category.PLAYER, -1);
    }

    protected final BooleanSetting flag(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    protected final NumberSetting number(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public final boolean ready() {
        return this.waitReason() == null && InteractionController.allowed(this);
    }

    private boolean D() {
        long l = WorldAutomation.mc.world.getTime();
        if (this.f != WorldAutomation.mc.player) {
            this.f = WorldAutomation.mc.player;
            this.R = l;
            this.P = WorldAutomation.mc.player.age;
            this.S = 0;
        } else if (l != this.R) {
            this.S = WorldAutomation.mc.player.age == this.P ? this.S + 1 : 0;
            this.R = l;
            this.P = WorldAutomation.mc.player.age;
        }
        return this.S < 2;
    }

    public final String waitReason() {
        WorldAutomation.getMc();
        if (!this.isRuntimeActive()) {
            return "Waiting to start";
        }
        if (WorldAutomation.mc.player == null || WorldAutomation.mc.world == null || WorldAutomation.mc.interactionManager == null) {
            return "Waiting for the world";
        }
        if (!WorldAutomation.mc.player.isAlive()) {
            return "Waiting to respawn";
        }
        if (WorldAutomation.mc.player.isSpectator()) {
            return "Paused in spectator mode";
        }
        Screen screen2 = WorldAutomation.mc.currentScreen;
        if (!InteractionController.screenAllowed(screen2 != null, this)) {
            return "Paused while a screen is open";
        }
        if (CameraState.free()) {
            return "Paused while Freecam is on";
        }
        if (mc.getOverlay() != null) {
            return "Waiting for the loading screen";
        }
        if (!WorldAutomation.mc.player.networkHandler.isLoaded() || !this.D()) {
            return "Waiting for the world to load";
        }
        if (!this.allowsScreenInteractions() && !mc.isWindowFocused()) {
            return "Paused while the game is unfocused";
        }
        if (WorldAutomation.mc.player.isUsingItem()) {
            return "Paused while an item is in use";
        }
        if (mc.isWindowFocused() && screen2 == null && WorldAutomation.mc.options.attackKey.isPressed()) {
            return "Paused while you hold attack";
        }
        return null;
    }

    protected boolean holdsToolBetweenBlocks() {
        return false;
    }

    public boolean aimsAtOpenFaces(BlockPos blockPos) {
        return false;
    }

    public boolean aimFaceAllowed(BlockPos blockPos, Direction direction) {
        return true;
    }

    public boolean aimsAtFaceCentre(BlockPos blockPos) {
        return false;
    }

    public void digFinished(BlockPos blockPos) {
    }

    protected void aimAt(Vec3d vec3d, float f) {
        float[] fArray = RotationController.toward(WorldAutomation.mc.player.getEyePos(), vec3d);
        double d = Math.max(Math.abs(MathHelper.wrapDegrees((float)(fArray[0] - WorldAutomation.mc.player.getYaw()))), Math.abs(fArray[1] - WorldAutomation.mc.player.getPitch()));
        RotationController.request(this, RotationController.Owner.PLACEMENT, fArray[0], fArray[1], d <= (double)f ? 1.0 : (double)f / d);
    }

    public final void status(String string) {
        if (!string.equals(this.j)) {
            this.j = string;
            BlacklistLog.debug(this.getName(), "State: {}", string);
        }
    }

    @Override
    public String getStatus() {
        return this.j;
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        WorldAutomation.getMc();
        this.status("Waiting");
        BlacklistLog.info(this.getName(), this.allowsScreenInteractions() ? "World automation enabled; mining continues in screens and while unfocused; manual movement, mining, item use and freecam yield control" : "World automation enabled; manual mining, item use, screens and focus loss pause actions", new Object[0]);
    }

    @Override
    public void onDisable() {
        InteractionController.cancel(this);
        NativeMining.release(this);
        this.status("Waiting");
    }
}

