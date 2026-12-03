/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.joml.Matrix3x2fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.gui.ContainerAnimationState;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPopupMotion;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.render.GuiWarp;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Screen.class})
public abstract class GuiContainerAnimationMixin
implements ContainerAnimationState,
MenuPopupState {
    @Shadow
    public int width;
    @Shadow
    public int height;
    @Unique
    private long e;
    @Unique
    private float u = 1.0f;
    @Unique
    private boolean Q;
    @Unique
    private boolean p;
    @Unique
    private MenuPopupMotion E;
    @Unique
    private boolean V;

    @Override
    public void blacklistOpenMenuPopup() {
        this.E = new MenuPopupMotion();
    }

    @Override
    public MenuPopupMotion blacklistMenuPopup() {
        return this.E;
    }

    @Override
    public boolean blacklistDrawingMenuPopup() {
        return this.V;
    }

    @Inject(method={"init(II)V"}, at={@At(value="TAIL")})
    private void opened(int n, int n2, CallbackInfo callbackInfo) {
        this.e = System.nanoTime();
        this.u = 1.0f;
    }

    @Override
    public float blacklistContainerScale() {
        return this.u;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapMethod(method={"renderWithTooltip"})
    private void h(DrawContext drawContext, int n, int n2, float f, Operation<Void> operation) {
        Record record;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.E != null && minecraftClient.world == null) {
            record = this.E.update(System.nanoTime(), minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused(), MenuPopupState.allowed());
            if (!this.E.finished()) {
                drawContext.getMatrices().pushMatrix();
                drawContext.getMatrices().mul((Matrix3x2fc)((MenuMotion.Pose)record).matrix((double)this.width / 2.0, (double)this.height / 2.0));
                this.V = true;
                try {
                    operation.call(new Object[]{drawContext, (int)Math.round(((MenuMotion.Pose)record).localX(n, (double)this.width / 2.0)), (int)Math.round(((MenuMotion.Pose)record).localY(n2, (double)this.height / 2.0)), Float.valueOf(f)});
                }
                finally {
                    this.V = false;
                    drawContext.getMatrices().popMatrix();
                }
                return;
            }
        }
        if ((record = Ui3D.frame((Screen)(Object)this)) == null) {
            this.E(drawContext, n, n2, f, operation);
            return;
        }
        drawContext.createNewRootLayer();
        Ui3D.backdrop(drawContext, this.width, this.height);
        MinecraftClient.getInstance().inGameHud.renderDeferredSubtitles();
        double[] dArray = ((GuiWarp.Frame)record).inverse(n, n2);
        try {
            GuiWarp.extract(drawContext, (GuiWarp.Projection)((Object)record), true, () -> this.E(drawContext, (int)Math.floor(dArray[0]), (int)Math.floor(dArray[1]), f, operation));
        }
        finally {
            drawContext.createNewRootLayer();
            GuiWarp.contentPose(this.u, (double)this.width / 2.0, (double)this.height / 2.0);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Unique
    private void E(DrawContext drawContext, int n, int n2, float f, Operation<Void> operation) {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        this.Q = (Object)this instanceof HandledScreen && guiAnimation != null && guiAnimation.inventory();
        float f2 = this.u = this.Q ? guiAnimation.inventoryScale(this.e) : 1.0f;
        if (!this.Q) {
            operation.call(new Object[]{drawContext, n, n2, Float.valueOf(f)});
            return;
        }
        drawContext.getMatrices().pushMatrix();
        this.e(drawContext, this.u);
        int n3 = (int)Math.round(guiAnimation.inputCoordinate(n, (double)this.width / 2.0, this.u));
        int n4 = (int)Math.round(guiAnimation.inputCoordinate(n2, (double)this.height / 2.0, this.u));
        try {
            operation.call(new Object[]{drawContext, n3, n4, Float.valueOf(f)});
        }
        finally {
            drawContext.getMatrices().popMatrix();
            this.Q = false;
            this.p = false;
        }
    }

    @Unique
    private void e(DrawContext drawContext, float f) {
        drawContext.getMatrices().translate((float)this.width / 2.0f, (float)this.height / 2.0f);
        drawContext.getMatrices().scale(f, f);
        drawContext.getMatrices().translate((float)(-this.width) / 2.0f, (float)(-this.height) / 2.0f);
    }

    @Inject(method={"renderInGameBackground"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$flatBackdrop(DrawContext drawContext, CallbackInfo callbackInfo) {
        if (GuiWarp.input(this) != null) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"renderBackground"}, at={@At(value="HEAD")})
    private void backdropHead(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
        this.p = this.Q;
        if (this.p) {
            drawContext.getMatrices().pushMatrix();
            this.e(drawContext, 1.0f / this.u);
        }
    }

    @Inject(method={"renderBackground"}, at={@At(value="RETURN")})
    private void backdropTail(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
        if (this.p) {
            drawContext.getMatrices().popMatrix();
            this.p = false;
        }
    }
}

