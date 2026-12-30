package com.blacklist.mixin.bot;

import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={BlockItem.class})
public interface BotBlockItemInvoker {
    @Invoker(value="getPlacementState")
    public BlockState blacklist$placementState(ItemPlacementContext var1);
}

