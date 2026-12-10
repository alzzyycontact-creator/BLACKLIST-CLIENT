/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.text.Style
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.font.TextRenderer
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.widget.TextFieldWidget
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.text.OrderedText
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.render.TypedTextMotion;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={TextFieldWidget.class})
public abstract class EditBoxAnimationMixin {
    @Shadow
    private String text;
    @Shadow
    private int textX;
    @Unique
    private final TypedTextMotion l = new TypedTextMotion();
    @Unique
    private int J;

    @Shadow
    public abstract int getInnerWidth();

    @Inject(method={"renderWidget"}, at={@At(value="HEAD")})
    private void blacklist$updateTyping(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        this.l.update(this.text, System.nanoTime(), guiAnimation != null && guiAnimation.chat() && MinecraftClient.getInstance().currentScreen instanceof ChatScreen);
    }

    @WrapOperation(method={"renderWidget"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/widget/TextFieldWidget;format(Ljava/lang/String;I)Lnet/minecraft/text/OrderedText;")})
    private OrderedText m(TextFieldWidget textFieldWidget, String string, int n, Operation<OrderedText> operation) {
        this.J = n;
        return (OrderedText)operation.call(new Object[]{textFieldWidget, string, n});
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"renderWidget"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;IIIZ)V")})
    private void C(DrawContext drawContext, TextRenderer textRenderer, OrderedText orderedText, int n, int n2, int n3, boolean bl, Operation<Void> operation) {
        if (!this.l.moving()) {
            operation.call(new Object[]{drawContext, textRenderer, orderedText, n, n2, n3, bl});
            return;
        }
        float[] fArray = new float[]{0.0f};
        TypedTextMotion.Cursor cursor = new TypedTextMotion.Cursor(this.J);
        TextFieldWidget textFieldWidget = (TextFieldWidget)(Object)this;
        drawContext.enableScissor(this.textX, textFieldWidget.getY(), this.textX + this.getInnerWidth(), textFieldWidget.getY() + textFieldWidget.getHeight());
        try {
            orderedText.accept((n4, style, n5) -> {
                int n6 = cursor.next(n5);
                OrderedText orderedText2d = OrderedText.styled((int)n5, (Style)style);
                drawContext.getMatrices().pushMatrix();
                drawContext.getMatrices().translate(fArray[0], (float)this.l.offset(n6));
                try {
                    operation.call(new Object[]{drawContext, textRenderer, orderedText2d, n, n2, this.l.color(n3, n6), bl});
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
                fArray[0] = fArray[0] + textRenderer.getTextHandler().getWidth(orderedText2d);
                return true;
            });
        }
        finally {
            drawContext.disableScissor();
        }
    }
}

