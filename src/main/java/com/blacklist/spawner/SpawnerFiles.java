/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.spawner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;

public final class SpawnerFiles {
    private SpawnerFiles() {
    }

    public static JsonObject readObject(Path path) throws IOException {
        if (!Files.exists(path, new LinkOption[0])) {
            return new JsonObject();
        }
        try {
            return JsonParser.parseString((String)Files.readString(path)).getAsJsonObject();
        }
        catch (RuntimeException runtimeException) {
            Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".invalid-" + System.currentTimeMillis());
            Files.copy(path, path2, new CopyOption[0]);
            BlacklistLog.error("FakeSpawner", "Malformed JSON preserved at " + String.valueOf(path2) + "; recovering empty state", runtimeException);
            return new JsonObject();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void write(Path path, String string) throws IOException {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Path path2 = Files.createTempFile(path.getParent(), "spawner-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString(path2, (CharSequence)string, new OpenOption[0]);
            try {
                Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }
}

