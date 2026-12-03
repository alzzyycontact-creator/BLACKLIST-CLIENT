/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CameraState;
import com.blacklist.control.EatingSession;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.render.BlacklistLog;
import java.util.function.Predicate;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;

public final class EatingControl {
    private static final EatingSession X = new EatingSession();

    public static void tick(final EatingSession.Owner owner, int n, final Predicate<ItemStack> predicate) {
        final MinecraftClient minecraftClient = MinecraftClient.getInstance();
        final ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null) {
            X.release(owner);
            return;
        }
        X.tick(owner, new EatingSession.Access(){

            @Override
            public Object player() {
                return clientPlayerEntity;
            }

            @Override
            public int tick() {
                return clientPlayerEntity.age;
            }

            @Override
            public boolean current() {
                return minecraftClient.player == clientPlayerEntity && minecraftClient.world == clientPlayerEntity.getEntityWorld() && clientPlayerEntity.isAlive();
            }

            @Override
            public boolean allowed() {
                return this.current() && !clientPlayerEntity.isSpectator() && !CameraState.free();
            }

            @Override
            public int selected() {
                return clientPlayerEntity.getInventory().selectedSlot;
            }

            @Override
            public void select(int n) {
                clientPlayerEntity.getInventory().selectedSlot = n;
            }

            @Override
            public boolean usable(int n) {
                ItemStack itemStack = clientPlayerEntity.getInventory().getStack(n);
                return !itemStack.isEmpty() && predicate.test(itemStack);
            }

            @Override
            public boolean usingItem() {
                return clientPlayerEntity.isUsingItem();
            }

            @Override
            public boolean manualUse() {
                return EatingControl.O() == null && MovementControl.physicalKeyDown(minecraftClient.options.useKey);
            }

            @Override
            public void holdUse(boolean bl) {
                minecraftClient.options.useKey.setPressed(bl);
            }

            @Override
            public void releaseUse() {
                boolean bl = minecraftClient.player != null && this.manualUse();
                minecraftClient.options.useKey.setPressed(bl);
                if (minecraftClient.player == clientPlayerEntity && minecraftClient.interactionManager != null && clientPlayerEntity.isUsingItem() && !bl) {
                    minecraftClient.interactionManager.stopUsingItem((PlayerEntity)clientPlayerEntity);
                }
            }

            @Override
            public boolean startUnderScreen() {
                Screen screen = EatingControl.O();
                if (screen == null || minecraftClient.interactionManager == null || minecraftClient.interactionManager.isBreakingBlock() || clientPlayerEntity.isRiding() || !clientPlayerEntity.networkHandler.isLoaded()) {
                    return false;
                }
                return InteractionController.useUnderScreen(() -> {
                    ActionResult actionResult = minecraftClient.interactionManager.interactItem((PlayerEntity)clientPlayerEntity, Hand.field_5808);
                    BlacklistLog.info("Eating", "Started {} from slot {} with {} open: {}", new Object[]{owner, clientPlayerEntity.getInventory().selectedSlot, screen.getClass().getSimpleName(), actionResult});
                });
            }
        }, n);
    }

    private static Screen O() {
        return MinecraftClient.getInstance().currentScreen;
    }

    public static void release(EatingSession.Owner owner) {
        X.release(owner);
    }

    public static void clear() {
        X.clear();
    }

    private EatingControl() {
    }
}

