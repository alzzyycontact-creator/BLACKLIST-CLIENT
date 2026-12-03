/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.util.Hand
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.item.ItemPlacementContext
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerInteractionManager.class})
public abstract class MultiPlayerGameModeMixin {
    @Unique
    private int V;

    @Inject(method={"clickCreativeStack"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$noPreviewCreativeAdd(ItemStack itemStack, int n, CallbackInfo callbackInfo) {
        if (RealItemProtection.isPreview(itemStack)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"dropCreativeStack"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$noPreviewCreativeDrop(ItemStack itemStack, CallbackInfo callbackInfo) {
        if (RealItemProtection.isPreview(itemStack)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"interactItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$reservedUse(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        if (playerEntity != MinecraftClient.getInstance().player) {
            return;
        }
        if (SpawnerHooks.reservedSlot(hand == Hand.field_5808 ? playerEntity.getInventory().getSelectedSlot() : 40) || SpawnerHooks.transactionBusy()) {
            callbackInfoReturnable.setReturnValue((Object)ActionResult.PASS);
        }
    }

    @WrapMethod(method={"clickSlot"})
    private void s(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity, Operation<Void> operation) {
        if (n < 0 || playerEntity != MinecraftClient.getInstance().player) {
            operation.call(new Object[]{n, n2, n3, slotActionType, playerEntity});
            return;
        }
        if (!SpawnerHooks.allowInput(n, n2, n3, slotActionType)) {
            return;
        }
        SpawnerHooks.withRevealedInventory(() -> operation.call(new Object[]{n, n2, n3, slotActionType, playerEntity}));
    }

    @Inject(method={"interactBlock"}, at={@At(value="HEAD")})
    private void fakeSpawner$captureItemCount(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        this.V = clientPlayerEntity.getStackInHand(hand).getCount();
    }

    @Inject(method={"attackBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$fakeBreakStart(BlockPos blockPos, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (SpawnerHooks.isMinedSpawner(blockPos) || SpawnerHooks.rendersSpawner(blockPos) && SpawnerHooks.isPlacementPending(blockPos)) {
            callbackInfoReturnable.setReturnValue((Object)true);
            return;
        }
        if (SpawnerHooks.active() && SpawnerHooks.attackBlock(blockPos)) {
            callbackInfoReturnable.setReturnValue((Object)true);
            return;
        }
    }

    @Inject(method={"updateBlockBreakingProgress"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$fakeBreakContinue(BlockPos blockPos, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        boolean bl = SpawnerHooks.rendersSpawner(blockPos);
        if (SpawnerHooks.isMinedSpawner(blockPos) || bl && SpawnerHooks.isPlacementPending(blockPos)) {
            callbackInfoReturnable.setReturnValue((Object)true);
            return;
        }
        if (SpawnerHooks.active() && SpawnerHooks.miningProgress(blockPos, direction)) {
            if (bl && !SpawnerHooks.rendersSpawner(blockPos)) {
                MinecraftClient.getInstance().worldRenderer.scheduleChunkRenders3x3x3(blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4);
            }
            callbackInfoReturnable.setReturnValue((Object)true);
            return;
        }
    }

    @Inject(method={"interactBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$fakePlace(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        if (SpawnerHooks.active() && clientPlayerEntity != null && blockHitResult != null) {
            int n;
            if (SpawnerHooks.transactionBusy() || SpawnerHooks.reservedSlot(hand == Hand.field_5808 ? clientPlayerEntity.getInventory().getSelectedSlot() : 40)) {
                callbackInfoReturnable.setReturnValue((Object)ActionResult.PASS);
                return;
            }
            BlockPos blockPos = blockHitResult.getBlockPos().toImmutable();
            int n2 = n = hand == Hand.field_5808 ? clientPlayerEntity.getInventory().getSelectedSlot() : 40;
            if (SpawnerHooks.rendersSpawner(blockPos)) {
                if (SpawnerHooks.isPlacementPending(blockPos)) {
                    callbackInfoReturnable.setReturnValue((Object)ActionResult.SUCCESS);
                    return;
                }
                if (!SpawnerHooks.addToPile(blockPos, clientPlayerEntity.getStackInHand(hand), n, clientPlayerEntity.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed())) {
                    MinecraftClient.getInstance().execute(() -> SpawnerHooks.openSpawnerGui(blockPos));
                } else if (clientPlayerEntity.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed()) {
                    SpawnerHooks.showStackingPreview(blockPos.method_10093(blockHitResult.getSide()));
                }
                callbackInfoReturnable.setReturnValue((Object)ActionResult.SUCCESS);
                return;
            }
            if (!SpawnerHooks.spoofs(clientPlayerEntity.getStackInHand(hand)) && SpawnerHooks.backingKind(clientPlayerEntity.getStackInHand(hand).getItem()) != null) {
                ItemPlacementContext itemPlacementContext = new ItemPlacementContext((PlayerEntity)clientPlayerEntity, hand, clientPlayerEntity.getStackInHand(hand), blockHitResult);
                if (itemPlacementContext.canPlace()) {
                    SpawnerHooks.protectRealPlacement(itemPlacementContext.getBlockPos().toImmutable());
                }
                return;
            }
            if (SpawnerHooks.spoofs(clientPlayerEntity.getStackInHand(hand))) {
                ItemPlacementContext itemPlacementContext2 = new ItemPlacementContext((PlayerEntity)clientPlayerEntity, hand, clientPlayerEntity.getStackInHand(hand), blockHitResult);
                if (itemPlacementContext2.canPlace()) {
                    SpawnerHooks.preparePlacement(itemPlacementContext2.getBlockPos().toImmutable(), clientPlayerEntity.getStackInHand(hand), n, clientPlayerEntity.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed());
                }
                return;
            }
        }
    }

    @Inject(method={"interactBlock"}, at={@At(value="RETURN")})
    private void fakeSpawner$finishPlacement(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        boolean bl;
        if (((ActionResult)callbackInfoReturnable.getReturnValue()).isAccepted()) {
            SpawnerHooks.finishPredictedPlacements();
        }
        if ((bl = SpawnerHooks.spoofs(clientPlayerEntity.getStackInHand(hand))) && ((ActionResult)callbackInfoReturnable.getReturnValue()).isAccepted() && this.V > 1 && clientPlayerEntity.getStackInHand(hand).getCount() == this.V - 1 && SpawnerHooks.spoofs(clientPlayerEntity.getStackInHand(hand))) {
            SpawnerHooks.noteSinglePlacement(hand);
        }
    }

    @Inject(method={"breakBlock"}, at={@At(value="RETURN")})
    private void fakeSpawner$returnOnBreak(BlockPos blockPos, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (SpawnerHooks.active() && ((Boolean)callbackInfoReturnable.getReturnValue()).booleanValue()) {
            SpawnerHooks.notePredictedBreak(blockPos);
        }
    }

    @WrapOperation(method={"attackBlock", "updateBlockBreakingProgress"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;")})
    private BlockState x(ClientWorld clientWorld, BlockPos blockPos, Operation<BlockState> operation) {
        return SpawnerHooks.miningState((World)clientWorld, blockPos, (BlockState)operation.call(new Object[]{clientWorld, blockPos}));
    }

    @WrapOperation(method={"breakBlock"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;")})
    private BlockState E(World world, BlockPos blockPos, Operation<BlockState> operation) {
        return SpawnerHooks.miningState(world, blockPos, (BlockState)operation.call(new Object[]{world, blockPos}));
    }

    @Inject(method={"clickSlot"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$fakeMenuClick(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity, CallbackInfo callbackInfo) {
        if (SpawnerHooks.ownsScreen(MinecraftClient.getInstance().currentScreen)) {
            callbackInfo.cancel();
            return;
        }
        if (n >= 0 || playerEntity == null) {
            return;
        }
        playerEntity.currentScreenHandler.onSlotClick(n2, n3, slotActionType, playerEntity);
        callbackInfo.cancel();
    }
}

