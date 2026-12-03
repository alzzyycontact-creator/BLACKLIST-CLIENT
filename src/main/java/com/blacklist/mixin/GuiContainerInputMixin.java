/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.Mouse
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package com.blacklist.mixin;

import com.blacklist.gui.ContainerAnimationState;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.render.GuiWarp;
import net.minecraft.client.gui.Click;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={Mouse.class})
public abstract class GuiContainerInputMixin {
    @Unique
    private static float u() {
        float f;
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (screen instanceof HandledScreen && screen instanceof ContainerAnimationState) {
            ContainerAnimationState containerAnimationState = (ContainerAnimationState)screen;
            f = containerAnimationState.blacklistContainerScale();
        } else {
            f = 1.0f;
        }
        return f;
    }

    @Unique
    private static double[] Y(double d, double d2) {
        Object object;
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (screen == null) {
            return new double[]{d, d2};
        }
        GuiWarp.Projection projection = GuiWarp.input(screen);
        if (projection != null) {
            double[] object = projection.inverse(d, d2);
            d = object[0];
            d2 = object[1];
        }
        object = MenuPopupState.drawn(screen);
        d = ((MenuMotion.Pose)object).localX(d, (double)screen.width / 2.0);
        d2 = ((MenuMotion.Pose)object).localY(d2, (double)screen.height / 2.0);
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        if (guiAnimation == null) {
            return new double[]{d, d2};
        }
        return new double[]{guiAnimation.inputCoordinate(d, (double)screen.width / 2.0, GuiContainerInputMixin.u()), guiAnimation.inputCoordinate(d2, (double)screen.height / 2.0, GuiContainerInputMixin.u())};
    }

    @Unique
    private static Click T(Click click) {
        double[] dArray = GuiContainerInputMixin.Y(click.comp_4798(), click.comp_4799());
        return new Click(dArray[0], dArray[1], click.comp_4800());
    }

    @ModifyArgs(method={"onMouseButton"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z")})
    private void f(Args args) {
        args.set(0, (Object)GuiContainerInputMixin.T((Click)args.get(0)));
    }

    @ModifyArgs(method={"onMouseButton"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;mouseReleased(Lnet/minecraft/client/gui/Click;)Z")})
    private void b(Args args) {
        args.set(0, (Object)GuiContainerInputMixin.T((Click)args.get(0)));
    }

    @ModifyArgs(method={"tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z")})
    private void N(Args args) {
        Click click = (Click)args.get(0);
        double d = (Double)args.get(1);
        double d2 = (Double)args.get(2);
        double[] dArray = GuiContainerInputMixin.Y(click.comp_4798() - d, click.comp_4799() - d2);
        double[] dArray2 = GuiContainerInputMixin.Y(click.comp_4798(), click.comp_4799());
        args.set(0, (Object)GuiContainerInputMixin.T(click));
        args.set(1, (Object)(dArray2[0] - dArray[0]));
        args.set(2, (Object)(dArray2[1] - dArray[1]));
    }

    @ModifyArgs(method={"tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;mouseMoved(DD)V")})
    private void d(Args args) {
        double[] dArray = GuiContainerInputMixin.Y((Double)args.get(0), (Double)args.get(1));
        args.set(0, (Object)dArray[0]);
        args.set(1, (Object)dArray[1]);
    }

    @ModifyArgs(method={"onMouseScroll"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z")})
    private void L(Args args) {
        double[] dArray = GuiContainerInputMixin.Y((Double)args.get(0), (Double)args.get(1));
        args.set(0, (Object)dArray[0]);
        args.set(1, (Object)dArray[1]);
    }
}

