/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoRespawn
extends Module {
    private ClientPlayerEntity i;
    private ClientWorld d;

    public AutoRespawn() {
        super("AutoRespawn", "Respawns you right away when you die", Category.PLAYER, -1);
    }

    @Override
    protected boolean canActivateWhileDead() {
        return true;
    }

    @Override
    public void onEnable() {
        this.N();
        BlacklistLog.info("AutoRespawn", "Active; waiting for death or respawn confirmation", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.N();
    }

    @Override
    public void suspendForDisconnect() {
        this.N();
        super.suspendForDisconnect();
    }

    private void N() {
        if (!this.isInGame() || AutoRespawn.mc.player != this.i || AutoRespawn.mc.world != this.d || AutoRespawn.mc.player.isAlive()) {
            this.i = null;
            this.d = null;
        }
    }

    @Override
    public void onTick() {
        this.N();
        if (!this.isInGame() || !AutoRespawn.mc.player.isDead() || this.i != null) {
            return;
        }
        this.i = AutoRespawn.mc.player;
        this.d = AutoRespawn.mc.world;
        AutoRespawn.mc.player.requestRespawn();
        mc.setScreen(null);
        BlacklistLog.info("AutoRespawn", "Requested respawn; waiting for server confirmation", new Object[0]);
    }
}

