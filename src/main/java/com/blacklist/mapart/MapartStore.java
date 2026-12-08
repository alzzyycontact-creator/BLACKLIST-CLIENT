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
 */
package com.blacklist.mapart;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.mapart.Mapart;
import com.blacklist.mapart.MapartImage;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class MapartStore {
    public static final int MAX_PER_WORLD = 256;
    private static final int t = 1;
    private static final Gson e = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path n;
    private final Map<String, List<Mapart>> M = new LinkedHashMap<String, List<Mapart>>();
    private boolean r;
    private String l = "";

    public MapartStore(Path path) {
        this.n = path;
    }

    public List<Mapart> in(String string) {
        this.s();
        return List.copyOf(this.M.getOrDefault(string, List.of()));
    }

    public Optional<Mapart> find(String string, int n) {
        this.s();
        return this.M.getOrDefault(string, List.of()).stream().filter(mapart -> mapart.mapId() == n).findFirst();
    }

    public void put(String string2, Mapart mapart) {
        this.s();
        List list = this.M.computeIfAbsent(string2, string -> new ArrayList());
        for (int i = 0; i < list.size(); ++i) {
            if (((Mapart)list.get(i)).mapId() != mapart.mapId()) continue;
            list.set(i, mapart);
            this.H();
            return;
        }
        if (list.size() >= 256) {
            throw new IllegalArgumentException("This server already has 256 maparts");
        }
        list.add(mapart);
        this.H();
    }

    public boolean remove(String string, int n) {
        this.s();
        List<Mapart> list = this.M.get(string);
        if (list == null || !list.removeIf(mapart -> mapart.mapId() == n)) {
            return false;
        }
        if (list.isEmpty()) {
            this.M.remove(string);
        }
        this.H();
        return true;
    }

    public String failure() {
        return this.l;
    }

    private void s() {
        if (this.r) {
            return;
        }
        this.r = true;
        if (!Files.exists(this.n, new LinkOption[0])) {
            return;
        }
        boolean bl = false;
        try {
            JsonObject jsonObject = JsonParser.parseString((String)Files.readString(this.n)).getAsJsonObject();
            int n = 0;
            for (Map.Entry entry : jsonObject.getAsJsonObject("worlds").entrySet()) {
                ArrayList<Mapart> arrayList = new ArrayList<Mapart>();
                HashSet<Integer> hashSet = new HashSet<Integer>();
                for (JsonElement jsonElement : ((JsonElement)entry.getValue()).getAsJsonArray()) {
                    try {
                        Mapart mapart = MapartStore.R(jsonElement.getAsJsonObject());
                        if (hashSet.add(mapart.mapId()) && arrayList.size() < 256) {
                            arrayList.add(mapart);
                            continue;
                        }
                        bl = true;
                    }
                    catch (RuntimeException runtimeException) {
                        bl = true;
                    }
                }
                if (!arrayList.isEmpty()) {
                    this.M.put((String)entry.getKey(), arrayList);
                }
                n += arrayList.size();
            }
            BlacklistLog.info("Maparts", "Loaded {} maparts for {} servers and worlds", n, this.M.size());
        }
        catch (IOException | RuntimeException exception) {
            bl = true;
            this.M.clear();
            BlacklistLog.error("Maparts", "Mapart file could not be read; starting empty", exception);
        }
        if (bl) {
            this.j();
        }
    }

    private void j() {
        Path path = this.n.resolveSibling(String.valueOf(this.n.getFileName()) + ".invalid-" + System.currentTimeMillis());
        try {
            Files.copy(this.n, path, new CopyOption[0]);
            BlacklistLog.warn("Maparts", "Damaged mapart data preserved at {}", path);
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.error("Maparts", "Could not preserve the damaged mapart file", exception);
        }
    }

    private static Mapart R(JsonObject jsonObject) {
        return new Mapart(jsonObject.get("map").getAsInt(), jsonObject.get("image").getAsString(), jsonObject.has("fit") ? jsonObject.get("fit").getAsString() : MapartImage.Fit.FILL.label, !jsonObject.has("visible") || jsonObject.get("visible").getAsBoolean());
    }

    private static JsonObject n(Mapart mapart) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("map", (Number)mapart.mapId());
        jsonObject.addProperty("image", mapart.image());
        jsonObject.addProperty("fit", mapart.fit());
        jsonObject.addProperty("visible", Boolean.valueOf(mapart.visible()));
        return jsonObject;
    }

    private void H() {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<String, List<Mapart>> entry : this.M.entrySet()) {
            JsonArray jsonArray = new JsonArray();
            for (Mapart mapart : entry.getValue()) {
                jsonArray.add((JsonElement)MapartStore.n(mapart));
            }
            jsonObject.add(entry.getKey(), (JsonElement)jsonArray);
        }
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("version", (Number)1);
        jsonObject2.add("worlds", (JsonElement)jsonObject);
        try {
            this.N(e.toJson((JsonElement)jsonObject2));
            this.l = "";
        }
        catch (IOException | RuntimeException exception) {
            this.l = "Could not save maparts; see the log.";
            BlacklistLog.error("Maparts", "Mapart save failed", exception);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void N(String string) throws IOException {
        Files.createDirectories(this.n.getParent(), new FileAttribute[0]);
        Path path = Files.createTempFile(this.n.getParent(), "maparts-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString(path, (CharSequence)string, new OpenOption[0]);
            try {
                Files.move(path, this.n, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path, this.n, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path);
        }
    }
}

