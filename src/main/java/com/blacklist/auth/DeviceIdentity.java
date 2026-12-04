/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.blacklist.auth.CredentialFailure;
import com.blacklist.auth.CredentialFiles;
import com.blacklist.auth.CredentialProtection;
import com.blacklist.auth.HwidUtil;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

public final class DeviceIdentity {
    private final KeyPair L;
    private static DeviceIdentity y;

    DeviceIdentity(KeyPair keyPair) {
        this.L = keyPair;
    }

    public static synchronized DeviceIdentity shared() throws IOException {
        if (y == null) {
            y = DeviceIdentity.load(HwidUtil.SHARED_DIR);
        }
        return y;
    }

    static DeviceIdentity load(Path path) throws IOException {
        CredentialProtection credentialProtection = new CredentialProtection(path);
        Path path2 = path.resolve("identity.json");
        Path path3 = path.resolve("identity.lock");
        try {
            JsonObject jsonObject;
            try {
                jsonObject = CredentialFiles.read(path2);
            }
            catch (NoSuchFileException noSuchFileException) {
                return CredentialFiles.locked(path3, () -> DeviceIdentity.H(path2, credentialProtection));
            }
            DeviceIdentity deviceIdentity = DeviceIdentity.A(jsonObject, credentialProtection);
            if (!jsonObject.has("protectedPrivateKey") && CredentialProtection.canProtect()) {
                try {
                    CredentialFiles.locked(path3, () -> {
                        JsonObject jsonObject2d = CredentialFiles.read(path2);
                        if (!jsonObject2d.has("protectedPrivateKey")) {
                            DeviceIdentity.I(path2, DeviceIdentity.A(jsonObject2d, credentialProtection), credentialProtection, true);
                        }
                        return null;
                    });
                }
                catch (IOException | RuntimeException exception) {
                    BlacklistLog.once("Auth", "Could not migrate the device key to OS credential storage", exception);
                }
            }
            return deviceIdentity;
        }
        catch (RuntimeException runtimeException) {
            throw new CredentialFailure(CredentialFailure.Kind.DAMAGED, "Unable to read install identity; restore identity.json or reset the license", runtimeException.getClass().getSimpleName(), runtimeException);
        }
    }

    private static DeviceIdentity H(Path path, CredentialProtection credentialProtection) throws IOException {
        try {
            return DeviceIdentity.A(CredentialFiles.read(path), credentialProtection);
        }
        catch (NoSuchFileException noSuchFileException) {
            try {
                DeviceIdentity deviceIdentity = new DeviceIdentity(KeyPairGenerator.getInstance("Ed25519").generateKeyPair());
                DeviceIdentity.I(path, deviceIdentity, credentialProtection, false);
                return deviceIdentity;
            }
            catch (GeneralSecurityException generalSecurityException) {
                throw new IOException("Unable to create install identity", generalSecurityException);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void I(Path path, DeviceIdentity deviceIdentity, CredentialProtection credentialProtection, boolean bl) throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("publicKey", deviceIdentity.publicKey());
        byte[] byArray = deviceIdentity.L.getPrivate().getEncoded();
        try {
            String string = credentialProtection.protect(byArray, "device-key");
            if (string != null) {
                jsonObject.addProperty("protectedPrivateKey", string);
            } else {
                if (bl) {
                    return;
                }
                jsonObject.addProperty("privateKey", DeviceIdentity.encode(byArray));
            }
            CredentialFiles.write(path, jsonObject);
        }
        finally {
            Arrays.fill(byArray, (byte)0);
        }
    }

    private static DeviceIdentity A(JsonObject jsonObject, CredentialProtection credentialProtection) throws IOException {
        byte[] byArray = jsonObject.has("protectedPrivateKey") ? credentialProtection.unprotect(jsonObject.get("protectedPrivateKey").getAsString(), "device-key") : DeviceIdentity.decode(jsonObject.get("privateKey").getAsString());
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("Ed25519");
            PrivateKey privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(byArray));
            PublicKey publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(DeviceIdentity.decode(jsonObject.get("publicKey").getAsString())));
            DeviceIdentity deviceIdentity = new DeviceIdentity(new KeyPair(publicKey, privateKey));
            Signature signature = Signature.getInstance("Ed25519");
            signature.initVerify(publicKey);
            signature.update("install-key-check".getBytes(StandardCharsets.UTF_8));
            if (!signature.verify(DeviceIdentity.decode(deviceIdentity.sign("install-key-check")))) {
                throw new CredentialFailure(CredentialFailure.Kind.DAMAGED, "Install identity keys do not match", "key mismatch", null);
            }
            DeviceIdentity deviceIdentity2 = deviceIdentity;
            return deviceIdentity2;
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new CredentialFailure(CredentialFailure.Kind.DAMAGED, "Unable to read install identity; restore identity.json or reset the license", generalSecurityException.getClass().getSimpleName(), generalSecurityException);
        }
        finally {
            Arrays.fill(byArray, (byte)0);
        }
    }

    static void privatePermissions(Path path, boolean bl) throws IOException {
        try {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString(bl ? "rwx------" : "rw-------"));
        }
        catch (UnsupportedOperationException unsupportedOperationException) {
            // empty catch block
        }
    }

    public String publicKey() {
        return DeviceIdentity.encode(this.L.getPublic().getEncoded());
    }

    public String fingerprint() {
        return DeviceIdentity.hash(this.L.getPublic().getEncoded());
    }

    public String sign(String string) throws IOException {
        try {
            Signature signature = Signature.getInstance("Ed25519");
            signature.initSign(this.L.getPrivate());
            signature.update(string.getBytes(StandardCharsets.UTF_8));
            return DeviceIdentity.encode(signature.sign());
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new IOException("Install signature failed", generalSecurityException);
        }
    }

    public static String hash(String string) {
        return DeviceIdentity.hash(string.getBytes(StandardCharsets.UTF_8));
    }

    static String hash(byte[] byArray) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byArray));
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException(noSuchAlgorithmException);
        }
    }

    public static String nonce() {
        byte[] byArray = new byte[32];
        new SecureRandom().nextBytes(byArray);
        return HexFormat.of().formatHex(byArray);
    }

    static String encode(byte[] byArray) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(byArray);
    }

    static byte[] decode(String string) {
        return Base64.getUrlDecoder().decode(string);
    }
}

