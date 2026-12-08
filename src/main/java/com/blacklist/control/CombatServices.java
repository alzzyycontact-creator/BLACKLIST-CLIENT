/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.world.BlockView
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import com.blacklist.control.PlacementPreview;
import com.blacklist.gui.NotificationManager;
import com.blacklist.world.AutoTunnel;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.modules.combat.BacktrackEsp;
import com.blacklist.module.modules.movement.NoFall;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.modules.player.FakeFriends;
import com.blacklist.module.modules.player.FakeGirlfriend;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.block.PlacementHighlight;
import com.blacklist.spawner.SpawnerHooks;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public final class CombatServices {
    private CombatServices() {
    }

    public static boolean fakeFriend(String string) {
        return FakeFriends.isFakeFriend(string) || FakeGirlfriend.isFakeGirlfriend(string);
    }

    public static boolean scaffold(Module module) {
        return module instanceof Scaffold;
    }

    public static boolean tunnelSteering() {
        return AutoTunnel.steering() != null;
    }

    public static boolean orbitInput() {
        return TargetStrafe.usingOrbitInput();
    }

    public static PlacementPreview placementPreview(Module module, Consumer<Setting<?>> consumer, double d, double d2) {
        return new PlacementHighlight(module, consumer, d, d2);
    }

    public static PlacementPreview placementPreview(Module module, Consumer<Setting<?>> consumer, double d, double d2, boolean bl) {
        return new PlacementHighlight(module, consumer, d, d2, bl);
    }

    public static void engageCrystalTarget(LivingEntity livingEntity) {
        VisualRuntime.engage(livingEntity);
    }

    public static boolean backtrackLuminous() {
        return VisualRuntime.available() && VisualRuntime.stageAvailable("Backtrack");
    }

    public static Box backtrackGhost(Backtrack backtrack, Entity entity) {
        return BacktrackEsp.of(backtrack).ghostBox(entity);
    }

    public static void backtrackReleased(Backtrack backtrack, Box box) {
        BacktrackEsp.of(backtrack).markRelease(box);
    }

    public static void backtrackEspClear(Backtrack backtrack) {
        BacktrackEsp.of(backtrack).clear();
    }

    public static void notifyInfo(String string, String string2) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.INFO);
    }

    public static void notifyWarning(String string, String string2) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.WARNING);
    }

    public static boolean clearAbove(PlayerEntity playerEntity, int n) {
        World world2 = playerEntity.getEntityWorld();
        Box box = playerEntity.getBoundingBox().contract(0.02, 0.0, 0.02);
        int n2 = MathHelper.floor((double)(playerEntity.getY() + 0.6));
        for (int i = MathHelper.floor((double)box.minX); i <= MathHelper.floor((double)box.maxX); ++i) {
            for (int j = MathHelper.floor((double)box.minZ); j <= MathHelper.floor((double)box.maxZ); ++j) {
                for (int k = n2; k <= n2 + n; ++k) {
                    BlockPos blockPos = new BlockPos(i, k, j);
                    if (world2.getBlockState(blockPos).getCollisionShape((BlockView)world2, blockPos).isEmpty()) continue;
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean holdGlideStart(Packet<?> packet) {
        return NoFall.holdGlideStart(packet);
    }

    public static List<Module> modules() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? List.of() : loaderWorkspace.getModules();
    }

    public static boolean visualInventory() {
        return SpawnerHooks.visualInventory();
    }

    public static boolean visualSlotBlocked(Slot slot) {
        return SpawnerHooks.blockedSlot(slot);
    }

    public static boolean isVisualDisplaySlot(Slot slot) {
        return SpawnerHooks.isDisplaySlot(slot);
    }

    public static Slot visualDisplaySlot(ScreenHandler screenHandler, Slot slot) {
        return SpawnerHooks.displaySlot(screenHandler, slot);
    }
}

