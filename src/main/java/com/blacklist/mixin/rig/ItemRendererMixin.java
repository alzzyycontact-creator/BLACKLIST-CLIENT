package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={DrawContext.class})
public abstract class ItemRendererMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @ModifyVariable(method={"drawStackOverlay(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private String mapInSlot$overrideCountText(String string, TextRenderer textRenderer, ItemStack itemStack, int n, int n2, String string2) {
        return RigHooks.countText(itemStack, string);
    }
}

