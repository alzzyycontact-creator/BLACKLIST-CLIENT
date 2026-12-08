/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.config.LoaderProfileStore;
import com.blacklist.config.ProfileStore;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import java.util.List;

public final class ProfileServices {
    private ProfileServices() {
    }

    public static ProfileStore store() {
        return new LoaderProfileStore(LoaderWorkspace.get().profiles());
    }

    public static List<Module> registry() {
        return LoaderWorkspace.get().getModules();
    }

    public static boolean supportsDiscordSharing() {
        return false;
    }
}

