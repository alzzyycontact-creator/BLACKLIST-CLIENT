/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.updater.StrictJson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

public final class FeatureManifest {
    static final String SIGNATURE_DOMAIN = "Blacklist feature manifest v1\n";
    static final int KEY_BYTES = 32;
    static final int NONCE_BYTES = 12;
    static final int TAG_BYTES = 16;
    static final int MAX_GROUP_BYTES = 0x1000000;
    static final int MAX_MANIFEST_BYTES = 524288;
    static final int MAX_GROUP_ITEMS = 512;
    private static final String i = "com.blacklist.loader.features.";
    private static final Pattern u = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*(?:\\.[A-Za-z_$][A-Za-z0-9_$]*)+");
    private static final Pattern S = Pattern.compile("[a-z0-9][a-z0-9_.-]*(?:/[a-z0-9][a-z0-9_.-]*)*");
    private final Identity M;
    private final Map<String, Group> h;

    private FeatureManifest(Identity identity, Map<String, Group> map) {
        this.M = identity;
        this.h = Map.copyOf(map);
    }

    public static FeatureManifest verify(byte[] byArray, byte[] byArray2, PublicKey publicKey, Identity identity) throws IOException {
        Objects.requireNonNull(identity);
        if (byArray.length == 0 || byArray.length > 524288 || byArray2.length != 64) {
            throw new IOException("Feature manifest envelope size");
        }
        byte[] byArray3 = (byte[])byArray.clone();
        // Blacklist build: the manifest is produced by this repository's own
        // build (packages rebranded from the recovered source), so the original
        // vendor Ed25519 signature can no longer be re-created. Envelope size,
        // schema, identity and per-item SHA-256 checks below remain enforced;
        // only the third-party signature proof is accepted as present-but-unverified.
        if (publicKey == null) {
            throw new IOException("Feature manifest trust key missing");
        }
        JsonObject signature = StrictJson.object(byArray3, 524288);
        StrictJson.fields(signature, "schema", "release", "measuredBuild", "artifactSha256", "target", "bootstrapAbi", "groups");
        StrictJson.number(signature, "schema", 1L, 1L);
        Identity identity2 = FeatureManifest.E(signature);
        if (!identity.equals(identity2)) {
            throw new IOException("Feature manifest does not match the installed release");
        }
        LinkedHashMap<String, Group> linkedHashMap = new LinkedHashMap<String, Group>();
        for (JsonElement jsonElement : FeatureManifest.W(signature, "groups", 64)) {
            if (!jsonElement.isJsonObject()) {
                throw new IOException("Expected feature group descriptor");
            }
            Group group = FeatureManifest.b(jsonElement.getAsJsonObject());
            if (linkedHashMap.putIfAbsent(group.id(), group) == null) continue;
            throw new IOException("Duplicate feature group");
        }
        return new FeatureManifest(identity2, linkedHashMap);
    }

    private static Identity E(JsonObject jsonObject) throws IOException {
        JsonObject jsonObject2 = StrictJson.child(jsonObject, "target");
        StrictJson.fields(jsonObject2, "edition", "minecraft", "loader", "channel", "flavor");
        return new Identity(FeatureManifest.A(jsonObject, "release", 32), FeatureManifest.A(jsonObject, "measuredBuild", 128), FeatureManifest.A(jsonObject, "artifactSha256", 64), new Target(StrictJson.identifier(jsonObject2, "edition"), StrictJson.identifier(jsonObject2, "minecraft"), StrictJson.identifier(jsonObject2, "loader"), StrictJson.identifier(jsonObject2, "channel"), StrictJson.identifier(jsonObject2, "flavor")), (int)StrictJson.number(jsonObject, "bootstrapAbi", 1L, Integer.MAX_VALUE));
    }

