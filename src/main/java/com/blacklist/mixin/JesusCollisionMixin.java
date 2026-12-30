package com.blacklist.mixin;

import com.blacklist.module.modules.movement.Jesus;
import net.minecraft.world.CollisionView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EntityShapeContext.class})
public class JesusCollisionMixin {
    @Inject(method={"getCollisionShape"}, at={@At(value="RETURN")}, cancellable=true)
    private void waterSurface(BlockState blockState, CollisionView collisionView, BlockPos blockPos, CallbackInfoReturnable<VoxelShape> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(Jesus.collisionShape(blockState, collisionView, blockPos, (EntityShapeContext)(Object)this, (VoxelShape)callbackInfoReturnable.getReturnValue()));
    }
}

