/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.item.ItemModelManager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.component.ComponentType
 *  net.minecraft.component.DataComponentTypes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={ItemModelManager.class})
public abstract class ItemModelResolverMixin {
    @ModifyVariable(method={"update"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private ItemStack blacklist$modelArgument(ItemStack stack) {
        return SpawnerHooks.modelStack(stack);
    }

    @ModifyVariable(method={"clearAndUpdate"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private ItemStack fakeElytra$replaceItemModel(ItemStack itemStack) {
        return SpawnerHooks.modelStack(itemStack);
    }
}

