/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.client.render.DrawStyle
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.text.Text
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.InventoryScreen
 */
package com.blacklist.module.modules.casino;

import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.log.CardEventLog;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class CasinoPicker {
    private static final long n = 30000000000L;
    private static final long P = 1200000000L;
    private static final long z = 1500000000L;
    private static final int u = -13180806;
    private static final int D = -2074034;
    private static Pick M;
    private static long x;
    private static long w;
    private static BlockPos r;
    private static long t;
    private static ScreenHandler i;
    private static int H;
    private static long W;
    private static boolean y;

    private CasinoPicker() {
    }

    public static void pickBlock(String string, Predicate<BlockState> predicate, String string2, Function<BlockPos, String> function) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            BlacklistLog.info("Rig", "Selection needs a world: {}", string);
            return;
        }
        CasinoPicker.z();
        M = new BlockPick(string, predicate, string2, function);
        CasinoPicker.f(minecraftClient);
        minecraftClient.setScreen(null);
    }

    public static void pickSlot(String string, Predicate<ItemStack> predicate, String string2, Function<ItemStack, String> function) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            BlacklistLog.info("Rig", "Selection needs a world: {}", string);
            return;
        }
        CasinoPicker.z();
        M = new SlotPick(string, predicate, string2, function);
        CasinoPicker.f(minecraftClient);
        minecraftClient.setScreen((Screen)new InventoryScreen((PlayerEntity)minecraftClient.player));
    }

    public static boolean selecting() {
        return M != null;
    }

    private static void f(MinecraftClient minecraftClient) {
        long l = System.nanoTime();
        x = l + 30000000000L;
        w = l;
        CasinoPicker.u(minecraftClient, M.prompt());
        BlacklistLog.info("Rig", "Selection started: {}", M.prompt());
    }

    public static void cancel(String string) {
        if (M == null) {
            return;
        }
        M = null;
        CasinoPicker.u(MinecraftClient.getInstance(), "Selection " + string);
        BlacklistLog.info("Rig", "Selection {}", string);
    }

    private static void u(MinecraftClient minecraftClient, String string) {
        if (minecraftClient.player != null) {
            minecraftClient.player.sendMessage((Text)Text.literal((String)string), true);
        }
    }

    private static void z() {
        if (y) {
            return;
        }
        y = true;
        ClientTickEvents.END_CLIENT_TICK.register(CasinoPicker::t);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> CasinoPicker.r());
    }

    private static void t(MinecraftClient minecraftClient) {
        if (M == null) {
            return;
        }
        if (minecraftClient.player == null || minecraftClient.world == null) {
            M = null;
            return;
        }
        long l = System.nanoTime();
        if (l > x) {
            CasinoPicker.cancel("timed out");
            return;
        }
        if (M instanceof BlockPick && minecraftClient.currentScreen != null) {
            CasinoPicker.cancel("cancelled");
            return;
        }
        if (M instanceof SlotPick && !(minecraftClient.currentScreen instanceof HandledScreen)) {
            CasinoPicker.cancel("cancelled");
            return;
        }
        if (M instanceof BlockPick && l - w > 1500000000L) {
            w = l;
            CasinoPicker.u(minecraftClient, M.prompt());
        }
    }

    private static Box o(BlockPos blockPos) {
        return new Box((double)blockPos.getX() - 0.002, (double)blockPos.getY() - 0.002, (double)blockPos.getZ() - 0.002, (double)blockPos.getX() + 1.002, (double)blockPos.getY() + 1.002, (double)blockPos.getZ() + 1.002);
    }

    private static void r() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == null) {
            return;
        }
        Pick pick = M;
        if (pick instanceof BlockPick) {
            BlockHitResult blockHitResult;
            BlockPick blockPick = (BlockPick)pick;
            pick = minecraftClient.crosshairTarget;
            if (pick instanceof BlockHitResult && (blockHitResult = (BlockHitResult)pick).getType() == HitResult$Type.field_1332) {
                boolean bl = blockPick.valid().test(minecraftClient.world.getBlockState(blockHitResult.getBlockPos()));
                GizmoDrawing.box((Box)CasinoPicker.o(blockHitResult.getBlockPos()), (DrawStyle)DrawStyle.stroked((int)(bl ? -13180806 : -2074034), (float)2.5f)).ignoreOcclusion();
            }
        }
        long l = System.nanoTime();
        if (r != null && l < t) {
            int n = (int)((double)(110L * (t - l)) / 1.2E9);
            GizmoDrawing.box((Box)CasinoPicker.o(r), (DrawStyle)DrawStyle.filledAndStroked((int)-13180806, (float)2.5f, (int)(n << 24 | 0x36E07A))).ignoreOcclusion();
        } else {
            r = null;
        }
    }

    public static boolean consumeUse(MinecraftClient minecraftClient) {
        BlockPick blockPick;
        Pick pick;
        block6: {
            block5: {
                pick = M;
                if (!(pick instanceof BlockPick)) break block5;
                blockPick = (BlockPick)pick;
                if (minecraftClient.world != null) break block6;
            }
            return false;
        }
        HitResult hitResult = minecraftClient.crosshairTarget;
        if (!(hitResult instanceof BlockHitResult) || (pick = (BlockHitResult)hitResult).getType() != HitResult$Type.field_1332) {
            CasinoPicker.u(minecraftClient, blockPick.prompt());
            return true;
        }
        hitResult = pick.getBlockPos().toImmutable();
        if (!blockPick.valid().test(minecraftClient.world.getBlockState((BlockPos)hitResult))) {
            CasinoPicker.u(minecraftClient, blockPick.invalid());
            return true;
        }
        M = null;
        String string = blockPick.apply().apply((BlockPos)hitResult);
        r = hitResult;
        t = System.nanoTime() + 1200000000L;
        CasinoPicker.u(minecraftClient, string);
        CardEventLog.game("Casino", string);
        return true;
    }

    public static boolean consumeSlot(Slot slot, ScreenHandler screenHandler) {
        SlotPick slotPick;
        Pick pick;
        block5: {
            block4: {
                pick = M;
                if (!(pick instanceof SlotPick)) break block4;
                slotPick = (SlotPick)pick;
                if (slot != null) break block5;
            }
            return false;
        }
        pick = MinecraftClient.getInstance();
        ItemStack itemStack = slot.getStack();
        if (itemStack.isEmpty() || !slotPick.valid().test(itemStack)) {
            CasinoPicker.u((MinecraftClient)pick, slotPick.invalid());
            return true;
        }
        M = null;
        String string = slotPick.apply().apply(itemStack.copy());
        i = screenHandler;
        H = slot.id;
        W = System.nanoTime() + 1200000000L;
        CasinoPicker.u((MinecraftClient)pick, string);
        CardEventLog.game("Casino", string);
        return true;
    }

    public static int slotOverlay(Slot slot, boolean bl, ScreenHandler screenHandler) {
        SlotPick slotPick;
        block7: {
            block6: {
                long l = System.nanoTime();
                if (H >= 0 && l >= W) {
                    H = -1;
                    i = null;
                }
                if (H >= 0 && screenHandler == i && slot.id == H) {
                    int n = (int)((double)(150L * (W - l)) / 1.2E9);
                    return n << 24 | 0x36E07A;
                }
                Pick pick = M;
                if (!(pick instanceof SlotPick)) break block6;
                slotPick = (SlotPick)pick;
                if (!slot.getStack().isEmpty()) break block7;
            }
            return 0;
        }
        boolean bl2 = slotPick.valid().test(slot.getStack());
        if (bl) {
            return bl2 ? -2143887238 : -2132780466;
        }
        return bl2 ? 808902778 : 0;
    }

    static {
        H = -1;
    }

    private record BlockPick(String prompt, Predicate<BlockState> valid, String invalid, Function<BlockPos, String> apply) implements Pick
    {
    }

    private static sealed interface Pick
    permits BlockPick, SlotPick {
        public String prompt();
    }

    private record SlotPick(String prompt, Predicate<ItemStack> valid, String invalid, Function<ItemStack, String> apply) implements Pick
    {
    }
}

