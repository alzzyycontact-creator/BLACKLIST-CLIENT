/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.loader.ChestLoot
 *  com.blacklist.loader.ChestLoot$Host
 *  com.blacklist.module.modules.finding.AutoSell
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.control.CombatPortSupport;
import com.blacklist.loader.ChestLoot;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.render.BlacklistLog;
import java.util.BitSet;
import net.minecraft.util.PlayerInput;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class l3
implements ChestLoot {
    private static final int F = 2;
    private static final int d = Integer.MAX_VALUE;
    private ChestLoot.Host U;
    private MinecraftClient R;
    private int v;
    private int m;
    private int O = Integer.MAX_VALUE;
    private int q;
    private int Q;
    private GenericContainerScreenHandler L;
    private ItemStack[] p;
    private final BitSet g = new BitSet();
    private boolean t;
    private boolean f;

    public void attach(ChestLoot.Host host) {
        this.U = host;
        this.R = MinecraftClient.getInstance();
    }

    public void reset() {
        if (this.q > 0) {
            BlacklistLog.info((String)"ChestStealer", (String)"Chest finished: {} clicks, {} server corrections", (Object[])new Object[]{this.q, this.Q});
        }
        this.v = 0;
        this.m = 0;
        this.O = Integer.MAX_VALUE;
        this.q = 0;
        this.Q = 0;
        this.L = null;
        this.p = null;
        this.g.clear();
        this.t = false;
        this.f = false;
    }

    private void x(GenericContainerScreenHandler genericContainerScreenHandler, int n2) {
        if (genericContainerScreenHandler != this.L) {
            this.reset();
            this.L = genericContainerScreenHandler;
            this.v = 2;
        }
        if (this.t(genericContainerScreenHandler) && this.O <= n2) {
            this.v = Math.max(this.v, n2 + 1);
            ++this.Q;
            BlacklistLog.debug((String)"ChestStealer", (String)"Server corrected the menu; pausing {} ticks", (Object[])new Object[]{this.v});
        }
    }

    private boolean t(GenericContainerScreenHandler genericContainerScreenHandler) {
        int n2;
        boolean bl;
        boolean bl2 = bl = this.p == null || this.p.length != genericContainerScreenHandler.slots.size();
        if (!bl) {
            for (n2 = 0; n2 < this.p.length; ++n2) {
                if (ItemStack.areEqual(this.p[n2], genericContainerScreenHandler.getSlot(n2).getStack())) continue;
                bl = true;
                break;
            }
        }
        if (bl) {
            this.p = new ItemStack[genericContainerScreenHandler.slots.size()];
            for (n2 = 0; n2 < this.p.length; ++n2) {
                this.p[n2] = genericContainerScreenHandler.getSlot(n2).getStack().copy();
            }
            this.g.clear();
            this.t = false;
        }
        return bl;
    }

    private boolean T(GenericContainerScreenHandler genericContainerScreenHandler, ItemStack itemStack, int n2) {
        for (int i2 = n2; i2 < genericContainerScreenHandler.slots.size(); ++i2) {
            Slot slot = genericContainerScreenHandler.getSlot(i2);
            ItemStack itemStack2 = slot.getStack();
            if (!(itemStack2.isEmpty() ? slot.canInsert(itemStack) && slot.getMaxItemCount(itemStack) > 0 : itemStack.isStackable() && ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2) && itemStack2.getCount() < slot.getMaxItemCount(itemStack2))) continue;
            return true;
        }
        return false;
    }

    private boolean S() {
        PlayerInput playerInput = this.R.player.getLastPlayerInput();
        return playerInput.comp_3159() || playerInput.comp_3160() || playerInput.comp_3161() || playerInput.comp_3162() || playerInput.sneak() || this.R.player.isSprinting();
    }

    public void tick() {
        ScreenHandler screenHandler;
        if (!this.U.inGame() || !((screenHandler = this.R.player.currentScreenHandler) instanceof GenericContainerScreenHandler)) {
            this.reset();
            return;
        }
        GenericContainerScreenHandler genericContainerScreenHandler = (GenericContainerScreenHandler)screenHandler;
        if (AutoSell.controlsMenu((GenericContainerScreenHandler)genericContainerScreenHandler)) {
            this.reset();
            return;
        }
        int n2 = CombatPortSupport.roundTripTicks((ClientPlayerEntity)this.R.player);
        if (this.O != Integer.MAX_VALUE) {
            ++this.O;
        }
        ++this.m;
        this.x(genericContainerScreenHandler, n2);
        if (this.v > 0) {
            --this.v;
            return;
        }
        if (this.R.interactionManager == null) {
            return;
        }
        if (this.S()) {
            if (!this.f) {
                this.f = true;
                BlacklistLog.debug((String)"ChestStealer", (String)"Waiting for the player to stop moving", (Object[])new Object[0]);
            }
            return;
        }
        this.f = false;
        int n3 = genericContainerScreenHandler.getRows() * 9;
        boolean bl = false;
        for (int i2 = 0; i2 < n3; ++i2) {
            Slot slot = genericContainerScreenHandler.getSlot(i2);
            ItemStack itemStack = slot.getStack();
            if (itemStack.isEmpty()) continue;
            bl = true;
            if (this.g.get(i2) || !slot.canTakeItems(this.R.player) || !this.T(genericContainerScreenHandler, itemStack, n3)) continue;
            this.g.set(i2);
            this.R.interactionManager.clickSlot(genericContainerScreenHandler.syncId, i2, 0, SlotActionType.QUICK_MOVE, this.R.player);
            this.O = 0;
            ++this.q;
            this.t(genericContainerScreenHandler);
            this.v = this.U.delay();
            return;
        }
        if (!bl) {
            if (this.m <= n2 || this.O <= n2) {
                return;
            }
            this.R.player.closeHandledScreen();
            this.reset();
        } else if (!this.t) {
            this.t = true;
            BlacklistLog.debug((String)"ChestStealer", (String)"Waiting for inventory capacity or container update", (Object[])new Object[0]);
        }
    }
}

