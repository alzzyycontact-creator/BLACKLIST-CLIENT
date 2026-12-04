/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.finding.SellCycle$HomeReplacement
 *  com.blacklist.loader.HomeReplacer
 *  com.blacklist.loader.HomeReplacer$Host
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.finding.SellCycle;
import com.blacklist.loader.HomeReplacer;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public final class mg
implements HomeReplacer {
    private HomeReplacer.Host z;
    private Module Q;
    private MinecraftClient h;
    private Object g;
    private Object x;
    private Object w;
    private final SellCycle.HomeReplacement T = new SellCycle.HomeReplacement();
    private int o;

    public void attach(HomeReplacer.Host host) {
        this.z = host;
        this.Q = host.module();
        this.h = MinecraftClient.getInstance();
    }

    public int pendingSlot() {
        return this.T.pending() ? this.o : 0;
    }

    public void enable() {
        this.disable();
        if (!this.z.inGame() || this.h.player.networkHandler == null) {
            this.Q.disable();
            return;
        }
        this.g = this.h.player;
        this.x = this.h.world;
        this.w = this.h.player.networkHandler;
        this.o = this.z.homeSlot();
        this.T.begin(this.o, System.nanoTime());
        this.h.player.networkHandler.sendChatCommand("delhome " + this.o);
        BlacklistLog.debug((String)"HomeMacro", (String)"Delete sent for home {}; replacement waits one second", (Object[])new Object[]{this.o});
    }

    public void tick() {
        if (!this.T.pending()) {
            return;
        }
        if (!this.z.inGame() || this.h.player != this.g || this.h.world != this.x || this.h.player.networkHandler != this.w || !this.h.player.isAlive()) {
            BlacklistLog.debug((String)"HomeMacro", (String)"Replacement cancelled because the active session changed", (Object[])new Object[0]);
            this.Q.disable();
            return;
        }
        int n2 = this.T.poll(System.nanoTime());
        if (n2 == 0) {
            return;
        }
        this.h.player.networkHandler.sendChatCommand("sethome " + this.o);
        if (this.z.feedback()) {
            this.h.getMessageHandler().onGameMessage(Text.literal("[Blacklist] Home " + this.o + " replacement command sent."), false);
        }
        BlacklistLog.debug((String)"HomeMacro", (String)"Replacement command sent for home {}", (Object[])new Object[]{this.o});
        this.Q.disable();
    }

    public void disable() {
        this.T.cancel();
        this.o = 0;
        this.w = null;
        this.x = null;
        this.g = null;
    }
}

