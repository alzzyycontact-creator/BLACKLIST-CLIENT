/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.ItemStackEntityRenderState
 *  net.minecraft.item.ItemStack
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={ItemStackEntityRenderState.class})
public abstract class ItemClusterRenderStateSpawnerMixin {
    @ModifyVariable(method={"update"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private ItemStack fakeSpawner$entityStack(ItemStack itemStack) {
        return SpawnerHooks.displayStack(itemStack);
    }
}