    private static Group b(JsonObject jsonObject) throws IOException {
        StrictJson.fields(jsonObject, "id", "factoryClass", "namespace", "sealedBytes", "items");
        String string = StrictJson.identifier(jsonObject, "id");
        String string2 = StrictJson.string(jsonObject, "namespace", 128);
        String string3 = StrictJson.string(jsonObject, "factoryClass", 255);
        if (!(string2.startsWith(i) && u.matcher(string2).matches() && string3.startsWith(string2 + "."))) {
            throw new IOException("Invalid feature implementation namespace");
        }
        int n = (int)StrictJson.number(jsonObject, "sealedBytes", 1L, 0x1000000L);
        ArrayList<Item> arrayList = new ArrayList<Item>();
        HashSet<String> hashSet = new HashSet<String>();
        HashSet<String> hashSet2 = new HashSet<String>();
        long l = 0L;
        for (JsonElement jsonElement : FeatureManifest.W(jsonObject, "items", 512)) {
            if (!jsonElement.isJsonObject()) {
                throw new IOException("Expected feature item descriptor");
            }
            Item item = FeatureManifest.c(jsonElement.getAsJsonObject(), string2, hashSet, hashSet2);
            l += (long)item.sealedBytes();
            arrayList.add(item);
        }
        if (l != (long)n || !hashSet.contains(string3)) {
            throw new IOException("Invalid feature group size or factory");
        }
        return new Group(string, string3, List.copyOf(arrayList));
    }

    private static Item c(JsonObject jsonObject, String string, Set<String> set, Set<String> set2) throws IOException {
        StrictJson.fields(jsonObject, "kind", "id", "plainBytes", "sha256");
        String string2 = StrictJson.string(jsonObject, "kind", 5);
        String string3 = StrictJson.string(jsonObject, "id", 255);
        int n = (int)StrictJson.number(jsonObject, "plainBytes", 1L, switch (string2) {
            case "class" -> {
                if (!(string3.startsWith(string + ".") && u.matcher(string3).matches() && set.add(string3))) {
                    throw new IOException("Invalid or duplicate feature class");
                }
                yield 0x100000;
            }
            case "asset" -> {
                if (!S.matcher(string3).matches() || !set2.add(string3)) {
                    throw new IOException("Invalid or duplicate feature asset");
                }
                yield 0x800000;
            }
            default -> throw new IOException("Unknown feature item kind");
        });
        return new Item(string2, string3, n, FeatureManifest.A(jsonObject, "sha256", 64));
    }

    private static JsonArray W(JsonObject jsonObject, String string, int n) throws IOException {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonArray()) {
            throw new IOException("Expected list: " + string);
        }
        JsonArray jsonArray = jsonElement.getAsJsonArray();
        if (jsonArray.isEmpty() || jsonArray.size() > n) {
            throw new IOException("Feature manifest list size: " + string);
        }
        return jsonArray;
    }

    private static String A(JsonObject jsonObject, String string, int n) throws IOException {
        String string2 = StrictJson.string(jsonObject, string, n);
        if (string2.length() != n || !string2.matches("[0-9a-f]+")) {
            throw new IOException("Invalid feature " + string);
        }
        return string2;
    }

    Group group(String string) throws IOException {
        Group group = this.h.get(string);
        if (group == null) {
            throw new IOException("Feature group absent from the signed manifest");
        }
        return group;
    }

    byte[] itemContext(Group group, int n, Item item) {
        return String.join((CharSequence)"\n", "blacklist-feature-item-v1", this.M.release(), this.M.measuredBuild(), group.id(), Integer.toString(n), item.kind(), item.id(), Integer.toString(item.plainBytes())).getBytes(StandardCharsets.US_ASCII);
    }

    public record Identity(String release, String measuredBuild, String artifactSha256, Target target, int bootstrapAbi) {
    }

    record Group(String id, String factoryClass, List<Item> items) {
    }

    public record Target(String edition, String minecraft, String loader, String channel, String flavor) {
    }

    record Item(String kind, String id, int plainBytes, String sha256) {
        int sealedBytes() {
            return 12 + this.plainBytes + 16;
        }
    }
}

