/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.fabricmc.loader.api.FabricLoader
 *  net.fabricmc.loader.api.ModContainer
 *  net.fabricmc.loader.api.metadata.ModOrigin
 *  net.fabricmc.loader.api.metadata.ModOrigin$Kind
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.blacklist.updater.StrictJson;
import com.blacklist.auth.AuthManager;
import com.blacklist.auth.AuthProtection;
import com.blacklist.auth.DeviceIdentity;
import com.blacklist.auth.LocalFeatureDelivery;
import com.blacklist.loader.FeatureGroup;
import com.blacklist.loader.FeatureSlot;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.Semaphore;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin;

public final class LoaderDelivery {
    private static final String i = "/blacklist-loader-pilot.json";
    private static final int F = 4096;
    private static final String c = "/assets/blacklist-client/loader/issuer-trust.json";
    private static final boolean e = LoaderDelivery.class.getResource("/blacklist-loader-staging.marker") != null;
    private static final boolean h = e && LoaderDelivery.class.getResource("/blacklist-loader-test-accounts.marker") == null;
    private static final long Y = 0x8000000L;
    private static final Semaphore d = new Semaphore(2, true);
    private static final int t = 4;
    private static final long T = 2000L;
    private static volatile String O;

    private LoaderDelivery() {
    }

    public static boolean configured() {
        return LoaderDelivery.class.getResource(i) != null;
    }

    public static FeatureSlot.Authorization authorization() {
        long l = 0;
        return new FeatureSlot.Authorization(l, (l = AuthManager.loaderAuthorization()) >= 0L);
    }

    public static FeatureGroup fetch(String string, long l) throws IOException, InterruptedException {
        return LocalFeatureDelivery.fetch(string, l);
    }

    private static Map<String, PublicKey> g() throws IOException, GeneralSecurityException {
        try (InputStream inputStream = LoaderDelivery.class.getResourceAsStream(c);){
            if (inputStream == null) {
                if (e) {
                    throw new IOException("Staging feature issuer trust is unavailable");
                }
                Map<String, PublicKey> map = AuthProtection.trustKeys();
                return map;
            }
            byte[] byArray = inputStream.readNBytes(4097);
            if (byArray.length > 4096) {
                throw new IOException("Feature issuer trust exceeds its size limit");
            }
            JsonObject jsonObject = StrictJson.object(byArray);
            if (jsonObject.size() != 1 || !jsonObject.has("staging")) {
                throw new IOException("Unexpected feature issuer trust");
            }
            HashMap<String, PublicKey> hashMap = new HashMap<String, PublicKey>();
            hashMap.put("staging", KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(DeviceIdentity.decode(StrictJson.string(jsonObject, "staging", 59)))));
            Map<String, PublicKey> map = Map.copyOf(hashMap);
            return map;
        }
    }

    private static boolean q(IOException iOException) {
        return "Feature download request refused (HTTP 429)".equals(iOException.getMessage());
    }

    private static String I() throws IOException, GeneralSecurityException {
        String string;
        String string2 = O;
        if (string2 != null) {
            return string2;
        }
        O = string = LoaderDelivery.d();
        return string;
    }

    private static String d() throws IOException, GeneralSecurityException {
        FabricLoader fabricLoader = FabricLoader.getInstance();
        ModContainer modContainer = (ModContainer)fabricLoader.getModContainer("blacklist-client").orElseThrow(() -> new IOException("Blacklist jar is unavailable"));
        ModOrigin modOrigin = modContainer.getOrigin();
        if (modOrigin.getKind() != ModOrigin.Kind.PATH || modOrigin.getPaths().size() != 1) {
            throw new IOException("BlacklistClient requires a single Fabric mod JAR");
        }
        Path path = (Path)modOrigin.getPaths().getFirst();
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            throw new IOException("BlacklistClient requires a packaged Fabric mod");
        }
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] byArray = new byte[65536];
        long l = 0L;
        try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
            int n;
            while ((n = inputStream.read(byArray)) != -1) {
                if ((l += (long)n) > 0x8000000L) {
                    throw new IOException("Loader JAR exceeds its size limit");
                }
                messageDigest.update(byArray, 0, n);
            }
        }
        return HexFormat.of().formatHex(messageDigest.digest());
    }

    private static /* synthetic */ String l(long l, JsonObject jsonObject, DeviceIdentity deviceIdentity) throws IOException {
        String string = StrictJson.string(AuthManager.loaderCredentials(l), "token", 64);
        return AuthProtection.request(false, string, StrictJson.string(jsonObject, "hwid", 128), StrictJson.string(jsonObject, "player", 32), deviceIdentity, Instant.now().getEpochSecond(), "").body().toString();
    }
}

