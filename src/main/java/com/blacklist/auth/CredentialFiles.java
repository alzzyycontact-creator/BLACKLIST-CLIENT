/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.auth.CredentialFailure;
import com.blacklist.auth.DeviceIdentity;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;

final class CredentialFiles {
    private CredentialFiles() {
    }

    static <T> T locked(Path path, LockedOperation<T> lockedOperation) throws IOException {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        DeviceIdentity.privatePermissions(path.getParent(), true);
        try (FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE);){
            T t;
            block12: {
                FileLock fileLock = fileChannel.lock();
                try {
                    t = lockedOperation.run();
                    if (fileLock == null) break block12;
                }
                catch (Throwable throwable) {
                    if (fileLock != null) {
                        try {
                            fileLock.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                fileLock.close();
            }
            return t;
        }
    }

    static JsonObject read(Path path) throws IOException {
        if (Files.size(path) > 4096L) {
            throw new CredentialFailure(CredentialFailure.Kind.DAMAGED, "Invalid credential file size", "oversize", null);
        }
        DeviceIdentity.privatePermissions(path, false);
        return JsonParser.parseString((String)Files.readString(path)).getAsJsonObject();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void write(Path path, JsonObject jsonObject) throws IOException {
        Path path2 = Files.createTempFile(path.getParent(), "credential-", ".tmp", new FileAttribute[0]);
        try {
            DeviceIdentity.privatePermissions(path2, false);
            Files.writeString(path2, (CharSequence)jsonObject.toString(), new OpenOption[0]);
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

    @FunctionalInterface
    static interface LockedOperation<T> {
        public T run() throws IOException;
    }
}

