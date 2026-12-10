/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.font.TextRenderer
 *  net.minecraft.text.StringVisitable
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package com.blacklist.mixin;

import com.blacklist.appearance.DisplayNames;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.StringVisitable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={TextRenderer.class})
public class BlacklistFontTextMixin {
    @ModifyVariable(method={"getWidth(Lnet/minecraft/text/StringVisitable;)I", "wrapLines(Lnet/minecraft/text/StringVisitable;I)Ljava/util/List;"}, at={@At(value="HEAD")}, argsOnly=true)
    private StringVisitable blacklistDisplay(StringVisitable stringVisitable) {
        return DisplayNames.display(stringVisitable);
    }
}

