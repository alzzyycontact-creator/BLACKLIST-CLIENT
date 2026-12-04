/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.blacklist.auth.CredentialFiles;
import com.blacklist.auth.CredentialProtection;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;

final class InstallTokens {
    private final Path e;
    private final Path I;
    private final CredentialProtection j;

    InstallTokens(Path path, Path path2) {
        this.e = path;
        this.I = path2;
        this.j = new CredentialProtection(path2.getParent());
    }

    String load() {
        String string = this.N(this.e);
        String string2 = this.N(this.I);
        return string.isEmpty() ? string2 : string;
    }

    String sharedReplacement(String string) {
        String string2 = this.N(this.I);
        return string2.equals(string) ? "" : string2;
    }

    void discardShared(String string) {
        try {
            CredentialFiles.locked(InstallTokens.f(this.I), () -> {
                if (string.equals(this.Z(CredentialFiles.read(this.I)))) {
                    Files.deleteIfExists(this.I);
                }
                return null;
            });
        }
        catch (IOException | RuntimeException exception) {
            // empty catch block
        }
    }

    SaveResult save(String string, boolean bl) {
        IOException iOException = null;
        IOException iOException2 = null;
        try {
            this.x(this.e, string, true);
        }
        catch (IOException iOException3) {
            iOException = iOException3;
        }
        if (!(string.isBlank() || !bl && Files.exists(this.I, new LinkOption[0]))) {
            try {
                this.x(this.I, string, bl);
            }
            catch (IOException iOException4) {
                iOException2 = iOException4;
            }
        }
        return new SaveResult(iOException, iOException2);
    }

    private static Path f(Path path) {
        return path.resolveSibling(String.valueOf(path.getFileName()) + ".lock");
    }

    private String N(Path path) {
        try {
            JsonObject jsonObject = CredentialFiles.read(path);
            String string = this.Z(jsonObject);
            if (!string.isEmpty() && !jsonObject.has("protectedInstallToken") && CredentialProtection.canProtect()) {
                try {
                    CredentialFiles.locked(InstallTokens.f(path), () -> {
                        JsonObject jsonObject2d = CredentialFiles.read(path);
                        if (!jsonObject2d.has("protectedInstallToken") && string.equals(this.Z(jsonObject2d))) {
                            this.A(path, string, true);
                        }
                        return null;
                    });
                }
                catch (IOException | RuntimeException exception) {
                    BlacklistLog.once("Auth", "Could not migrate an install token to OS credential storage", exception);
                }
            }
            return string;
        }
        catch (NoSuchFileException noSuchFileException) {
            return "";
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.debug("Auth", "Could not read a saved install token; checking other credentials", new Object[0]);
            return "";
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String Z(JsonObject jsonObject) throws IOException {
        String string;
        if (jsonObject.has("protectedInstallToken")) {
            byte[] byArray = this.j.unprotect(jsonObject.get("protectedInstallToken").getAsString(), "install-token");
            try {
                string = new String(byArray, StandardCharsets.US_ASCII);
            }
            finally {
                Arrays.fill(byArray, (byte)0);
            }
        } else if (jsonObject.has("installToken") && !jsonObject.get("installToken").isJsonNull()) {
            string = jsonObject.get("installToken").getAsString();
        } else {
            return "";
        }
        return string.matches("[a-f0-9]{64}") ? string : "";
    }

    private void x(Path path, String string, boolean bl) throws IOException {
        CredentialFiles.locked(InstallTokens.f(path), () -> {
            if (bl || !Files.exists(path, new LinkOption[0])) {
                this.A(path, string, false);
            }
            return null;
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void A(Path path, String string, boolean bl) throws IOException {
        JsonObject jsonObject;
        block10: {
            jsonObject = new JsonObject();
            if (!string.isBlank()) {
                byte[] byArray = string.getBytes(StandardCharsets.US_ASCII);
                try {
                    String string2 = this.j.protect(byArray, "install-token");
                    if (string2 != null) {
                        jsonObject.addProperty("protectedInstallToken", string2);
                        break block10;
                    }
                    if (bl) {
                        return;
                    }
                    try {
                        if (CredentialFiles.read(path).has("protectedInstallToken")) {
                            throw new IOException("Unlock the OS keyring before replacing the install token");
                        }
                    }
                    catch (JsonParseException | NoSuchFileException throwable) {
                        // empty catch block
                    }
                    jsonObject.addProperty("installToken", string);
                }
                finally {
                    Arrays.fill(byArray, (byte)0);
                }
            }
        }
        CredentialFiles.write(path, jsonObject);
    }

    record SaveResult(IOException localFailure, IOException sharedFailure) {
    }
}

