/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.AirPlacement
 *  com.blacklist.loader.AirPlacement$Host
 *  com.blacklist.module.Module
 */
package com.blacklist.loader.features.automation;

import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.Swings;
import com.blacklist.loader.AirPlacement;
import com.blacklist.module.Module;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class l
implements AirPlacement {
    private final MinecraftClient y = MinecraftClient.getInstance();
    private int T;
    private AirPlacement.Host a;

    public void reset() {
        this.T = 0;
    }

    public void tick(AirPlacement.Host host) {
        Object object;
        Object object2;
        this.a = host;
        if (this.y.player.age < this.T || !(this.y.player.getMainHandStack().getItem() instanceof BlockItem)) {
            return;
        }
        if (host.legit()) {
            BlockHitResult blockHitResult;
            Object object3 = this.y.crosshairTarget;
            if (object3 instanceof BlockHitResult && (blockHitResult = (BlockHitResult)object3).getType() == HitResult.Type.field_1332) {
                object3 = blockHitResult.getBlockPos().method_10093(blockHitResult.getSide());
                PlacementControl.requestPlace((Module)host.module(), (BlockPos)object3, (Item)this.y.player.getMainHandStack().getItem(), (double)host.range(), (boolean)false, (boolean)false, () -> host.ready() && this.y.options.useKey.isPressed(), bl -> {
                    this.T = this.y.player.age + Math.max(4, host.delay());
                    host.status(bl != false ? "Placed" : "Placement rejected");
                });
            }
            return;
        }
        Object object4 = null;
        Object object5 = this.y.crosshairTarget;
        if (object5 instanceof BlockHitResult && ((BlockHitResult)(object2 = (BlockHitResult)object5)).getType() == HitResult.Type.field_1332 && PlacementControl.replaceable((BlockPos)(object5 = ((BlockHitResult)object2).getBlockPos().method_10093(((BlockHitResult)object2).getSide())))) {
            object4 = object5;
        }
        if (object4 == null) {
            object2 = this.y.player.getEyePos();
            object5 = this.y.player.getRotationVector();
            object = null;
            double d2 = Math.min(host.range(), this.y.player.getBlockInteractionRange());
            for (double d3 = 0.5; d3 <= d2; d3 += 0.25) {
                BlockPos blockPos = BlockPos.ofFloored(((Vec3d)object2).add(((Vec3d)object5).multiply(d3)));
                if (blockPos.equals(object)) continue;
                object = blockPos;
                if (this.R(blockPos) == null) continue;
                object4 = blockPos;
                break;
            }
        }
        if (object4 == null) {
            host.status("No supported position along view");
            return;
        }
        object2 = ((BlockPos)object4).toImmutable();
        object5 = this.y.player.getMainHandStack().getItem();
        object = this.y.world;
        ClientPlayerEntity clientPlayerEntity = this.y.player;
        int n2 = this.y.player.age;
        InteractionController.requestUse((Module)host.module(), () -> this.Q((BlockPos)object2, host), () -> this.o(host, (Item)object5, object, clientPlayerEntity, n2, (BlockPos)object2));
    }

    private BlockPos F(BlockPos blockPos) {
        Object object;
        HitResult hitResult = this.y.crosshairTarget;
        if (hitResult instanceof BlockHitResult && ((BlockHitResult)(object = (BlockHitResult)hitResult)).getType() == HitResult.Type.field_1332 && ((BlockHitResult)object).getBlockPos().method_10093(((BlockHitResult)object).getSide()).equals(blockPos)) {
            return blockPos;
        }
        object = this.y.player.getEyePos();
        for (double d2 = 0.5; d2 <= Math.min(this.a.range(), this.y.player.getBlockInteractionRange()); d2 += 0.25) {
            if (!BlockPos.ofFloored(((Vec3d)object).add(this.y.player.getRotationVector().multiply(d2))).equals(blockPos)) continue;
            return blockPos;
        }
        return null;
    }

    private BlockHitResult R(BlockPos blockPos) {
        Direction[] DirectionArray;
        if (!PlacementControl.replaceable((BlockPos)blockPos) || !((DirectionArray = this.y.player.getMainHandStack().getItem()) instanceof BlockItem)) {
            return null;
        }
        BlockItem blockItem = (BlockItem)DirectionArray;
        for (Direction direction : Direction.values()) {
            BlockState blockState;
            BlockState blockState2;
            BlockPos blockPos2 = blockPos.method_10093(direction);
            if (!this.y.world.isChunkLoaded(blockPos2) || (blockState2 = this.y.world.getBlockState(blockPos2)).isReplaceable() || blockState2.getCollisionShape(this.y.world, blockPos2).isEmpty()) continue;
            Direction direction2 = direction.getOpposite();
            Vec3d vec3d = Vec3d.ofCenter(blockPos2).add((double)direction2.getOffsetX() * 0.5, (double)direction2.getOffsetY() * 0.5, (double)direction2.getOffsetZ() * 0.5);
            double d2 = Math.min(this.a.range(), this.y.player.getBlockInteractionRange());
            if (this.y.player.getEyePos().squaredDistanceTo(vec3d) > d2 * d2) continue;
            BlockHitResult blockHitResult = new BlockHitResult(vec3d, direction2, blockPos2, false);
            ItemPlacementContext itemPlacementContext = new ItemPlacementContext(this.y.player, Hand.field_5808, this.y.player.getMainHandStack(), blockHitResult);
            if (!itemPlacementContext.canPlace() || !itemPlacementContext.getBlockPos().equals(blockPos) || (blockState = blockItem.getBlock().getPlacementState(itemPlacementContext)) == null || !blockState.canPlaceAt(this.y.world, blockPos) || !this.y.world.canPlace(blockState, blockPos, ShapeContext.ofPlacement(this.y.player))) continue;
            return blockHitResult;
        }
        return null;
    }

    public void close() {
        if (this.a == null) {
            return;
        }
        PlacementControl.cancel((Module)this.a.module());
        InteractionController.cancel((Module)this.a.module());
    }

    private /* synthetic */ boolean o(AirPlacement.Host host, Item item, Object object, Object object2, int n2, BlockPos blockPos) {
        return host.ready() && this.y.options.useKey.isPressed() && this.y.player.getMainHandStack().isOf(item) && PlacementControl.intentCurrent((Object)object, (Object)this.y.world, (Object)object2, (Object)this.y.player, (int)n2, (int)this.y.player.age) && blockPos.equals(this.F(blockPos)) && this.R(blockPos) != null;
    }

    private /* synthetic */ void Q(BlockPos blockPos, AirPlacement.Host host) {
        BlockHitResult blockHitResult = this.R(blockPos);
        if (blockHitResult == null) {
            return;
        }
        boolean bl = this.y.interactionManager.interactBlock(this.y.player, Hand.field_5808, blockHitResult).isAccepted();
        if (bl) {
            Swings.use((LivingEntity)this.y.player, (Hand)Hand.field_5808);
        }
        this.T = this.y.player.age + Math.max(1, host.delay());
        host.status(bl ? "Placed" : "Server or placement context rejected action");
    }
}

