/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module;

import com.blacklist.auth.AuthManager;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.render.streamproof.StreamProofPause;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class ModuleEnvironment {
    private ModuleEnvironment() {
    }

    public static boolean permits(Module module) {
        return AuthManager.isAuthenticated() && !LegitMode.pauses(module) && !StreamProofPause.pauses(module);
    }

    public static boolean keyPressed(int n) {
        if (LoaderWorkspace.legitKeyPress(n)) {
            return true;
        }
        LoaderWorkspace.keyPressed(n);
        return false;
    }

    public static void mousePressed(int n) {
        LoaderWorkspace.mousePressed(n);
    }

    public static void tickModules(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == MinecraftClient.getInstance().player) {
            LoaderWorkspace.tickModules();
        }
    }

    public static boolean checkContext() {
        return LoaderWorkspace.checkContext();
    }
}

