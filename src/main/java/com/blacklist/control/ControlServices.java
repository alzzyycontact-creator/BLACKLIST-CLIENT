/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.bot.AutoBuilder;
import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.MovementControl;
import com.blacklist.control.PlacementControl;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.mixin.CombatKeyAccessor;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AnchorMacro;
import com.blacklist.module.modules.combat.AnchorTap;
import com.blacklist.module.modules.combat.AntiTrap;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.AutoWeb;
import com.blacklist.module.modules.combat.Criticals;
import com.blacklist.module.modules.combat.CrystalTap;
import com.blacklist.module.modules.combat.ElytraMace;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.RodSwap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.AutoPearlCatch;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.movement.WindChargeHop;
import com.blacklist.module.modules.player.Freecam;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.network.ClientPlayerEntity;

public final class ControlServices {
    private ControlServices() {
    }

    public static Module module(String string) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? null : loaderWorkspace.getModule(string);
    }

    public static <T extends Module> T module(Class<T> clazz) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? null : (T)loaderWorkspace.getModule(clazz);
    }

    public static void saveProfileLater() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        if (loaderWorkspace != null) {
            loaderWorkspace.save();
        }
    }

    public static boolean cameraFree() {
        return CameraState.free();
    }

    public static boolean cameraOwned() {
        return CameraState.owner() != CameraState.Owner.NONE;
    }

    public static float keyYaw(float f) {
        return CameraMovement.keyYaw(f);
    }

    public static float scaffoldHeading() {
        return Scaffold.walkHeading();
    }

    public static Vec3d detachedBodyDirection() {
        PlayerInput playerInput = Freecam.previewBodyInput();
        return MovementControl.direction(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162());
    }

    public static boolean interceptsManualUse() {
        return AnchorTap.interceptManualUse() || AnchorMacro.interceptManualUse() || CrystalTap.interceptManualUse();
    }

    public static boolean temporaryRodSelected() {
        return RodSwap.holdingRod();
    }

    public static void beforeManualAttack() {
        RodSwap.yieldForAttack();
    }

    public static void prepareCrystals() {
        AutoCrystal autoCrystal = AutoCrystal.getInstance();
        if (autoCrystal != null) {
            autoCrystal.prepareMovement();
        }
    }

    public static void preparePlacements() {
        PlacementControl.prepareMovement();
    }

    public static void clearPlacements() {
        PlacementControl.clear();
    }

    public static void clearPlacementsForDetachedCamera() {
        PlacementControl.clearForDetachedCamera();
    }

    public static void clearPlacementsForScreen() {
        PlacementControl.clearForScreen();
    }

    public static boolean criticalDelay() {
        return Criticals.shouldDelay();
    }

    public static boolean criticalContinues() {
        return Criticals.canContinue();
    }

    public static boolean criticalFalling() {
        return Criticals.fallingEligible();
    }

    public static boolean actedThisTick(ClientPlayerEntity clientPlayerEntity) {
        return CombatPortSupport.actedThisTick(clientPlayerEntity);
    }

    public static boolean elytraHoldsMotion() {
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        return elytraMotion != null && elytraMotion.shouldFreeze();
    }

    public static void checkCameraOwner(CameraState.Owner owner) {
        Module module;
        if (owner == CameraState.Owner.SCAFFOLD) {
            module = Scaffold.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((Scaffold)module).wantsFreeView()) {
                CameraState.release(CameraState.Owner.SCAFFOLD);
            }
        }
        if (owner == CameraState.Owner.AUTOTRAP) {
            module = AutoTrap.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((AutoTrap)module).wantsFreeView()) {
                CameraState.release(CameraState.Owner.AUTOTRAP);
            }
        }
        if (owner == CameraState.Owner.AUTOWEB) {
            module = AutoWeb.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((AutoWeb)module).wantsFreeView()) {
                CameraState.release(CameraState.Owner.AUTOWEB);
            }
        }
        if (owner == CameraState.Owner.AUTOANCHOR) {
            module = AutoAnchor.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((AutoAnchor)module).wantsFreeView()) {
                CameraState.release(CameraState.Owner.AUTOANCHOR);
            }
        }
        if (owner == CameraState.Owner.ANTITRAP) {
            module = AntiTrap.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((AntiTrap)module).wantsFreeView()) {
                CameraState.release(CameraState.Owner.ANTITRAP);
            }
        }
        if (owner == CameraState.Owner.AURA) {
            module = Aura.getInstance();
            if (!CameraState.validReleaseContext() || module == null || !((Aura)module).wantsView()) {
                CameraState.release(CameraState.Owner.AURA);
            }
        }
        if (owner == CameraState.Owner.MACE) {
            module = Mace.getInstance();
            if (!CameraState.validReleaseContext() || module == null) {
                CameraState.release(CameraState.Owner.MACE);
            } else if (!((Mace)module).wantsView()) {
                CameraState.releaseSmoothly(CameraState.Owner.MACE, ((Mace)module).returnTurn(), ((Mace)module).returnSpeed(), true);
            }
        }
        if (owner == CameraState.Owner.ELYTRAMACE) {
            module = ElytraMace.getInstance();
            if (module == null || !CameraState.contextValid()) {
                CameraState.release(CameraState.Owner.ELYTRAMACE);
            } else if (!((ElytraMace)module).wantsView()) {
                CameraState.releaseSmoothly(CameraState.Owner.ELYTRAMACE, ((ElytraMace)module).returnTurn(), ((ElytraMace)module).returnSpeed(), true);
            }
        }
        if (owner == CameraState.Owner.AUTOCRYSTAL) {
            module = AutoCrystal.getInstance();
            if (!CameraState.validReleaseContext() || module == null) {
                CameraState.release(CameraState.Owner.AUTOCRYSTAL);
            } else if (!((AutoCrystal)module).wantsFreeView()) {
                CameraState.releaseSmoothly(CameraState.Owner.AUTOCRYSTAL, ((AutoCrystal)module).returnTurn(), ((AutoCrystal)module).returnSpeed(), true);
            }
        }
        if (owner == CameraState.Owner.PEARLCATCH) {
            module = AutoPearlCatch.getInstance();
            if (!CameraState.validReleaseContext() || module == null) {
                CameraState.release(CameraState.Owner.PEARLCATCH);
            } else if (!((AutoPearlCatch)module).wantsView()) {
                CameraState.releaseSmoothly(CameraState.Owner.PEARLCATCH, ((AutoPearlCatch)module).returnTurn(), ((AutoPearlCatch)module).returnSpeed(), ((AutoPearlCatch)module).humanize());
            }
        }
        if (owner == CameraState.Owner.WINDHOP) {
            module = WindChargeHop.getInstance();
            if (!CameraState.validReleaseContext() || module == null) {
                CameraState.release(CameraState.Owner.WINDHOP);
            } else if (!((WindChargeHop)module).wantsView()) {
                CameraState.releaseSmoothly(CameraState.Owner.WINDHOP, ((WindChargeHop)module).returnTurn(), ((WindChargeHop)module).returnSpeed(), ((WindChargeHop)module).humanize());
            }
        }
        if (owner == CameraState.Owner.BUILDER) {
            module = AutoBuilder.getInstance();
            if (!CameraState.validReleaseContext() || module == null) {
                CameraState.release(CameraState.Owner.BUILDER);
            } else if (!((AutoBuilder)module).wantsView()) {
                CameraState.releaseSmoothly(CameraState.Owner.BUILDER, ((AutoBuilder)module).returnTurn(), ((AutoBuilder)module).returnSpeed(), true);
            }
        }
    }

    public static void outerCameraReleased() {
        Scaffold.outerCameraReleased();
    }

    public static void pickAgain() {
    }

    public static boolean clicksPending(KeyBinding keyBinding) {
        return ((CombatKeyAccessor)keyBinding).blacklistClickCount() > 0;
    }

    public static Vec3d freecamStep(float f, double d, double d2, boolean bl) {
        return Freecam.travelStep(f, d, d2, bl);
    }

    public static boolean freecamShowsBody() {
        return Freecam.showBody();
    }

    public static boolean legitPauses(Module module) {
        return LegitMode.pauses(module);
    }
}

