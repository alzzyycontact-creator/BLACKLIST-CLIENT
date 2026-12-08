/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.loader.AnchorCycle
 *  com.blacklist.loader.AnchorCycle$Host
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.PlacementControl;
import com.blacklist.loader.AnchorCycle;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.function.BooleanSupplier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;

public final class s7
implements AnchorCycle {
    private final MinecraftClient H = MinecraftClient.getInstance();
    private e D = e.j;
    private BlockPos u;
    private long O;
    private long p;
    private Module P;

    public boolean active() {
        return this.D != e.j;
    }

    public void tick(AnchorCycle.Host host, boolean bl2) {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        this.P = host.module();
        if (bl2 && this.D == e.j && (hitResult = this.H.crosshairTarget) instanceof BlockHitResult && this.H.world.getBlockState((blockHitResult = (BlockHitResult)hitResult).getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            this.u = blockHitResult.getBlockPos().toImmutable();
            this.D = e.H;
            this.O = this.H.world.getTime();
            this.p = 0L;
            BlacklistLog.debug((String)"AnchorTap", (String)"Anchor cycle started at {}", (Object[])new Object[]{this.u});
        }
        if (this.D == e.j || this.u == null) {
            return;
        }
        long l5 = this.H.world.getTime();
        if (!this.H.world.isChunkLoaded(this.u) || this.H.player.isUsingItem()) {
            this.clear(host, "Anchor cycle cancelled");
            return;
        }
        if (l5 - this.O > 40L) {
            this.clear(host, "Anchor response timed out");
            return;
        }
        if (l5 < this.p) {
            return;
        }
        BlockState blockState = this.H.world.getBlockState(this.u);
        boolean bl3 = blockState.isOf(Blocks.RESPAWN_ANCHOR);
        Module module = host.module();
        switch (this.D.ordinal()) {
            case 1: {
                if (!bl3) {
                    this.clear(host, "Anchor no longer exists");
                    return;
                }
                if (blockState.get(RespawnAnchorBlock.CHARGES) > 0) {
                    this.Q(host, e.m);
                    return;
                }
                this.j(host, Items.GLOWSTONE, e.L, () -> this.H.world.getBlockState(this.u).isOf(Blocks.RESPAWN_ANCHOR) && this.H.world.getBlockState(this.u).get(RespawnAnchorBlock.CHARGES) == 0);
                break;
            }
            case 2: {
                if (!bl3) {
                    this.clear(host, "Anchor removed before charging");
                    break;
                }
                if (blockState.get(RespawnAnchorBlock.CHARGES) > 0) {
                    this.Q(host, e.m);
                    break;
                }
                if (l5 - this.O <= 8L) break;
                this.clear(host, "Anchor charge not confirmed");
                break;
            }
            case 3: {
                if (!host.safeAnchor()) {
                    this.Q(host, e.h);
                    return;
                }
                BlockPos blockPos = this.b();
                if (!PlacementControl.replaceable((BlockPos)blockPos)) {
                    BlockState blockState2 = this.H.world.getBlockState(blockPos);
                    if (blockState2.isOf(Blocks.OBSIDIAN) || blockState2.isOf(Blocks.CRYING_OBSIDIAN) || blockState2.isOf(Blocks.BEDROCK)) {
                        this.Q(host, e.h);
                    } else {
                        this.clear(host, "Safe Anchor shield position occupied by another block");
                    }
                    return;
                }
                if (this.H.player.getBoundingBox().intersects(new Box(blockPos))) {
                    this.clear(host, "No safe shield position outside your body");
                    return;
                }
                if (PlacementControl.slot((Item)Items.OBSIDIAN, (boolean)host.autoSwitch()) == -1) {
                    this.clear(host, "Safe Anchor requires hotbar obsidian");
                    return;
                }
                boolean bl4 = PlacementControl.requestPlace((Module)module, (BlockPos)blockPos, (Item)Items.OBSIDIAN, (double)host.range(), (boolean)host.visible(), (boolean)host.autoSwitch(), () -> this.D == e.m && this.p() && !this.H.player.getBoundingBox().intersects(new Box(blockPos)), bl -> {
                    if (bl.booleanValue()) {
                        this.p = this.H.world.getTime() + (long)Math.max(1, host.delay());
                        host.status("Waiting for obsidian shield");
                    }
                });
                if (bl4) break;
                host.status("Aim at a reachable shield support");
                break;
            }
            case 4: {
                if (!this.p()) {
                    this.clear(host, "Charged anchor no longer exists");
                    return;
                }
                if (this.H.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, this.u).booleanValue()) {
                    this.clear(host, "Anchors set spawn here; detonation skipped");
                    return;
                }
                if (this.H.player.getOffHandStack().isOf(Items.GLOWSTONE) && blockState.get(RespawnAnchorBlock.CHARGES) < 4) {
                    host.status("Move offhand glowstone before detonation");
                    return;
                }
                Item item2 = this.y(host);
                if (item2 == null) {
                    this.clear(host, "A non-glowstone hotbar item is required");
                    return;
                }
                this.j(host, item2, e.v, () -> this.p() && (!this.H.player.getOffHandStack().isOf(Items.GLOWSTONE) || this.H.world.getBlockState(this.u).get(RespawnAnchorBlock.CHARGES) == 4) && this.H.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, this.u) == false);
                break;
            }
            case 5: {
                if (!bl3) {
                    if (host.airReplace() && PlacementControl.replaceable((BlockPos)this.u)) {
                        this.Q(host, e.q);
                        break;
                    }
                    this.clear(host, "Anchor cycle complete");
                    break;
                }
                if (l5 - this.O <= 8L) break;
                this.clear(host, "Anchor removal not confirmed");
                break;
            }
            case 6: {
                if (!PlacementControl.replaceable((BlockPos)this.u)) {
                    this.clear(host, "Replacement position occupied");
                    return;
                }
                if (PlacementControl.slot((Item)Items.RESPAWN_ANCHOR, (boolean)host.autoSwitch()) == -1) {
                    this.clear(host, "Replacement anchor missing from hotbar");
                    return;
                }
                boolean bl5 = PlacementControl.requestPlace((Module)module, (BlockPos)this.u, (Item)Items.RESPAWN_ANCHOR, (double)host.range(), (boolean)host.visible(), (boolean)host.autoSwitch(), () -> this.D == e.q && PlacementControl.replaceable((BlockPos)this.u), bl -> {
                    if (bl.booleanValue()) {
                        this.Q(host, e.F);
                    }
                });
                if (bl5) break;
                host.status("Aim at a reachable replacement support");
                break;
            }
            case 7: {
                if (bl3) {
                    this.clear(host, "Anchor replacement complete");
                    break;
                }
                if (l5 - this.O <= 8L) break;
                this.clear(host, "Anchor replacement not confirmed");
                break;
            }
        }
    }

    private BlockPos b() {
        Vec3d vec3d = this.H.player.getEntityPos().subtract(Vec3d.ofCenter(this.u));
        Direction direction = Math.abs(vec3d.x) > Math.abs(vec3d.z) ? (vec3d.x >= 0.0 ? Direction.EAST : Direction.WEST) : (vec3d.z >= 0.0 ? Direction.SOUTH : Direction.NORTH);
        return this.u.offset(direction);
    }

    private boolean p() {
        return this.u != null && this.H.world.getBlockState(this.u).isOf(Blocks.RESPAWN_ANCHOR) && this.H.world.getBlockState(this.u).get(RespawnAnchorBlock.CHARGES) > 0;
    }

    private Item y(AnchorCycle.Host host) {
        ItemStack itemStack = this.H.player.getMainHandStack();
        if (!itemStack.isOf(Items.GLOWSTONE)) {
            return itemStack.getItem();
        }
        if (host.autoSwitch()) {
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack2 = this.H.player.getInventory().getStack(i2);
                if (itemStack2.isOf(Items.GLOWSTONE)) continue;
                return itemStack2.getItem();
            }
        }
        return null;
    }

    private void j(AnchorCycle.Host host, Item item2, e e2, BooleanSupplier booleanSupplier) {
        if (PlacementControl.slot((Item)item2, (boolean)host.autoSwitch()) == -1) {
            this.clear(host, "Required anchor item missing from hotbar");
            return;
        }
        e e3 = this.D;
        boolean bl2 = PlacementControl.requestUse((Module)host.module(), (BlockPos)this.u, (Item)item2, (double)host.range(), (boolean)host.visible(), (boolean)host.autoSwitch(), () -> this.D == e3 && booleanSupplier.getAsBoolean(), bl -> {
            if (bl.booleanValue()) {
                this.Q(host, e2);
                this.p = this.H.world.getTime() + (long)Math.max(1, host.delay());
            } else {
                host.status("Anchor interaction rejected; retrying");
            }
        });
        if (!bl2) {
            host.status("Aim at the anchor within native reach");
        }
    }

    private void Q(AnchorCycle.Host host, e e2) {
        this.D = e2;
        this.O = this.H.world.getTime();
        host.status(e2.name().toLowerCase().replace('_', ' '));
    }

    public void clear(AnchorCycle.Host host, String string) {
        PlacementControl.cancel((Module)host.module());
        if (this.D != e.j) {
            BlacklistLog.debug((String)"AnchorTap", (String)"{}", (Object[])new Object[]{string});
        }
        this.D = e.j;
        this.u = null;
        this.O = 0L;
        this.p = 0L;
        host.status(string);
    }

    public void forget() {
        if (this.P != null) {
            PlacementControl.cancel((Module)this.P);
        }
        this.D = e.j;
        this.u = null;
        this.O = 0L;
        this.p = 0L;
    }

    private static enum e {

        j,
        H,
        L,
        m,
        h,
        v,
        q,
        F;

    }
}

