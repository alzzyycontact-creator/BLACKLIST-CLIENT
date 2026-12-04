/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Platform
 *  com.sun.jna.platform.win32.Crypt32Util
 */
package com.blacklist.auth;

import com.blacklist.auth.CredentialFailure;
import com.blacklist.auth.CredentialKeyring;
import com.blacklist.auth.DeviceIdentity;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.Crypt32Util;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class CredentialProtection {
    private static final String n = "dpapi-v1:";
    private static final String h = "keyring-v1:";
    private static final int V = 12;
    private static final int z = 1;
    private final CredentialKeyring B;

    CredentialProtection(Path path) {
        this.B = new CredentialKeyring(path);
    }

    static boolean canProtect() {
        return Platform.isWindows() || CredentialKeyring.canUse();
    }

    String protect(byte[] byArray, String string) throws IOException {
        if (!Platform.isWindows()) {
            byte[] byArray2 = this.B.key(true);
            return byArray2 == null ? null : h + DeviceIdentity.encode(CredentialProtection.U(byArray2, byArray, string));
        }
        try {
            return n + DeviceIdentity.encode(Crypt32Util.cryptProtectData((byte[])byArray, (byte[])CredentialProtection.b(string), (int)1, (String)"Blacklist Client", null));
        }
        catch (LinkageError | RuntimeException throwable) {
            throw new CredentialFailure(CredentialFailure.Kind.STORE_UNAVAILABLE, "Windows could not protect the saved Blacklist credential", CredentialFailure.nativeDetail(throwable), throwable);
        }
    }

    byte[] unprotect(String string, String string2) throws IOException {
        if (string.startsWith(h) && !Platform.isWindows()) {
            byte[] byArray = this.B.key(false);
            if (byArray == null) {
                throw new CredentialFailure(CredentialFailure.Kind.OTHER_ACCOUNT, "Saved credential requires its original keyring", "no keyring key", null);
            }
            byte[] byArray2 = DeviceIdentity.decode(string.substring(h.length()));
            if (byArray2.length < 28) {
                throw new CredentialFailure(CredentialFailure.Kind.DAMAGED, "Invalid saved credential");
            }
            return CredentialProtection.t(2, byArray, Arrays.copyOf(byArray2, 12), Arrays.copyOfRange(byArray2, 12, byArray2.length), string2);
        }
        if (!string.startsWith(n) || !Platform.isWindows()) {
            throw new CredentialFailure(CredentialFailure.Kind.OTHER_ACCOUNT, "Saved credential requires its original OS account", string.startsWith(n) ? "dpapi copy" : "keyring copy", null);
        }
        byte[] byArray = DeviceIdentity.decode(string.substring(n.length()));
        try {
            return Crypt32Util.cryptUnprotectData((byte[])byArray, (byte[])CredentialProtection.b(string2), (int)1, null);
        }
        catch (LinkageError linkageError) {
            throw new CredentialFailure(CredentialFailure.Kind.STORE_UNAVAILABLE, "Windows could not unlock the saved Blacklist credential", CredentialFailure.nativeDetail(linkageError), linkageError);
        }
        catch (RuntimeException runtimeException) {
            throw new CredentialFailure(CredentialFailure.Kind.OTHER_ACCOUNT, "Windows could not unlock the saved Blacklist credential", CredentialFailure.nativeDetail(runtimeException), runtimeException);
        }
    }

    private static byte[] U(byte[] byArray, byte[] byArray2, String string) throws IOException {
        byte[] byArray3 = new byte[12];
        new SecureRandom().nextBytes(byArray3);
        byte[] byArray4 = CredentialProtection.t(1, byArray, byArray3, byArray2, string);
        byte[] byArray5 = Arrays.copyOf(byArray3, byArray3.length + byArray4.length);
        System.arraycopy(byArray4, 0, byArray5, byArray3.length, byArray4.length);
        return byArray5;
    }

    private static byte[] t(int n, byte[] byArray, byte[] byArray2, byte[] byArray3, String string) throws IOException {
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(n, (Key)new SecretKeySpec(byArray, "AES"), new GCMParameterSpec(128, byArray2));
            cipher.updateAAD(CredentialProtection.b(string));
            return cipher.doFinal(byArray3);
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new CredentialFailure(n == 2 ? CredentialFailure.Kind.OTHER_ACCOUNT : CredentialFailure.Kind.STORE_UNAVAILABLE, "Unable to unlock or protect the saved Blacklist credential", generalSecurityException.getClass().getSimpleName(), generalSecurityException);
        }
    }

    private static byte[] b(String string) {
        return ("blacklist-credential-v1:" + string).getBytes(StandardCharsets.US_ASCII);
    }
}

