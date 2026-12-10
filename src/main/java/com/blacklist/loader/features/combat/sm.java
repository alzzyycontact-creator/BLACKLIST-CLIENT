/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.loader.AnchorPress
 *  com.blacklist.loader.AnchorPress$Host
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.PlacementControl;
import com.blacklist.loader.AnchorPress;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;

public final class sm
implements AnchorPress {
    private final MinecraftClient y = MinecraftClient.getInstance();
    private boolean p;
    private boolean k;
    private int r = -1;
    private long q;
    private long e;

    public boolean claimed() {
        return this.p;
    }

    public void tick(AnchorPress.Host host, long l5) {
        if (this.p && !this.k && !host.spam()) {
            return;
        }
        BlockHitResult blockHitResult = host.anchorTarget();
        if (blockHitResult == null) {
            return;
        }
        this.k = true;
        this.p = true;
        BlockPos blockPos = blockHitResult.getBlockPos().toImmutable();
        if (this.s(blockPos) == 0) {
            this.N(host, blockPos, l5);
        } else {
            this.t(host, blockPos, l5);
        }
    }

    private void N(AnchorPress.Host host, BlockPos blockPos, long l5) {
        if (l5 - this.e < host.chargeDelay()) {
            host.status("Waiting for Charge Delay");
            return;
        }
        int n2 = this.N();
        if (n2 == -1) {
            host.status("No glowstone in hotbar");
            return;
        }
        if (!this.h(host, n2, l5)) {
            host.status("Waiting for Delay");
            return;
        }
        this.w(host, blockPos, Items.GLOWSTONE, "Charging anchor", () -> this.s(blockPos) == 0, bl -> {
            this.e = System.currentTimeMillis();
            BlacklistLog.info((String)"AnchorMacro", (String)"Charge at {}: {}", (Object[])new Object[]{blockPos.toShortString(), bl != false ? "sent" : "rejected"});
        });
    }

    private void t(AnchorPress.Host host, BlockPos blockPos, long l5) {
        if (!this.h(host, host.totemSlot(), l5)) {
            host.status("Waiting for Delay");
            return;
        }
        if (!host.autoExplode()) {
            this.k = false;
            host.status("Holding totem slot");
            return;
        }
        ItemStack itemStack = this.y.player.getMainHandStack();
        if (itemStack.isOf(Items.GLOWSTONE) || this.y.player.getOffHandStack().isOf(Items.GLOWSTONE)) {
            host.status("Glowstone in hand blocks detonation");
            return;
        }
        this.w(host, blockPos, itemStack.isEmpty() ? Items.AIR : itemStack.getItem(), "Detonating anchor", () -> this.s(blockPos) > 0, bl -> {
            if (bl.booleanValue()) {
                this.k = false;
            }
            BlacklistLog.info((String)"AnchorMacro", (String)"Detonation at {}: {}", (Object[])new Object[]{blockPos.toShortString(), bl != false ? "sent" : "rejected"});
        });
    }

    private void w(AnchorPress.Host host, BlockPos blockPos, Item item, String string, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
        boolean bl = PlacementControl.requestUse((Module)host.module(), (BlockPos)blockPos, (Item)item, (double)this.y.player.getBlockInteractionRange(), (boolean)false, (boolean)false, (BooleanSupplier)booleanSupplier, consumer);
        host.status(bl ? string : "Aim at the anchor within reach");
    }

    private int s(BlockPos blockPos) {
        BlockState blockState = this.y.world.getBlockState(blockPos);
        return blockState.isOf(Blocks.RESPAWN_ANCHOR) ? blockState.get(RespawnAnchorBlock.CHARGES) : 0;
    }

    private int N() {
        PlayerInventory playerInventory = this.y.player.getInventory();
        if (this.y.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
            return playerInventory.getSelectedSlot();
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!playerInventory.getStack(i2).isOf(Items.GLOWSTONE)) continue;
            return i2;
        }
        return -1;
    }

    private boolean h(AnchorPress.Host host, int n2, long l5) {
        PlayerInventory playerInventory = this.y.player.getInventory();
        long l9 = host.switchDelay();
        if (playerInventory.getSelectedSlot() == n2) {
            return n2 != this.r || l5 - this.q >= l9;
        }
        playerInventory.setSelectedSlot(n2);
        this.r = n2;
        this.q = l5;
        return l9 == 0L;
    }

    public void endPress() {
        this.k = false;
        this.p = false;
        this.r = -1;
        this.q = 0L;
    }

    public void reset() {
        this.e = 0L;
        this.endPress();
    }
}

