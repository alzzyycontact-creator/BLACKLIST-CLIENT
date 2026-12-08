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
package com.blacklist.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.render.BlacklistLog;
import com.blacklist.waypoint.Waypoint;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class WaypointStore {
    public static final int MAX_PER_WORLD = 256;
    private static final int X = 1;
    private static final Gson l = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path W;
    private final Map<String, List<Waypoint>> N = new LinkedHashMap<String, List<Waypoint>>();
    private boolean u;
    private String P = "";

    public WaypointStore(Path path) {
        this.W = path;
    }

    public static String serverKey(String string) {
        return "server:" + (string == null || string.isBlank() ? "unknown" : string.strip().toLowerCase(Locale.ROOT));
    }

    public static String worldKey(String string) {
        return "world:" + string;
    }

    public List<Waypoint> in(String string) {
        this.T();
        return List.copyOf(this.N.getOrDefault(string, List.of()));
    }

    public boolean full(String string) {
        this.T();
        return this.N.getOrDefault(string, List.of()).size() >= 256;
    }

    public Optional<Waypoint> find(String string, String string2) {
        this.T();
        return this.N.getOrDefault(string, List.of()).stream().filter(waypoint -> waypoint.id().equals(string2)).findFirst();
    }

    public void add(String string2, Waypoint waypoint) {
        if (this.full(string2)) {
            throw new IllegalArgumentException("This server already has 256 waypoints");
        }
        this.N.computeIfAbsent(string2, string -> new ArrayList()).add(waypoint);
        this.R();
    }

    public boolean replace(String string, Waypoint waypoint) {
        this.T();
        List<Waypoint> list = this.N.get(string);
        if (list == null) {
            return false;
        }
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get(i).id().equals(waypoint.id())) continue;
            list.set(i, waypoint);
            this.R();
            return true;
        }
        return false;
    }

    public boolean remove(String string, String string2) {
        this.T();
        List<Waypoint> list = this.N.get(string);
        if (list == null || !list.removeIf(waypoint -> waypoint.id().equals(string2))) {
            return false;
        }
        if (list.isEmpty()) {
            this.N.remove(string);
        }
        this.R();
        return true;
    }

    public String failure() {
        return this.P;
    }

    private void T() {
        if (this.u) {
            return;
        }
        this.u = true;
        if (!Files.exists(this.W, new LinkOption[0])) {
            return;
        }
        boolean bl = false;
        try {
            JsonObject jsonObject = JsonParser.parseString((String)Files.readString(this.W)).getAsJsonObject();
            int n = 0;
            for (Map.Entry entry : jsonObject.getAsJsonObject("worlds").entrySet()) {
                ArrayList<Waypoint> arrayList = new ArrayList<Waypoint>();
                for (JsonElement jsonElement : ((JsonElement)entry.getValue()).getAsJsonArray()) {
                    try {
                        arrayList.add(WaypointStore.L(jsonElement.getAsJsonObject()));
                    }
                    catch (RuntimeException runtimeException) {
                        bl = true;
                    }
                }
                if (!arrayList.isEmpty()) {
                    this.N.put((String)entry.getKey(), arrayList);
                }
                n += arrayList.size();
            }
            BlacklistLog.info("Waypoints", "Loaded {} waypoints for {} servers and worlds", n, this.N.size());
        }
        catch (IOException | RuntimeException exception) {
            bl = true;
            this.N.clear();
            BlacklistLog.error("Waypoints", "Waypoint file could not be read; starting empty", exception);
        }
        if (bl) {
            this.n();
        }
    }

    private void n() {
        Path path = this.W.resolveSibling(String.valueOf(this.W.getFileName()) + ".invalid-" + System.currentTimeMillis());
        try {
            Files.copy(this.W, path, new CopyOption[0]);
            BlacklistLog.warn("Waypoints", "Damaged waypoint data preserved at {}", path);
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.error("Waypoints", "Could not preserve the damaged waypoint file", exception);
        }
    }

    private static Waypoint L(JsonObject jsonObject) {
        return new Waypoint(jsonObject.get("id").getAsString(), jsonObject.get("name").getAsString(), jsonObject.get("x").getAsInt(), jsonObject.get("y").getAsInt(), jsonObject.get("z").getAsInt(), jsonObject.get("dimension").getAsString(), jsonObject.get("color").getAsInt(), !jsonObject.has("visible") || jsonObject.get("visible").getAsBoolean());
    }

    private static JsonObject Y(Waypoint waypoint) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", waypoint.id());
        jsonObject.addProperty("name", waypoint.name());
        jsonObject.addProperty("x", (Number)waypoint.x());
        jsonObject.addProperty("y", (Number)waypoint.y());
        jsonObject.addProperty("z", (Number)waypoint.z());
        jsonObject.addProperty("dimension", waypoint.dimension());
        jsonObject.addProperty("color", (Number)waypoint.color());
        jsonObject.addProperty("visible", Boolean.valueOf(waypoint.visible()));
        return jsonObject;
    }

    private void R() {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<String, List<Waypoint>> entry : this.N.entrySet()) {
            JsonArray jsonArray = new JsonArray();
            for (Waypoint waypoint : entry.getValue()) {
                jsonArray.add((JsonElement)WaypointStore.Y(waypoint));
            }
            jsonObject.add(entry.getKey(), (JsonElement)jsonArray);
        }
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("version", (Number)1);
        jsonObject2.add("worlds", (JsonElement)jsonObject);
        try {
            this.U(l.toJson((JsonElement)jsonObject2));
            this.P = "";
        }
        catch (IOException | RuntimeException exception) {
            this.P = "Could not save waypoints; see the log.";
            BlacklistLog.error("Waypoints", "Waypoint save failed", exception);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void U(String string) throws IOException {
        Files.createDirectories(this.W.getParent(), new FileAttribute[0]);
        Path path = Files.createTempFile(this.W.getParent(), "waypoints-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString(path, (CharSequence)string, new OpenOption[0]);
            try {
                Files.move(path, this.W, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path, this.W, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path);
        }
    }
}

