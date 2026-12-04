/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import com.blacklist.finding.MenuTrace;
import com.blacklist.gui.WorldInput;
import com.blacklist.appearance.DisplayNames;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AutoTotem;
import com.blacklist.module.modules.combat.HoverTotem;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.module.modules.finding.OrderDropper;
import com.blacklist.module.modules.movement.AutoElytraSwap;
import com.blacklist.module.modules.movement.AutoPearlCatch;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.WindChargeHop;
import com.blacklist.module.modules.player.AutoArmor;
import com.blacklist.module.modules.player.AutoReconnect;
import com.blacklist.module.modules.player.ChestStealer;
import com.blacklist.module.modules.player.FakeLag;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.player.InventoryCleaner;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.rig.RigHooks;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;

public final class LoaderHooks {
    private static final Set<Class<? extends Module>> T = LoaderHooks.R();

    private LoaderHooks() {
    }

    private static Set<Class<? extends Module>> R() {
        HashSet<Class<? extends Module>> hashSet = new HashSet<Class<? extends Module>>();
        hashSet.add(AutoTotem.class);
        hashSet.add(HoverTotem.class);
        hashSet.add(ElytraMotion.class);
        hashSet.add(AutoElytraSwap.class);
        hashSet.add(AutoArmor.class);
        hashSet.add(InventoryCleaner.class);
        hashSet.add(AutoSell.class);
        hashSet.add(ChestStealer.class);
        hashSet.add(OrderDropper.class);
        return Set.copyOf(hashSet);
    }

    static boolean inventoryClicker(Module module) {
        return T.contains(module.getClass());
    }

    static void validateHoldInput() {
        Freecam.validateHoldInput();
    }

    static boolean ownsHoldGesture(Module module) {
        Freecam freecam;
        return module instanceof Freecam && (freecam = (Freecam)module).isHoldMode();
    }

    static boolean activateHoldGesture(Module module) {
        Freecam freecam;
        return module instanceof Freecam && (freecam = (Freecam)module).activateHeldKey();
    }

    static void contextChanged() {
        FakeLag.onContextChanged();
    }

    static void keyPressed(int n) {
        AutoPearlCatch.pressed(n);
        WindChargeHop.pressed(n);
    }

    static void afterContextCheck(MinecraftClient minecraftClient) {
        AutoReconnect.clientTick(minecraftClient);
    }

    static void traceMenus(MinecraftClient minecraftClient) {
        MenuTrace.tick(minecraftClient);
    }

    static void afterRegistration(LoaderWorkspace loaderWorkspace) {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        if (fakeSpawner != null) {
            fakeSpawner.loadLocalPreferences();
        }
    }

    static void beforeModulePhases() {
        RigHooks.drain();
    }

    static boolean inventoryOwned() {
        return RigHooks.inventoryOwned();
    }

    static boolean typing() {
        return WorldMenu.typing() || WorldInput.typing();
    }

    static boolean pointed() {
        return WorldMenu.pointed() || WorldInput.pointed();
    }

    static boolean closeWorldMenu() {
        return WorldMenu.closeOpen();
    }

    static void refreshDisplayNames() {
        DisplayNames.refresh();
    }
}

