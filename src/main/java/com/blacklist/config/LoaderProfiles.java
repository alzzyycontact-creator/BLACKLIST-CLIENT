/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.updater.StrictJson;
import com.blacklist.config.IsraelMode;
import com.blacklist.config.BlacklistPreset;
import com.blacklist.config.MenuPreferences;
import com.blacklist.config.ModuleProfileState;
import com.blacklist.config.ModuleState;
import com.blacklist.config.SettingBinds;
import com.blacklist.config.UiState;
import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.Theme;
import com.blacklist.render.effect.EffectBudgets;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeSet;
import java.util.stream.Stream;

public final class LoaderProfiles {
    private static final int c = 131072;
    private final Path Q;
    private final Path p;
    private final Path L;
    private final Path b;
    private final List<Module> D;
    private final JsonObject h;
    private String k = "Default";
    private JsonObject F = new JsonObject();
    private JsonObject u;
    private JsonObject U = new JsonObject();
    private MenuPreferences d = new MenuPreferences();
    private boolean n;
    private boolean j;

    public LoaderProfiles(Path path, List<Module> list) {
        this.Q = path.toAbsolutePath().normalize();
        this.p = this.Q.resolve("profiles");
        this.L = this.Q.resolve("active-profile.txt");
        this.b = this.Q.resolve("menu.json");
        this.D = List.copyOf(list);
        this.h = this.Y();
        this.h.getAsJsonObject("ui").addProperty("accent", (Number)-1381654);
        this.u = this.h.deepCopy();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int importClientSettings(Path path, Path path2) {
        int n;
        block24: {
            Path path3 = path.toAbsolutePath().normalize();
            Path path4 = path2.toAbsolutePath().normalize();
            if (Files.exists(path3, LinkOption.NOFOLLOW_LINKS) || !Files.isDirectory(path4, LinkOption.NOFOLLOW_LINKS)) {
                return -1;
            }
            Path path5 = path4.resolve("profiles");
            Path path6 = path4.resolve("menu.json");
            boolean bl = Files.isDirectory(path5, LinkOption.NOFOLLOW_LINKS);
            boolean bl2 = Files.isRegularFile(path6, LinkOption.NOFOLLOW_LINKS);
            if (!bl && !bl2) {
                return -1;
            }
            Path path7 = null;
            try {
                Object object;
                Object object2;
                Files.createDirectories(path3.getParent(), new FileAttribute[0]);
                path7 = Files.createTempDirectory(path3.getParent(), String.valueOf(path3.getFileName()) + ".import-", new FileAttribute[0]);
                Path path8 = path7.resolve("profiles");
                Files.createDirectory(path8, new FileAttribute[0]);
                TreeSet<String> treeSet = new TreeSet<String>();
                int n2 = 0;
                if (bl) {
                    object2 = Files.list(path5);
                    try {
                        object = object2.sorted().toList().iterator();
                        while (((java.util.Iterator)object).hasNext()) {
                            Path path9 = (Path)((java.util.Iterator)object).next();
                            String string = path9.getFileName().toString();
                            if (!string.endsWith(".json")) continue;
                            String string2 = string.substring(0, string.length() - ".json".length());
                            if (treeSet.size() >= 256 || !LoaderProfiles.A(string2) || !Files.isRegularFile(path9, LinkOption.NOFOLLOW_LINKS) || Files.size(path9) > 131072L) {
                                ++n2;
                                continue;
                            }
                            LoaderProfiles.p(path8.resolve(string), LoaderProfiles.Q(path9, 131072), true);
                            treeSet.add(string2);
                        }
                    }
                    finally {
                        if (object2 != null) {
                            object2.close();
                        }
                    }
                }
                if (Files.isRegularFile((Path)(object2 = path4.resolve("active-profile.txt")), LinkOption.NOFOLLOW_LINKS) && Files.size((Path)object2) <= 128L && treeSet.contains(object = new String(LoaderProfiles.Q((Path)object2, 128), StandardCharsets.UTF_8).strip())) {
                    LoaderProfiles.p(path7.resolve("active-profile.txt"), ((String)object).getBytes(StandardCharsets.UTF_8), true);
                }
                boolean bl3 = false;
                if (bl2 && Files.size(path6) <= 131072L) {
                    LoaderProfiles.p(path7.resolve("menu.json"), LoaderProfiles.Q(path6, 131072), true);
                    bl3 = true;
                }
                try {
                    Files.move(path7, path3, StandardCopyOption.ATOMIC_MOVE);
                }
                catch (FileAlreadyExistsException fileAlreadyExistsException) {
                    BlacklistLog.warn("Config", "Loader settings folder appeared during the client import; keeping it", new Object[0]);
                    int n3 = -1;
                    if (path7 != null) {
                        LoaderProfiles.y(path7);
                    }
                    return n3;
                }
                path7 = null;
                BlacklistLog.info("Config", "Imported {} profiles{} from {} into {}{}", treeSet.size(), bl3 ? " and interface preferences" : "", path4.getFileName(), path3.getFileName(), n2 > 0 ? " (" + n2 + " left behind: invalid name or over 128 KiB)" : "");
                n = treeSet.size();
                if (path7 == null) break block24;
            }
            catch (IOException | RuntimeException exception) {
                BlacklistLog.error("Config", "Client settings could not be imported; the Loader starts from defaults and retries next launch. The client's folder is unchanged", exception);
                int n4 = -1;
                return n4;
            }
            finally {
                if (path7 != null) {
                    LoaderProfiles.y(path7);
                }
            }
            LoaderProfiles.y(path7);
        }
        return n;
    }

    private static void y(Path path) {
        try (Stream<Path> stream = Files.walk(path, new FileVisitOption[0]);){
            for (Path path2 : stream.sorted(Comparator.reverseOrder()).toList()) {
                if (!path2.startsWith(path)) {
                    throw new IOException("Unsafe import cleanup path");
                }
                Files.deleteIfExists(path2);
            }
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.warn("Config", "An unfinished client import folder could not be removed: " + String.valueOf(path.getFileName()), new Object[0]);
        }
    }

    public synchronized void load() {
        block7: {
            this.h();
            try {
                Object object;
                this.C();
                if (Files.exists(this.L, LinkOption.NOFOLLOW_LINKS)) {
                    object = new String(LoaderProfiles.Q(this.L, 128), StandardCharsets.UTF_8).strip();
                    this.k = LoaderProfiles.S((String)object);
                }
                object = this.Z(this.k);
                if (Files.exists((Path)object, LinkOption.NOFOLLOW_LINKS)) {
                    this.i(LoaderProfiles.W((Path)object));
                    break block7;
                }
                if (this.k.equals("Default")) {
                    this.A();
                    this.save();
                    break block7;
                }
                throw new IOException("Selected loader profile is missing");
            }
            catch (IOException | RuntimeException exception) {
                this.n = true;
                BlacklistLog.error("Config", "Loader profile could not load. Preserving the original and selecting recovery", exception);
                try {
                    this.T();
                }
                catch (IOException iOException) {
                    BlacklistLog.error("Config", "Loader recovery could not be saved. The original profile is protected", iOException);
                }
            }
        }
        SoftParticles.enabled = this.d.softParticles;
        EffectBudgets.quality = this.d.effectsQuality;
        this.J();
    }

    private void J() {
        if (this.d.israelMode.save().get("active").getAsBoolean() && this.d.blacklistPreset.save().get("active").getAsBoolean()) {
            this.d.israelMode = new IsraelMode();
            this.d.blacklistPreset = new BlacklistPreset();
            this.P();
            BlacklistLog.warn("Menu", "Conflicting cosmetic preset journals ignored; loaded profile retained", new Object[0]);
        }
        this.d.israelMode.resume(this.D, this.k, this::P);
        this.d.blacklistPreset.resume(this.D, this.k, this::P);
    }

    private boolean P() {
        try {
            this.i();
            return true;
        }
        catch (IOException iOException) {
            BlacklistLog.error("Config", "Loader interface preferences could not be saved", iOException);
            return false;
        }
    }

    private void o() throws IOException {
        try {
            this.d.israelMode.beforeProfileLoad(this.D, this::P);
            this.d.blacklistPreset.beforeProfileLoad(this.D, this::P);
        }
        catch (IllegalStateException illegalStateException) {
            throw new IOException("A cosmetic preset could not restore its values; the configuration was not loaded", illegalStateException);
        }
    }

    public synchronized void save() throws IOException {
        this.C();
        if (this.n) {
            this.T();
            return;
        }
        JsonObject jsonObject = this.I();
        LoaderProfiles.p(this.Z(this.k), LoaderProfiles.f(jsonObject), false);
        this.F = jsonObject;
        this.u = this.Y();
    }

    public synchronized void saveAs(String string) throws IOException {
        this.C();
        LoaderProfiles.p(this.Z(string), LoaderProfiles.f(this.I()), true);
    }

    public synchronized JsonObject readSavedProfile(String string) throws IOException {
        this.C();
        return LoaderProfiles.W(this.Z(string));
    }

    public synchronized boolean profileExists(String string) {
        return Files.exists(this.Z(string), LinkOption.NOFOLLOW_LINKS);
    }

    public synchronized void saveCurrentAs(String string, boolean bl) throws IOException {
        this.C();
        LoaderProfiles.p(this.Z(string), LoaderProfiles.f(this.I()), !bl);
    }

    public synchronized void duplicateProfile(String string, String string2) throws IOException {
        this.C();
        LoaderProfiles.p(this.Z(string2), LoaderProfiles.f(this.readSavedProfile(string)), true);
    }

    public synchronized void renameProfile(String string, String string2) throws IOException {
        this.C();
        Path path = this.Z(string);
        Path path2 = this.Z(string2);
        if (string.equals(string2)) {
            return;
        }
        LoaderProfiles.Q(path, 131072);
        if (Files.isSymbolicLink(path2)) {
            throw new IOException("Unsafe loader profile file");
        }
        Files.createLink(path2, path);
        try {
            if (this.k.equals(string)) {
                LoaderProfiles.p(this.L, string2.getBytes(StandardCharsets.UTF_8), false);
            }
        }
        catch (IOException iOException) {
            Files.deleteIfExists(path2);
            throw iOException;
        }
        try {
            Files.delete(path);
        }
        catch (IOException iOException) {
            if (this.k.equals(string)) {
                LoaderProfiles.p(this.L, string.getBytes(StandardCharsets.UTF_8), false);
            }
            Files.deleteIfExists(path2);
            throw iOException;
        }
        if (this.k.equals(string)) {
            this.k = string2;
        }
        this.d.rename(string, string2);
        this.P();
    }

    public synchronized void deleteSavedProfile(String string) throws IOException {
        if (this.k.equals(string)) {
            throw new IOException("Load another profile before deleting the current one");
        }
        this.C();
        Path path = this.Z(string);
        LoaderProfiles.Q(path, 131072);
        Files.delete(path);
        this.d.remove(string);
        this.P();
    }

    public synchronized void resetActiveProfile() throws IOException {
        this.o();
        JsonObject jsonObject = this.Y();
        JsonObject jsonObject2 = this.F;
        JsonObject jsonObject3 = this.u;
        int n = Theme.accent;
        try {
            this.i(this.h.deepCopy());
            this.save();
        }
        catch (IOException | RuntimeException exception) {
            this.m(jsonObject);
            UiState.load(jsonObject.getAsJsonObject("ui"));
            Theme.accent = n;
            this.F = jsonObject2;
            this.u = jsonObject3;
            throw exception;
        }
    }

    public synchronized void importProfile(String string, JsonObject jsonObject, boolean bl) throws IOException {
        this.C();
        LoaderProfiles.p(this.Z(string), LoaderProfiles.f(Profiles.compatibleConfig(jsonObject)), !bl);
    }

    public synchronized void loadProfile(String string) throws IOException {
        this.C();
        String string2 = LoaderProfiles.S(string);
        JsonObject jsonObject = LoaderProfiles.W(this.Z(string2));
        this.o();
        JsonObject jsonObject2 = this.Y();
        JsonObject jsonObject3 = this.F;
        JsonObject jsonObject4 = this.u;
        int n = Theme.accent;
        try {
            this.i(jsonObject);
            LoaderProfiles.p(this.L, string2.getBytes(StandardCharsets.UTF_8), false);
        }
        catch (IOException | RuntimeException exception) {
            try {
                this.m(jsonObject2);
                UiState.load(jsonObject2.getAsJsonObject("ui"));
            }
            catch (RuntimeException runtimeException) {
                exception.addSuppressed(runtimeException);
            }
            Theme.accent = n;
            this.F = jsonObject3;
            this.u = jsonObject4;
            throw new IOException("Could not switch loader profile", exception);
        }
        this.k = string2;
        this.n = false;
    }

    public synchronized List<String> profiles() {
        List<String> list;
        block8: {
            this.C();
            Stream<Path> stream = Files.list(this.p);
            try {
                list = stream.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)).map(path -> path.getFileName().toString()).filter(string -> string.endsWith(".json")).map(string -> string.substring(0, string.length() - 5)).filter(LoaderProfiles::A).sorted().toList();
                if (stream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (stream != null) {
                        try {
                            stream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    BlacklistLog.error("Config", "Could not list loader profiles", iOException);
                    return List.of();
                }
            }
            stream.close();
        }
        return list;
    }

    public synchronized String activeProfile() {
        return this.k;
    }

    public synchronized SettingBinds settingBinds() {
        return this.d.settingBinds;
    }

    public synchronized boolean light() {
        return this.d.clickGuiLight;
    }

    public synchronized boolean motion() {
        return this.d.motion;
    }

    public synchronized MenuPreferences menuPreferences() {
        return this.d;
    }

    public synchronized int accent() {
        return Theme.accent;
    }

    public synchronized boolean hudLocked(String string) {
        return this.d.hudLocked(string);
    }

    public synchronized void hudLocked(String string, boolean bl) {
        if (string == null || !string.matches("[a-z][a-z0-9_-]{0,63}")) {
            throw new IllegalArgumentException("Invalid HUD identifier");
        }
        this.d.hudLocked(string, bl);
    }

    public synchronized void saveMenuPreferences() throws IOException {
        this.i();
    }

    public synchronized void setSettingBind(Module module, Setting<?> setting, int n) throws IOException {
        if (!this.D.contains(module) || !module.getSettings().contains(setting)) {
            throw new IllegalArgumentException("Setting does not belong to the loader registry");
        }
        SettingBinds settingBinds = this.d.settingBinds.copy();
        try {
            this.d.settingBinds.set(module, setting, n);
            this.i();
        }
        catch (IOException | RuntimeException exception) {
            this.d.settingBinds = settingBinds;
            throw exception;
        }
    }

    public synchronized void setLight(boolean bl) throws IOException {
        boolean bl2 = this.d.clickGuiLight;
        this.d.clickGuiLight = bl;
        try {
            this.i();
        }
        catch (IOException iOException) {
            this.d.clickGuiLight = bl2;
            throw iOException;
        }
    }

    public synchronized void setMotion(boolean bl) throws IOException {
        boolean bl2 = this.d.motion;
        this.d.motion = bl;
        try {
            this.i();
        }
        catch (IOException iOException) {
            this.d.motion = bl2;
            throw iOException;
        }
    }

    public synchronized void setAccent(int n) throws IOException {
        int n2 = Theme.accent;
        Theme.accent = n;
        try {
            this.save();
        }
        catch (IOException iOException) {
            Theme.accent = n2;
            throw iOException;
        }
    }

    private void h() {
        if (!Files.exists(this.b, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        try {
            JsonObject jsonObject = LoaderProfiles.W(this.b);
            boolean bl = LoaderProfiles.k(jsonObject, "clickGuiLight", false);
            boolean bl2 = LoaderProfiles.k(jsonObject, "motion", true);
            SettingBinds settingBinds = SettingBinds.load(jsonObject.get("settingBinds"));
            MenuPreferences menuPreferences = MenuPreferences.load(jsonObject);
            menuPreferences.clickGuiLight = bl;
            menuPreferences.motion = bl2;
            menuPreferences.settingBinds = settingBinds;
            this.U = jsonObject;
            this.d = menuPreferences;
        }
        catch (IOException | RuntimeException exception) {
            this.j = true;
            BlacklistLog.error("Config", "Loader interface preferences could not load. Original bytes are preserved", exception);
        }
    }

    private void i() throws IOException {
        Object object;
        this.C();
        if (this.j) {
            object = this.Q.resolve("menu.invalid-" + System.currentTimeMillis() + ".json");
            LoaderProfiles.p((Path)object, LoaderProfiles.Q(this.b, 131072), true);
        }
        object = this.U.deepCopy();
        for (Map.Entry entry : this.d.save().entrySet()) {
            object.add((String)entry.getKey(), (JsonElement)entry.getValue());
        }
        LoaderProfiles.p(this.b, LoaderProfiles.f(object), false);
        this.U = object;
        this.j = false;
    }

    private void i(JsonObject jsonObject) {
        JsonObject jsonObject2;
        if (!(!jsonObject.has("schema") || jsonObject.get("schema").isJsonPrimitive() && jsonObject.getAsJsonPrimitive("schema").isNumber() && jsonObject.get("schema").getAsDouble() == 2.0)) {
            throw new IllegalArgumentException("Unsupported loader profile schema");
        }
        int n = -1381654;
        if (jsonObject.has("ui") && (jsonObject2 = jsonObject.getAsJsonObject("ui")).has("accent")) {
            JsonElement jsonElement = jsonObject2.get("accent");
            if (!jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("Expected profile accent integer");
            }
            double d = jsonElement.getAsDouble();
            if (!Double.isFinite(d) || d != Math.rint(d) || d < -2.147483648E9 || d > 2.147483647E9) {
                throw new IllegalArgumentException("Invalid profile accent");
            }
            n = (int)d;
        }
        this.m(jsonObject);
        UiState.load(jsonObject.has("ui") ? jsonObject.getAsJsonObject("ui") : new JsonObject());
        Theme.accent = n;
        this.F = jsonObject.deepCopy();
        this.u = this.Y();
    }

    private static JsonObject f(Module module, JsonObject jsonObject) {
        return ModuleProfileState.migrate(module, jsonObject);
    }

    private void m(JsonObject jsonObject) {
        JsonObject jsonObject2 = jsonObject.has("modules") ? jsonObject.getAsJsonObject("modules") : jsonObject;
        LinkedHashMap<Module, ModuleState> linkedHashMap = new LinkedHashMap<Module, ModuleState>();
        LinkedHashMap<Module, ModuleState> linkedHashMap2 = new LinkedHashMap<Module, ModuleState>();
        for (Module module2 : this.D) {
            JsonObject jsonObject3 = this.h.getAsJsonObject("modules").getAsJsonObject(module2.getName()).deepCopy();
            for (Map.Entry entry : jsonObject2.entrySet()) {
                if (!((String)entry.getKey()).equalsIgnoreCase(module2.getName())) continue;
                JsonObject jsonObject4 = LoaderProfiles.f(module2, ((JsonElement)entry.getValue()).getAsJsonObject());
                for (Map.Entry entry2 : jsonObject4.entrySet()) {
                    if (((String)entry2.getKey()).equals("settings")) {
                        for (Map.Entry entry3 : ((JsonElement)entry2.getValue()).getAsJsonObject().entrySet()) {
                            jsonObject3.getAsJsonObject("settings").add((String)entry3.getKey(), ((JsonElement)entry3.getValue()).deepCopy());
                        }
                        continue;
                    }
                    jsonObject3.add((String)entry2.getKey(), ((JsonElement)entry2.getValue()).deepCopy());
                }
            }
            linkedHashMap.put(module2, ModuleState.decode(module2, jsonObject3));
            linkedHashMap2.put(module2, ModuleState.decode(module2, ModuleState.snapshot(module2)));
        }
        try {
            linkedHashMap.forEach((module, moduleState) -> moduleState.apply((Module)module));
        }
        catch (RuntimeException runtimeException) {
            linkedHashMap2.forEach((module, moduleState) -> {
                try {
                    moduleState.apply((Module)module);
                }
                catch (RuntimeException runtimeException2) {
                    runtimeException.addSuppressed(runtimeException2);
                }
            });
            throw runtimeException;
        }
    }

    private JsonObject Y() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("schema", (Number)2);
        JsonObject jsonObject2 = new JsonObject();
        for (Module module : this.D) {
            JsonObject jsonObject3 = ModuleState.snapshot(module);
            this.d.israelMode.preserveBaseline(module, jsonObject3);
            this.d.blacklistPreset.preserveBaseline(module, jsonObject3);
            jsonObject2.add(module.getName(), (JsonElement)jsonObject3);
        }
        jsonObject.add("modules", (JsonElement)jsonObject2);
        jsonObject.add("ui", (JsonElement)UiState.save());
        return jsonObject;
    }

    private JsonObject I() {
        JsonObject jsonObject = this.Y();
        JsonObject jsonObject2 = ModuleState.preserveUnchanged((JsonElement)this.F, (JsonElement)jsonObject, (JsonElement)this.u).getAsJsonObject();
        if (this.F.isEmpty()) {
            return jsonObject2;
        }
        JsonElement jsonElement = LoaderProfiles.S(this.F.get("ui"), jsonObject.get("ui"), this.u.get("ui"));
        if (jsonElement == null) {
            jsonObject2.remove("ui");
        } else {
            jsonObject2.add("ui", jsonElement);
        }
        return jsonObject2;
    }

    private static JsonElement S(JsonElement jsonElement, JsonElement jsonElement2, JsonElement jsonElement3) {
        if (jsonElement2.equals(jsonElement3)) {
            return jsonElement == null ? null : jsonElement.deepCopy();
        }
        if (jsonElement2 instanceof JsonObject) {
            JsonObject jsonObject = (JsonObject)jsonElement2;
            if (jsonElement == null || jsonElement instanceof JsonObject) {
                JsonObject jsonObject2;
                Object object;
                if (jsonElement instanceof JsonObject) {
                    object = (JsonObject)jsonElement;
                    jsonObject2 = object.deepCopy();
                } else {
                    jsonObject2 = new JsonObject();
                }
                JsonObject jsonObject3 = jsonObject2;
                for (java.util.Map.Entry<String, com.google.gson.JsonElement> object2 : jsonObject.entrySet()) {
                    JsonElement jsonElement4;
                    JsonObject jsonObject4;
                    if (jsonElement3 instanceof JsonObject) {
                        jsonObject4 = (JsonObject)jsonElement3;
                        jsonElement4 = jsonObject4.get((String)object2.getKey());
                    } else {
                        jsonElement4 = null;
                    }
                    Object object3 = jsonElement4;
                    jsonObject4 = LoaderProfiles.S(jsonObject3.get((String)object2.getKey()), (JsonElement)object2.getValue(), object3);
                    if (jsonObject4 == null) {
                        jsonObject3.remove((String)object2.getKey());
                        continue;
                    }
                    jsonObject3.add((String)object2.getKey(), (JsonElement)jsonObject4);
                }
                if (jsonElement3 instanceof JsonObject) {
                    object = (JsonObject)jsonElement3;
                    for (Object object3 : object.keySet()) {
                        if (jsonObject.has((String)object3)) continue;
                        jsonObject3.remove((String)object3);
                    }
                }
                return jsonObject3;
            }
        }
        return jsonElement2.deepCopy();
    }

    private void A() throws IOException {
        Path path = this.Q.resolve("time-changer.properties");
        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        Module module2 = this.D.stream().filter(module -> module.getName().equals("TimeChanger")).findFirst().orElse(null);
        if (module2 == null) {
            return;
        }
        try {
            Properties properties = new Properties();
            properties.load(new ByteArrayInputStream(LoaderProfiles.Q(path, 1024)));
            String string = properties.getProperty("enabled", "false");
            int n = Integer.parseInt(properties.getProperty("time", "6000"));
            if (!string.equals("true") && !string.equals("false") || n < 0 || n > 24000 || n % 500 != 0) {
                throw new IllegalArgumentException("Invalid legacy TimeChanger setting");
            }
            JsonObject jsonObject = this.Y();
            JsonObject jsonObject2 = jsonObject.getAsJsonObject("modules").getAsJsonObject(module2.getName());
            jsonObject2.addProperty("enabled", Boolean.valueOf(Boolean.parseBoolean(string)));
            jsonObject2.getAsJsonObject("settings").addProperty("Time", (Number)n);
            this.i(jsonObject);
            BlacklistLog.info("Config", "Imported the earlier loader TimeChanger settings into Default", new Object[0]);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Config", "Earlier TimeChanger settings are unreadable. Keeping the file and defaults", runtimeException);
        }
    }

    private void T() throws IOException {
        this.C();
        byte[] byArray = LoaderProfiles.f(this.I());
        for (int i = 1; i <= 10000; ++i) {
            String string = "Recovery " + i;
            Path path = this.Z(string);
            try {
                LoaderProfiles.p(path, byArray, true);
            }
            catch (FileAlreadyExistsException fileAlreadyExistsException) {
                continue;
            }
            try {
                LoaderProfiles.p(this.L, string.getBytes(StandardCharsets.UTF_8), false);
            }
            catch (IOException iOException) {
                Files.deleteIfExists(path);
                throw iOException;
            }
            this.k = string;
            this.n = false;
            this.F = this.I();
            this.u = this.Y();
            return;
        }
        throw new IOException("Too many loader recovery profiles");
    }

    private void C() throws IOException {
        if (Files.isSymbolicLink(this.Q) || Files.isSymbolicLink(this.p)) {
            throw new IOException("Unsafe loader profile directory");
        }
        Files.createDirectories(this.p, new FileAttribute[0]);
    }

    private Path Z(String string) {
        return this.p.resolve(LoaderProfiles.S(string) + ".json");
    }

    private static String S(String string) {
        if (!LoaderProfiles.A(string)) {
            throw new IllegalArgumentException("Profile names require 1 to 32 letters, digits, spaces, _ or -");
        }
        return string;
    }

    private static boolean A(String string) {
        return string != null && !string.isBlank() && string.matches("[A-Za-z0-9 _-]{1,32}");
    }

    private static boolean k(JsonObject jsonObject, String string, boolean bl) {
        if (!jsonObject.has(string)) {
            return bl;
        }
        JsonElement jsonElement = jsonObject.get(string);
        if (!jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException("Expected boolean preference");
        }
        return jsonElement.getAsBoolean();
    }

    private static byte[] Q(Path path, int n) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.size(path) > (long)n) {
            throw new IOException("Unsafe or oversized loader profile file");
        }
        try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
            byte[] byArray = inputStream.readNBytes(n + 1);
            if (byArray.length > n) {
                throw new IOException("Loader profile exceeds its size limit");
            }
            byte[] byArray2 = byArray;
            return byArray2;
        }
    }

    private static JsonObject W(Path path) throws IOException {
        return StrictJson.configObject(LoaderProfiles.Q(path, 131072));
    }

    private static byte[] f(JsonObject jsonObject) throws IOException {
        byte[] byArray = jsonObject.toString().getBytes(StandardCharsets.UTF_8);
        StrictJson.configObject(byArray);
        return byArray;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void p(Path path, byte[] byArray, boolean bl) throws IOException {
        block16: {
            if (Files.isSymbolicLink(path)) {
                throw new IOException("Unsafe loader profile file");
            }
            if (byArray.length > 131072) {
                throw new IOException("Loader profile exceeds 128 KiB");
            }
            Path path2 = Files.createTempFile(path.getParent(), ".loader-", ".tmp", new FileAttribute[0]);
            try {
                try (FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);){
                    ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
                    while (byteBuffer.hasRemaining()) {
                        fileChannel.write(byteBuffer);
                    }
                    fileChannel.force(true);
                }
                if (bl) {
                    Files.createLink(path, path2);
                    break block16;
                }
                try {
                    Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                }
                catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                    throw new IOException("Atomic loader profile replacement is unavailable", atomicMoveNotSupportedException);
                }
            }
            finally {
                Files.deleteIfExists(path2);
            }
        }
    }
}

