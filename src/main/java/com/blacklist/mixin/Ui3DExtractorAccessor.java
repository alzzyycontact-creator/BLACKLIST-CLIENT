package com.blacklist.mixin;

import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={DrawContext.class})
public interface Ui3DExtractorAccessor {
    @Accessor(value="state")
    public GuiRenderState blacklistGuiRenderState();
}

