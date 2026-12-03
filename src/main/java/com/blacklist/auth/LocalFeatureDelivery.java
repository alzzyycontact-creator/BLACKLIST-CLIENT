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
import com.blacklist.loader.FeatureGroup;
import com.blacklist.loader.FeatureManifest;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

public final class LocalFeatureDelivery {
    private static final String ROOT = "/blacklist-features/";
    private static final int MAGIC = 1280329521;
    private static volatile FeatureManifest manifest;

    private LocalFeatureDelivery() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static FeatureGroup fetch(String string, long l) throws IOException {
        FeatureManifest featureManifest = LocalFeatureDelivery.manifest();
        String string2 = "/blacklist-features/groups/" + string + ".bin";
        try (InputStream inputStream = LocalFeatureDelivery.class.getResourceAsStream(string2);){
            FeatureGroup featureGroup;
            if (inputStream == null) {
                throw new IOException("Bundled feature group is unavailable: " + string);
            }
            DataInputStream dataInputStream = new DataInputStream(inputStream);
            if (dataInputStream.readInt() != 1280329521) {
                throw new IOException("Invalid bundled feature group header");
            }
            int n = dataInputStream.readInt();
            if (n < 1 || n > 4096) {
                throw new IOException("Invalid bundled feature group proof size");
            }
            byte[] byArray = dataInputStream.readNBytes(n);
            byte[] byArray2 = dataInputStream.readNBytes(32);
            try {
                if (byArray.length != n || byArray2.length != 32) {
                    throw new IOException("Truncated bundled feature group proof or key");
                }
                featureGroup = FeatureGroup.read(featureManifest, string, LocalFeatureDelivery.class.getClassLoader(), byArray2, dataInputStream);
            }
            catch (Throwable throwable) {
                Arrays.fill(byArray2, (byte)0);
                throw throwable;
            }
            Arrays.fill(byArray2, (byte)0);
            return featureGroup;
        }
    }

    private static FeatureManifest manifest() throws IOException {
        FeatureManifest featureManifest = manifest;
        if (featureManifest != null) {
            return featureManifest;
        }
        Class<LocalFeatureDelivery> clazz = LocalFeatureDelivery.class;
        synchronized (LocalFeatureDelivery.class) {
            featureManifest = manifest;
            if (featureManifest != null) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return featureManifest;
            }
            byte[] byArray = LocalFeatureDelivery.resource("manifest.bin", 524288);
            byte[] byArray2 = LocalFeatureDelivery.resource("manifest.sig", 64);
            try {
                JsonObject jsonObject = JsonParser.parseString((String)new String(LocalFeatureDelivery.resourceAt("/blacklist-loader-pilot.json", 4096), StandardCharsets.UTF_8)).getAsJsonObject();
                PublicKey publicKey = KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(Base64.getUrlDecoder().decode(jsonObject.get("releaseKey").getAsString())));
                JsonObject jsonObject2 = JsonParser.parseString((String)new String(byArray, StandardCharsets.UTF_8)).getAsJsonObject();
                JsonObject jsonObject3 = jsonObject2.getAsJsonObject("target");
                FeatureManifest.Identity identity = new FeatureManifest.Identity(jsonObject2.get("release").getAsString(), jsonObject2.get("measuredBuild").getAsString(), jsonObject2.get("artifactSha256").getAsString(), new FeatureManifest.Target(jsonObject3.get("edition").getAsString(), jsonObject3.get("minecraft").getAsString(), jsonObject3.get("loader").getAsString(), jsonObject3.get("channel").getAsString(), jsonObject3.get("flavor").getAsString()), jsonObject2.get("bootstrapAbi").getAsInt());
                manifest = featureManifest = FeatureManifest.verify(byArray, byArray2, publicKey, identity);
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return featureManifest;
            }
            catch (GeneralSecurityException generalSecurityException) {
                throw new IOException("Unable to verify the bundled feature manifest", generalSecurityException);
            }
        }
    }

    private static byte[] resource(String string, int n) throws IOException {
        return LocalFeatureDelivery.resourceAt(ROOT + string, n);
    }

    private static byte[] resourceAt(String string, int n) throws IOException {
        try (InputStream inputStream = LocalFeatureDelivery.class.getResourceAsStream(string);){
            int n2;
            if (inputStream == null) {
                throw new IOException("Bundled feature resource is unavailable: " + string);
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] byArray = new byte[8192];
            int n3 = 0;
            while ((n2 = inputStream.read(byArray)) != -1) {
                if ((n3 += n2) > n) {
                    throw new IOException("Bundled feature resource exceeds its size limit: " + string);
                }
                byteArrayOutputStream.write(byArray, 0, n2);
            }
            byte[] byArray2 = byteArrayOutputStream.toByteArray();
            return byArray2;
        }
    }
}

