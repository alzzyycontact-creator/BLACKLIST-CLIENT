/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.entity.EntityPose
 *  net.minecraft.client.option.Perspective
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.ControlServices;
import com.blacklist.control.RotationController;
import com.blacklist.render.BlacklistLog;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.network.ClientPlayerEntity;

public final class CameraState {
    private static final Lease n = new Lease();
    private static Perspective D;
    private static Perspective A;
    private static float v;
    private static float G;
    private static Vec3d u;
    private static Vec3d M;
    public static final int RETURN_LIMIT = 40;
    private static CameraReturn B;
    private static double Z;
    private static boolean F;
    private static Owner N;
    private static int H;

    public static boolean canAcquire(Owner owner) {
        CameraState.owner();
        return n.canAcquire(owner);
    }

    public static void acquire(Owner owner) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        CameraState.owner();
        if (!n.canAcquire(owner)) {
            return;
        }
        if (CameraState.n.U == owner) {
            if (!CameraState.m(owner)) {
                CameraState.e(owner);
            }
            return;
        }
        if (CameraState.n.U == Owner.RETURN && CameraState.m(owner)) {
            CameraState.a("taken over by " + String.valueOf((Object)owner));
            CameraState.p();
            n.acquire(owner, minecraftClient.player, minecraftClient.world);
            CameraState.n("acquired");
            return;
        }
        if (CameraState.m(CameraState.n.U)) {
            CameraState.release(CameraState.n.U);
        }
        if (CameraState.n.U == Owner.NONE && !CameraState.m(owner)) {
            D = minecraftClient.options.getPerspective();
        }
        if (!n.acquire(owner, minecraftClient.player, minecraftClient.world)) {
            return;
        }
        v = minecraftClient.player.getYaw();
        G = minecraftClient.player.getPitch();
        A = minecraftClient.options.getPerspective();
        if (CameraState.m(owner) && A.isFrontView()) {
            v += 180.0f;
            G = -G;
        }
        u = owner == Owner.FREECAM ? minecraftClient.player.getEntityPos().add(0.0, (double)minecraftClient.player.getEyeHeight(EntityPose.STANDING), 0.0) : minecraftClient.player.getEyePos();
        M = u;
        if (!CameraState.m(owner)) {
            CameraState.e(owner);
        } else {
            CameraState.n("acquired");
        }
    }

    public static void release(Owner owner) {
        if (CameraState.n.U != owner) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (CameraState.m(owner) && n.contextMatches(minecraftClient.player, minecraftClient.world, minecraftClient.player != null && minecraftClient.player.isAlive())) {
            CameraState.a();
            float[] fArray = CameraState.releaseLook(v, G, minecraftClient.options.getPerspective().isFrontView());
            fArray[0] = minecraftClient.player.getYaw() + MathHelper.wrapDegrees((float)(fArray[0] - minecraftClient.player.getYaw()));
            minecraftClient.player.setYaw(fArray[0]);
            minecraftClient.player.setPitch(fArray[1]);
            if (owner == Owner.SCAFFOLD) {
                minecraftClient.player.setHeadYaw(fArray[0]);
            }
            minecraftClient.player.lastYaw = fArray[0];
            minecraftClient.player.lastPitch = fArray[1];
        }
        CameraState.clear();
        if (owner == Owner.FREELOOK || owner == Owner.FREECAM) {
            ControlServices.outerCameraReleased();
        }
    }

    public static void releaseSmoothly(Owner owner, CameraReturn cameraReturn, double d, boolean bl) {
        if (CameraState.n.U != owner || owner == Owner.RETURN) {
            return;
        }
        if (cameraReturn == null || d >= 180.0 || !CameraState.m(owner) || !CameraState.validReleaseContext()) {
            CameraState.release(owner);
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        CameraState.a();
        float[] fArray = CameraState.releaseLook(v, G, minecraftClient.options.getPerspective().isFrontView());
        if (CameraReturn.settled(minecraftClient.player.getYaw(), minecraftClient.player.getPitch(), fArray[0], fArray[1], CameraReturn.mouseStep())) {
            CameraState.clear();
            return;
        }
        n.handBack(owner);
        B = cameraReturn;
        Z = d;
        F = bl;
        N = owner;
        H = 0;
        cameraReturn.mark();
    }

    public static void stepReturn() {
        if (CameraState.owner() != Owner.RETURN) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        float[] fArray = CameraState.releaseLook(v, G, minecraftClient.options.getPerspective().isFrontView());
        float f = CameraReturn.mouseStep();
        if (CameraReturn.settled(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), fArray[0], fArray[1], f)) {
            CameraState.a("done, " + B.summary());
            CameraState.clear();
            return;
        }
        if (++H > 40) {
            CameraState.a("not on your look after 40 ticks, so handed back at once; " + B.summary());
            CameraState.release(Owner.RETURN);
            return;
        }
        float[] fArray2 = B.step(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), fArray[0], fArray[1], Z, F, f);
        RotationController.requestFrom(RotationController.Owner.RETURN, fArray2[0], fArray2[1], 1.0, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
    }

    public static void beforeCommit() {
        if (CameraState.n.U != Owner.RETURN || !RotationController.hasOwner() || RotationController.owns(RotationController.Owner.RETURN)) {
            return;
        }
        CameraState.a("ended by another module's turn; " + B.summary());
        CameraState.clear();
    }

    public static void beforeInput() {
        if (CameraState.n.U != Owner.RETURN) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!CameraState.r(minecraftClient.options.attackKey) && !CameraState.r(minecraftClient.options.useKey)) {
            return;
        }
        CameraState.finishReturn("your click");
    }

    public static void finishReturn(String string) {
        if (CameraState.n.U != Owner.RETURN) {
            return;
        }
        CameraState.a("finished at once for " + string + "; " + B.summary());
        CameraState.release(Owner.RETURN);
    }

    private static boolean r(KeyBinding keyBinding) {
        return keyBinding.isPressed() || ControlServices.clicksPending(keyBinding);
    }

    public static boolean returning() {
        return CameraState.n.U == Owner.RETURN;
    }

    private static void p() {
        B = null;
        N = Owner.NONE;
        H = 0;
    }

    private static void a(String string) {
        String string2 = switch (N.ordinal()) {
            case 12 -> "WindHop";
            case 13 -> "PearlCatch";
            case 9 -> "Mace";
            case 10 -> "Elytra Mace";
            case 2 -> "Auto Builder";
            default -> "Camera";
        };
        BlacklistLog.info(string2, "Return to your look {}", string);
    }

    static boolean validReleaseContext() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return n.contextMatches(minecraftClient.player, minecraftClient.world, minecraftClient.player != null && minecraftClient.player.isAlive()) && minecraftClient.currentScreen == null && minecraftClient.isWindowFocused() && !minecraftClient.player.isSpectator();
    }

    public static void clear() {
        if (CameraState.m(CameraState.n.U)) {
            CameraState.n("released");
            CameraState.K();
        }
        if (D != null) {
            MinecraftClient.getInstance().options.setPerspective(D);
        }
        D = null;
        A = null;
        n.release(CameraState.n.U);
        CameraState.p();
        M = u = Vec3d.ZERO;
        G = 0.0f;
        v = 0.0f;
    }

    public static Owner owner() {
        ControlServices.checkCameraOwner(CameraState.n.U);
        if (CameraState.n.U == Owner.RETURN && !CameraState.validReleaseContext()) {
            CameraState.release(Owner.RETURN);
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (CameraState.n.U != Owner.NONE && !n.contextMatches(minecraftClient.player, minecraftClient.world, minecraftClient.player != null && minecraftClient.player.isAlive())) {
            CameraState.clear();
        }
        if (CameraState.m(CameraState.n.U)) {
            CameraState.a();
        }
        return CameraState.n.U;
    }

    static boolean contextValid() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return n.contextMatches(minecraftClient.player, minecraftClient.world, minecraftClient.player != null && minecraftClient.player.isAlive());
    }

    private static boolean m(Owner owner) {
        return owner == Owner.AURA || owner == Owner.MACE || owner == Owner.ELYTRAMACE || owner == Owner.AUTOTRAP || owner == Owner.AUTOWEB || owner == Owner.AUTOANCHOR || owner == Owner.ANTITRAP || owner == Owner.AUTOCRYSTAL || owner == Owner.SCAFFOLD || owner == Owner.PEARLCATCH || owner == Owner.WINDHOP || owner == Owner.RETURN || owner == Owner.BUILDER;
    }

    public static boolean independentView() {
        return CameraState.m(CameraState.owner());
    }

    private static void a() {
        Perspective perspective = MinecraftClient.getInstance().options.getPerspective();
        if (A != null && A.isFrontView() != perspective.isFrontView()) {
            v += perspective.isFrontView() ? 180.0f : -180.0f;
            G = -G;
        }
        A = perspective;
    }

    public static boolean free() {
        return CameraState.owner() == Owner.FREECAM;
    }

    public static float handYaw(float f) {
        if (!CameraState.independentView()) {
            return Float.NaN;
        }
        return CameraState.sameTurn(CameraState.releaseLook(v, G, MinecraftClient.getInstance().options.getPerspective().isFrontView())[0], f);
    }

    public static float handPitch() {
        if (!CameraState.independentView()) {
            return Float.NaN;
        }
        return CameraState.releaseLook(v, G, MinecraftClient.getInstance().options.getPerspective().isFrontView())[1];
    }

    public static float sameTurn(float f, float f2) {
        return f2 + MathHelper.wrapDegrees((float)(f - f2));
    }

    public static float wholeTurns(float f, float f2) {
        return (float)Math.round((f2 - f) / 360.0f) * 360.0f;
    }

    private static void K() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return;
        }
        float f = CameraState.wholeTurns(clientPlayerEntity.renderYaw, clientPlayerEntity.getYaw());
        if (f == 0.0f) {
            return;
        }
        clientPlayerEntity.renderYaw += f;
        clientPlayerEntity.lastRenderYaw += f;
        BlacklistLog.debug("Camera", "Hand sway moved {} degrees back onto the player's rotation", Float.valueOf(f));
    }

    public static void mouse(double d, double d2) {
        v += (float)d * 0.15f;
        float f = CameraState.free() ? 90.0f : 89.0f;
        G = MathHelper.clamp((float)(G + (float)d2 * 0.15f), (float)(-f), (float)f);
    }

    public static float yaw() {
        return v;
    }

    public static float movementYaw() {
        return MinecraftClient.getInstance().options.getPerspective().isFrontView() ? v - 180.0f : v;
    }

    public static float pitch() {
        return G;
    }

    public static Vec3d position(float f) {
        return M.lerp(u, (double)f);
    }

    public static void travel(double d, double d2, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        M = u;
        if (!CameraState.free() || minecraftClient.currentScreen != null || !minecraftClient.isWindowFocused()) {
            return;
        }
        u = u.add(ControlServices.freecamStep(v, d, d2, bl));
    }

    static Perspective cameraPerspective(Owner owner, Perspective original, boolean showBody) {
        if (owner == Owner.FREECAM) {
            return showBody && original.isFirstPerson() ? Perspective.THIRD_PERSON_BACK : original;
        }
        return Perspective.THIRD_PERSON_BACK;
    }

    private static void e(Owner owner) {
        MinecraftClient client = MinecraftClient.getInstance();
        Perspective original = D == null ? client.options.getPerspective() : D;
        Perspective target = cameraPerspective(owner, original, ControlServices.freecamShowsBody());
        if (client.options.getPerspective() != target) client.options.setPerspective(target);
    }

    public static float[] releaseLook(float f, float f2, boolean bl) {
        return new float[]{bl ? f - 180.0f : f, bl ? -f2 : f2};
    }

    private static void n(String string) {
        if (CameraState.n.U == Owner.RETURN) {
            return;
        }
        if (CameraState.n.U == Owner.SCAFFOLD) {
            BlacklistLog.debug("Scaffold", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.AUTOTRAP) {
            BlacklistLog.info("AutoTrap", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.AUTOWEB) {
            BlacklistLog.info("AutoWeb", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.AUTOANCHOR) {
            BlacklistLog.info("AutoAnchor", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.ANTITRAP) {
            BlacklistLog.info("AntiTrap", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.AUTOCRYSTAL) {
            BlacklistLog.debug("AutoCrystal", "Independent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.PEARLCATCH) {
            BlacklistLog.info("PearlCatch", "Silent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.WINDHOP) {
            BlacklistLog.info("WindHop", "Silent view {}", string);
            return;
        }
        if (CameraState.n.U == Owner.AURA) {
            BlacklistLog.debug("Aura", "Independent view {}", string);
        }
        if (CameraState.n.U == Owner.MACE) {
            BlacklistLog.debug("Mace", "Independent view {}", string);
        }
        if (CameraState.n.U == Owner.ELYTRAMACE) {
            BlacklistLog.info("Elytra Mace", "Independent view {}", string);
        }
    }

    private CameraState() {
    }

    static {
        u = Vec3d.ZERO;
        M = Vec3d.ZERO;
        N = Owner.NONE;
    }

    public static enum Owner {

        NONE,
        RETURN,
        BUILDER,
        SCAFFOLD,
        AUTOTRAP,
        AUTOWEB,
        AUTOANCHOR,
        ANTITRAP,
        AURA,
        MACE,
        ELYTRAMACE,
        AUTOCRYSTAL,
        WINDHOP,
        PEARLCATCH,
        FREELOOK,
        FREECAM;

    }

    public static final class Lease {
        private Owner U = Owner.NONE;
        private Object Z;
        private Object k;

        public Owner owner() {
            return this.U;
        }

        public boolean canAcquire(Owner owner) {
            if (owner == Owner.RETURN) {
                return false;
            }
            if (this.U == Owner.RETURN) {
                return true;
            }
            if (owner == Owner.BUILDER) {
                return this.U == Owner.NONE || this.U == owner;
            }
            if (owner == Owner.SCAFFOLD) {
                return this.U == Owner.NONE || this.U == Owner.BUILDER || this.U == owner;
            }
            if (Lease.V(owner)) {
                return this.U == Owner.NONE || this.U == Owner.SCAFFOLD || this.U == Owner.BUILDER || Lease.V(this.U);
            }
            if (owner == Owner.AURA) {
                return this.U == Owner.NONE || this.U == Owner.SCAFFOLD || this.U == Owner.BUILDER || Lease.V(this.U) || this.U == owner;
            }
            if (owner == Owner.MACE) {
                return this.U == Owner.NONE || this.U == Owner.SCAFFOLD || this.U == Owner.BUILDER || Lease.V(this.U) || this.U == Owner.AURA || this.U == owner;
            }
            if (owner == Owner.ELYTRAMACE) {
                return this.U == Owner.NONE || this.U == Owner.SCAFFOLD || this.U == Owner.BUILDER || Lease.V(this.U) || this.U == Owner.AURA || this.U == Owner.MACE || this.U == owner;
            }
            if (owner == Owner.AUTOCRYSTAL) {
                return this.U == Owner.NONE || this.U == Owner.SCAFFOLD || this.U == Owner.BUILDER || Lease.V(this.U) || this.U == Owner.AURA || this.U == owner;
            }
            if (owner == Owner.WINDHOP) {
                return this.U != Owner.FREELOOK && this.U != Owner.FREECAM && this.U != Owner.PEARLCATCH;
            }
            if (owner == Owner.PEARLCATCH) {
                return this.U != Owner.FREELOOK && this.U != Owner.FREECAM;
            }
            if (owner == Owner.FREELOOK) {
                return this.U != Owner.FREECAM;
            }
            return true;
        }

        private static boolean V(Owner owner) {
            return owner == Owner.AUTOTRAP || owner == Owner.AUTOWEB || owner == Owner.AUTOANCHOR || owner == Owner.ANTITRAP;
        }

        public boolean acquire(Owner owner, Object object, Object object2) {
            if (!this.canAcquire(owner)) {
                return false;
            }
            this.U = owner;
            this.Z = object;
            this.k = object2;
            return true;
        }

        public boolean handBack(Owner owner) {
            if (this.U != owner || owner == Owner.NONE || owner == Owner.RETURN) {
                return false;
            }
            this.U = Owner.RETURN;
            return true;
        }

        public boolean contextMatches(Object object, Object object2, boolean bl) {
            return object != null && bl && this.Z == object && this.k == object2;
        }

        public boolean release(Owner owner) {
            if (this.U != owner) {
                return false;
            }
            this.U = Owner.NONE;
            this.k = null;
            this.Z = null;
            return true;
        }
    }
}

