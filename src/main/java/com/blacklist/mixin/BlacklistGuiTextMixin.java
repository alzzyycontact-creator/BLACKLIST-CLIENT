package com.blacklist.mixin;

import com.blacklist.appearance.DisplayNames;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={DrawContext.class})
public class BlacklistGuiTextMixin {
    @ModifyVariable(method={"drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private Text blacklistDisplay(Text text) {
        return DisplayNames.display(text);
    }
}

