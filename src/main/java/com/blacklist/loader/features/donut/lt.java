/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.loader.features.donut.z;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.CallSite;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;

@Environment(value=EnvType.CLIENT)
public final class lt {
    private static final lt O = new lt();
    private static final Gson W = new GsonBuilder().setPrettyPrinting().create();
    private final Map<String, Integer> H = new LinkedHashMap<String, Integer>();
    private final Map<String, Set<String>> v = new LinkedHashMap<String, Set<String>>();

    private lt() {
        this.O();
    }

    public static lt J() {
        return O;
    }

    private static Path N() {
        return z.q("arrow-game-layout.json");
    }

    public String L() {
        String string;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.getCurrentServerEntry() != null && (string = minecraftClient.getCurrentServerEntry().address) != null && !string.isBlank()) {
            return string.trim();
        }
        if (minecraftClient != null && minecraftClient.getServer() != null) {
            return "singleplayer";
        }
        return "world";
    }

    public int B() {
        Integer n2 = this.H.get(this.L());
        return n2 == null ? -1 : n2;
    }

    public boolean hasXMap() {
        return this.B() >= 0;
    }

    public void setXMapId(int n2) {
        if (n2 < 0) {
            this.H.remove(this.L());
        } else {
            this.H.put(this.L(), n2);
        }
        this.save();
    }

    private String r() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient == null || minecraftClient.world == null ? "minecraft:overworld" : minecraftClient.world.getRegistryKey().getValue().toString();
    }

    private String w(BlockPos blockPos) {
        return this.r() + ";" + blockPos.getX() + "," + blockPos.getY() + "," + blockPos.getZ();
    }

    public boolean l(BlockPos blockPos) {
        Set<String> set = this.v.get(this.L());
        return blockPos != null && set != null && set.contains(this.w(blockPos));
    }

    public int q() {
        Set<String> set = this.v.get(this.L());
        return set == null ? 0 : set.size();
    }

    public void E(BlockPos blockPos) {
        if (blockPos == null) {
            this.v.remove(this.L());
        } else {
            this.v.computeIfAbsent(this.L(), string -> new LinkedHashSet()).add(this.w(blockPos));
        }
        this.save();
    }

    public void save() {
        JsonObject jsonObject = new JsonObject();
        JsonObject jsonObject2 = new JsonObject();
        for (Map.Entry<String, Integer> object2 : this.H.entrySet()) {
            jsonObject2.addProperty(object2.getKey(), (Number)object2.getValue());
        }
        jsonObject.add("servers", (JsonElement)jsonObject2);
        JsonObject jsonObject3 = new JsonObject();
        for (Map.Entry<String, Set<String>> entry : this.v.entrySet()) {
            JsonArray jsonArray = new JsonArray();
            entry.getValue().forEach(arg_0 -> ((JsonArray)jsonArray).add(arg_0));
            jsonObject3.add(entry.getKey(), (JsonElement)jsonArray);
        }
        jsonObject.add("noteblocks", (JsonElement)jsonObject3);
        Path path = lt.N();
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Files.writeString(path, (CharSequence)W.toJson((JsonElement)jsonObject), new OpenOption[0]);
        }
        catch (Exception exception) {
            BlacklistLog.warn((String)"Rig", (String)"Could not save arrow game layout to {}: {}", (Object[])new Object[]{path, exception.getMessage()});
        }
    }

    private void O() {
        Path path = lt.N();
        if (!Files.exists(path, new LinkOption[0])) {
            return;
        }
        try {
            JsonElement jsonElement;
            JsonObject jsonObject;
            JsonElement jsonElement2 = JsonParser.parseString((String)Files.readString(path));
            if (jsonElement2 == null || !jsonElement2.isJsonObject()) {
                return;
            }
            JsonObject jsonObject2 = jsonElement2.getAsJsonObject();
            if (jsonObject2.has("servers") && jsonObject2.get("servers").isJsonObject()) {
                jsonObject = jsonObject2.getAsJsonObject("servers");
                this.H.clear();
                for (String string : jsonObject.keySet()) {
                    jsonElement = jsonObject.get(string);
                    if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isNumber()) continue;
                    this.H.put(string, jsonElement.getAsInt());
                }
            }
            if (jsonObject2.has("noteblocks") && jsonObject2.get("noteblocks").isJsonObject()) {
                jsonObject = jsonObject2.getAsJsonObject("noteblocks");
                this.v.clear();
                for (String string : jsonObject.keySet()) {
                    jsonElement = jsonObject.get(string);
                    if (jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString()) {
                        this.v.put(string, new LinkedHashSet<CallSite>(List.of("minecraft:overworld;" + jsonElement.getAsString())));
                        continue;
                    }
                    if (jsonElement == null || !jsonElement.isJsonArray()) continue;
                    LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
                    for (JsonElement jsonElement3 : jsonElement.getAsJsonArray()) {
                        if (!jsonElement3.isJsonPrimitive() || !jsonElement3.getAsJsonPrimitive().isString()) continue;
                        linkedHashSet.add(jsonElement3.getAsString());
                    }
                    this.v.put(string, linkedHashSet);
                }
            }
        }
        catch (Exception exception) {
            BlacklistLog.warn((String)"Rig", (String)"Could not load arrow game layout from {}: {}", (Object[])new Object[]{path, exception.getMessage()});
        }
    }
}

