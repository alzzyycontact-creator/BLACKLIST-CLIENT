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
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={ItemModelManager.class})
public abstract class ItemModelResolverMixin {
    @Redirect(method={"update"}, at={@At(value="INVOKE", target="Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")})
    private Object fakeElytra$replaceModelLookup(ItemStack itemStack, ComponentType<?> componentType) {
        if (componentType != DataComponentTypes.field_54199) {
            return itemStack.get(componentType);
        }
        return SpawnerHooks.modelStack(itemStack).get(DataComponentTypes.field_54199);
    }

    @ModifyVariable(method={"clearAndUpdate"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private ItemStack fakeElytra$replaceItemModel(ItemStack itemStack) {
        return SpawnerHooks.modelStack(itemStack);
    }
}

