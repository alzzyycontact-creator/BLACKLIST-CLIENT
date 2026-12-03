/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 *  com.sun.jna.ptr.IntByReference
 *  com.sun.jna.ptr.PointerByReference
 */
package com.blacklist.auth;

import com.blacklist.auth.CredentialFailure;
import com.blacklist.auth.CredentialFiles;
import com.blacklist.auth.DeviceIdentity;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Arrays;

final class CredentialKeyring {
    private static final String d = "com.blacklist.credentials";
    private static final int S = 32;
    private final Path F;
    private final String B;
    private byte[] a;

    CredentialKeyring(Path path) {
        this.F = path;
        this.B = DeviceIdentity.hash(path.toAbsolutePath().normalize().toString());
    }

    static boolean canUse() {
        if (Platform.isMac()) {
            return true;
        }
        if (!Platform.isLinux()) {
            return false;
        }
        String string = System.getenv("DBUS_SESSION_BUS_ADDRESS");
        String string2 = System.getenv("XDG_RUNTIME_DIR");
        return string != null && !string.isBlank() || string2 != null && Files.exists(Path.of(string2, "bus"), new LinkOption[0]);
    }

    synchronized byte[] key(boolean bl) throws IOException {
        if (this.a != null) {
            return this.a;
        }
        if (!CredentialKeyring.canUse()) {
            return null;
        }
        try {
            this.a = this.T();
            if (this.a == null && bl) {
                this.a = CredentialFiles.locked(this.F.resolve("keyring.lock"), () -> {
                    byte[] byArray = this.T();
                    if (byArray != null) {
                        return byArray;
                    }
                    byte[] byArray2 = new byte[32];
                    new SecureRandom().nextBytes(byArray2);
                    try {
                        this.d(byArray2);
                        return byArray2;
                    }
                    catch (IOException | LinkageError | RuntimeException throwable) {
                        Arrays.fill(byArray2, (byte)0);
                        throw throwable;
                    }
                });
            }
            return this.a;
        }
        catch (KeyringUnavailable keyringUnavailable) {
            return null;
        }
        catch (LinkageError | RuntimeException throwable) {
            throw CredentialKeyring.F("Unable to access the OS credential keyring", CredentialFailure.nativeDetail(throwable), throwable);
        }
    }

