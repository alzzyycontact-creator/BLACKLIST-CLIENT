/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.render;

import net.minecraft.client.MinecraftClient;

import com.blacklist.gui.NotificationManager;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import com.blacklist.module.modules.finding.OrderDropper;
import com.blacklist.module.modules.player.Performance;
import com.blacklist.module.modules.player.StreamProof;
import com.blacklist.render.RenderBatch;
import com.blacklist.util.SoundUtil;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.SkinTextures;

public final class RenderServices {
    private RenderServices() {
    }

    public static List<Module> modules() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? List.of() : loaderWorkspace.getModules();
    }

    public static Module module(String string) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? null : loaderWorkspace.getModule(string);
    }

    public static boolean clickGui(Screen screen) {
        return false;
    }

    public static boolean singleColorBlocks() {
        return Performance.singleColorBlocks();
    }

    public static int singleColorBlockColor() {
        return Performance.blockColor();
    }

    public static boolean streamProofOperational() {
        StreamProof streamProof = StreamProof.getInstance();
        return streamProof != null && streamProof.isOperational();
    }

    public static boolean streamProofHidesWorld() {
        return StreamProof.getInstance().hidesWorldEffects();
    }

    public static boolean streamProofPausesScene() {
        return StreamProof.getInstance().pausesSceneVisuals();
    }

    public static boolean streamProofPausesInHideEverything(Module module) {
        return StreamProof.PAUSED_IN_HIDE_EVERYTHING.contains(module.getClass());
    }

    public static boolean streamProofHandVisual(Module module) {
        return StreamProof.HAND_VISUALS.contains(module.getClass());
    }

    public static void closeMenuBackground() {
    }

    public static void closeClickGuiExit() {
    }

    public static void notifyWarning(String string, String string2, int n) {
        NotificationManager.getInstance().pushStandard(string, string2, NotificationManager.NotifType.WARNING, n);
    }

    public static void notify(String string, String string2, String string3, long l) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.valueOf(string3), l);
    }

    public static boolean orderDropperPresent() {
        return OrderDropper.getInstance() != null;
    }

    public static void orderDropperSelection(MatrixStack matrixStack, RenderBatch renderBatch, Vec3d vec3d) {
        OrderDropper orderDropper = OrderDropper.getInstance();
        if (orderDropper != null) {
            orderDropper.renderSelection(matrixStack, renderBatch, vec3d);
        }
    }

    public static void espPlayerDetected(String string) {
        NotificationManager.getInstance().push("Player Detected", string, NotificationManager.NotifType.WARNING, 10000L);
        SoundUtil.playNotification();
    }

    public static void findingNotify(String string, String string2) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.INFO);
    }

    /**
     * A find that names the module it came from, where it is, and how far away.
     *
     * <p>Reached in three places at once: the pet says it in a speech bubble, chat keeps
     * a line you can scroll back to, and the notification stack shows it. A find that
     * only appeared on screen was easy to miss while flying, and a find without its
     * coordinates was useless once you had flown past it.
     */
    public static void findingFound(String module, int x, int y, int z, String extra) {
        MinecraftClient client = MinecraftClient.getInstance();
        String place = "X " + x + "  Y " + y + "  Z " + z;
        String suffix = "";
        if (client.player != null) {
            int distance = (int) Math.round(Math.sqrt(client.player.getEntityPos()
                    .squaredDistanceTo(x + 0.5, y + 0.5, z + 0.5)));
            suffix = "  \u00b7 " + distance + "m";
        }
        if (extra != null && !extra.isEmpty()) {
            suffix = suffix + "  \u00b7 " + extra;
        }
        String line = place + suffix;
        NotificationManager.getInstance().push(module, line, NotificationManager.NotifType.SUCCESS);
        if (client.inGameHud != null) {
            client.inGameHud.getChatHud().addMessage(net.minecraft.text.Text.literal(
                    "\u00a7b[Blacklist] \u00a7f" + module + " \u00a77\u00b7 \u00a7e" + line));
        }
    }

    public static void findingWarning(String string, String string2) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.WARNING);
    }

    public static void findingSuccess(String string, String string2) {
        NotificationManager.getInstance().push(string, string2, NotificationManager.NotifType.SUCCESS);
    }

    public static void findingDismiss(String string) {
        NotificationManager.getInstance().dismiss(string);
    }

    public static void restoreNotification(String string, String string2, String string3, long l) {
        NotificationManager.getInstance().pushStandard(string, string2, NotificationManager.NotifType.valueOf(string3), l);
    }

    public static SkinTextures blacklistSkin(UUID uUID, SkinTextures skinTextures) {
        return SkinOverrides.apply(uUID, skinTextures);
    }
}

