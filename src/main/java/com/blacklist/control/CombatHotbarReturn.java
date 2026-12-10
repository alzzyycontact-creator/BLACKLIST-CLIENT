/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CombatSlotState;
import com.blacklist.control.ControlServices;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AutoTotem;
import com.blacklist.module.modules.combat.LungeSwap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class CombatHotbarReturn {
    private static CombatHotbarReturn N;
    private final Module m;
    private final CombatSlotState i = new CombatSlotState();
    private ClientPlayerEntity R;
    private Object d;

    public CombatHotbarReturn(Module module) {
        this.m = module;
    }

    public boolean owned() {
        return this.i.holding();
    }

    public boolean holdingSelection() {
        return this.owned() && this.x() && N == this && this.i.owns(this.R.getInventory().getSelectedSlot());
    }

    public static boolean available(Module module) {
        if (N != null && !N.x()) {
            N.C();
        }
        if (N != null && CombatHotbarReturn.N.m != module || AutoTotem.wantsHotbar()) {
            return false;
        }
        LungeSwap lungeSwap = ControlServices.module(LungeSwap.class);
        return lungeSwap == null || lungeSwap == module || !lungeSwap.ownsHotbar();
    }

    public boolean take(ClientPlayerEntity clientPlayerEntity, int n) {
        int n2;
        if (n < 0 || n >= 9 || clientPlayerEntity == null || !CombatHotbarReturn.available(this.m)) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (clientPlayerEntity != minecraftClient.player || clientPlayerEntity.getEntityWorld() != minecraftClient.world) {
            return false;
        }
        if (this.owned() && !this.x()) {
            this.C();
        }
        if ((n2 = clientPlayerEntity.getInventory().getSelectedSlot()) == n && !this.owned()) {
            return true;
        }
        this.i.take(n2, n);
        this.R = clientPlayerEntity;
        this.d = minecraftClient.world;
        N = this;
        clientPlayerEntity.getInventory().setSelectedSlot(n);
        return true;
    }

    public void tick(MinecraftClient minecraftClient, boolean bl) {
        if (!this.owned()) {
            return;
        }
        if (!this.x()) {
            this.C();
            return;
        }
        if (AutoTotem.wantsHotbar()) {
            if (N == this) {
                N = null;
            }
        } else if (minecraftClient.currentScreen == null && !CombatPortSupport.actedThisTick(this.R)) {
            this.drop(minecraftClient, bl);
        }
    }

    public void drop(MinecraftClient minecraftClient, boolean bl) {
        boolean bl2 = this.x();
        int n = this.i.restore(bl2 ? this.R.getInventory().getSelectedSlot() : -1, bl && bl2);
        if (n >= 0) {
            this.R.getInventory().setSelectedSlot(n);
        }
        this.C();
    }

    private boolean x() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return this.R != null && this.R == minecraftClient.player && this.d == minecraftClient.world && this.R.isAlive();
    }

    private void C() {
        if (N == this) {
            N = null;
        }
        this.i.clear();
        this.R = null;
        this.d = null;
    }
}