    private byte[] T() throws IOException {
        byte[] byArray;
        byte[] byArray2 = byArray = Platform.isMac() ? this.G() : this.E();
        if (byArray == null || byArray.length == 32) {
            return byArray;
        }
        Arrays.fill(byArray, (byte)0);
        throw CredentialKeyring.F("Invalid Blacklist key in the OS credential keyring", "", null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private void d(byte[] byArray) throws IOException {
        Pointer pointer;
        NativeLibrary nativeLibrary;
        block3: {
            if (Platform.isMac()) {
                byte[] byArray2 = d.getBytes(StandardCharsets.US_ASCII);
                byte[] byArray3 = this.B.getBytes(StandardCharsets.US_ASCII);
                int n = MacSecurity.API.getFunction("SecKeychainAddGenericPassword").invokeInt(new Object[]{null, byArray2.length, byArray2, byArray3.length, byArray3, byArray.length, byArray, null});
                if (n == 0) return;
                throw CredentialKeyring.F("Could not store the Blacklist key in macOS Keychain (" + n + ")", "Keychain store status " + n, null);
            }
            PointerByReference pointerByReference = new PointerByReference();
            nativeLibrary = CredentialKeyring.v();
            pointer = CredentialKeyring.X(nativeLibrary);
            try {
                int n = nativeLibrary.getFunction("secret_password_store_sync").invokeInt(new Object[]{pointer, null, "Blacklist Client credentials", DeviceIdentity.encode(byArray), null, pointerByReference, "scope", this.B, null});
                CredentialKeyring.W(pointerByReference);
                if (n != 0) break block3;
                throw CredentialKeyring.F("Could not store the Blacklist key in Secret Service", "", null);
            }
            catch (Throwable throwable) {
                nativeLibrary.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer});
                throw throwable;
            }
        }
        nativeLibrary.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer});
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private byte[] G() throws IOException {
        byte[] byArray;
        byte[] byArray2 = d.getBytes(StandardCharsets.US_ASCII);
        byte[] byArray3 = this.B.getBytes(StandardCharsets.US_ASCII);
        IntByReference intByReference = new IntByReference();
        PointerByReference pointerByReference = new PointerByReference();
        NativeLibrary nativeLibrary = MacSecurity.API;
        int n = nativeLibrary.getFunction("SecKeychainFindGenericPassword").invokeInt(new Object[]{null, byArray2.length, byArray2, byArray3.length, byArray3, intByReference, pointerByReference, null});
        if (n == -25300) {
            return null;
        }
        if (n != 0) {
            throw CredentialKeyring.F("Could not unlock the Blacklist key from macOS Keychain (" + n + ")", "Keychain lookup status " + n, null);
        }
        Pointer pointer = pointerByReference.getValue();
        if (pointer == null) {
            throw CredentialKeyring.F("Missing Blacklist key data in macOS Keychain", "", null);
        }
        try {
            if (intByReference.getValue() != 32) {
                throw CredentialKeyring.F("Invalid Blacklist key length in macOS Keychain", "", null);
            }
            byArray = pointer.getByteArray(0L, 32);
        }
        catch (Throwable throwable) {
            nativeLibrary.getFunction("SecKeychainItemFreeContent").invokeInt(new Object[]{null, pointer});
            throw throwable;
        }
        nativeLibrary.getFunction("SecKeychainItemFreeContent").invokeInt(new Object[]{null, pointer});
        return byArray;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    private byte[] E() throws IOException {
        byte[] byArray;
        Pointer pointer = null;
        Pointer pointer2 = null;
        NativeLibrary nativeLibrary = null;
        try {
        block6: {
            PointerByReference pointerByReference = new PointerByReference();
            nativeLibrary = CredentialKeyring.v();
            pointer2 = CredentialKeyring.X(nativeLibrary);
            pointer = nativeLibrary.getFunction("secret_password_lookup_sync").invokePointer(new Object[]{pointer2, null, pointerByReference, "scope", this.B, null});
            CredentialKeyring.W(pointerByReference);
            byte[] byArray2 = byArray = pointer == null ? null : DeviceIdentity.decode(pointer.getString(0L, "UTF-8"));
            if (pointer == null) break block6;
            nativeLibrary.getFunction("secret_password_free").invokeVoid(new Object[]{pointer});
        }
        nativeLibrary.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer2});
        return byArray;
        } catch (Throwable throwable) {
                try {
                    if (pointer != null) {
                        nativeLibrary.getFunction("secret_password_free").invokeVoid(new Object[]{pointer});
                    }
                    throw throwable;
                }
                catch (Throwable throwable2) {
                    nativeLibrary.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer2});
                    throw throwable2;
                }
            }
    }

    private static NativeLibrary v() throws KeyringUnavailable {
        try {
            return SecretService.API;
        }
        catch (NoClassDefFoundError | UnsatisfiedLinkError linkageError) {
            throw new KeyringUnavailable();
        }
    }

    private static Pointer X(NativeLibrary nativeLibrary) throws IOException {
        Pointer pointer = nativeLibrary.getFunction("secret_schema_new").invokePointer(new Object[]{d, 0, "scope", 0, null});
        if (pointer == null) {
            throw CredentialKeyring.F("Could not create the Blacklist Secret Service schema", "", null);
        }
        return pointer;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void W(PointerByReference pointerByReference) throws IOException {
        Pointer pointer = pointerByReference.getValue();
        if (pointer == null) {
            return;
        }
        NativeLibrary nativeLibrary = GLib.API;
        try {
            Pointer pointer2 = Gio.API.getFunction("g_dbus_error_get_remote_error").invokePointer(new Object[]{pointer});
            String string = "";
            if (pointer2 != null) {
                block6: {
                    try {
                        string = pointer2.getString(0L);
                        if (!"org.freedesktop.DBus.Error.ServiceUnknown".equals(string) && !"org.freedesktop.DBus.Error.NameHasNoOwner".equals(string)) break block6;
                        throw new KeyringUnavailable();
                    }
                    catch (Throwable throwable) {
                        nativeLibrary.getFunction("g_free").invokeVoid(new Object[]{pointer2});
                        throw throwable;
                    }
                }
                nativeLibrary.getFunction("g_free").invokeVoid(new Object[]{pointer2});
            }
            throw CredentialKeyring.F("Unable to unlock or store the Blacklist key in Secret Service", string == null || string.isEmpty() ? "Secret Service error" : string, null);
        }
        catch (Throwable throwable) {
            nativeLibrary.getFunction("g_error_free").invokeVoid(new Object[]{pointer});
            throw throwable;
        }
    }

    private static CredentialFailure F(String string, String string2, Throwable throwable) {
        return new CredentialFailure(CredentialFailure.Kind.STORE_UNAVAILABLE, string, string2, throwable);
    }

    private static final class KeyringUnavailable
    extends IOException {
        private KeyringUnavailable() {
        }
    }

    private static final class MacSecurity {
        static final NativeLibrary API = NativeLibrary.getInstance((String)"/System/Library/Frameworks/Security.framework/Security");

        private MacSecurity() {
        }
    }

    private static final class SecretService {
        static final NativeLibrary API = NativeLibrary.getInstance((String)"secret-1");

        private SecretService() {
        }
    }

    private static final class GLib {
        static final NativeLibrary API = NativeLibrary.getInstance((String)"glib-2.0");

        private GLib() {
        }
    }

    private static final class Gio {
        static final NativeLibrary API = NativeLibrary.getInstance((String)"gio-2.0");

        private Gio() {
        }
    }
}

