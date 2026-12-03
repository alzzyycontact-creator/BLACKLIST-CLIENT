/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class z {
    public static final String m = "blacklist.casino.root";

    private z() {
    }

    public static void K(Path path) {
        if (path == null) {
            System.clearProperty(m);
        } else {
            System.setProperty(m, path.toAbsolutePath().toString());
        }
    }

    public static Path K() {
        String string = System.getProperty(m);
        return string != null && !string.isBlank() ? Path.of(string, new String[0]) : FabricLoader.getInstance().getConfigDir().resolve("blacklist-client").resolve("casino");
    }

    public static Path q(String string) {
        return z.K().resolve(string);
    }
}

