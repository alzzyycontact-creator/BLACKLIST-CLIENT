/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.blacklist.appearance.AppearanceHttp
 *  com.blacklist.appearance.AppearanceState
 *  com.blacklist.appearance.LocalAppearance
 *  com.blacklist.appearance.TextureCache
 *  com.blacklist.loader.BlacklistAppearance
 *  com.blacklist.module.modules.render.Mimic
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.appearance.AppearanceHttp;
import com.blacklist.appearance.AppearanceState;
import com.blacklist.appearance.LocalAppearance;
import com.blacklist.appearance.TextureCache;
import com.blacklist.loader.BlacklistAppearance;
import com.blacklist.module.modules.render.Mimic;
import com.blacklist.render.BlacklistLog;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Base64;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.MinecraftClient;

public final class w1
implements BlacklistAppearance {
    private static final ExecutorService q = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Blacklist-Assets");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile long Z;
    private final AtomicLong z = new AtomicLong();
    private volatile AppearanceState M = AppearanceState.EMPTY;
    private volatile String r = "";
    private boolean G;
    private final AtomicBoolean X = new AtomicBoolean();

    public boolean importing() {
        return this.X.get();
    }

    public String status() {
        return this.r;
    }

    public void report(String string) {
        this.r = string;
    }

    private static Path z() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config/blacklist-appearance.json");
    }

    public AppearanceState local() {
        return this.M;
    }

    public void activate() {
        BlacklistLog.info((String)"Appearance", (String)"Local appearance enabled; multiplayer sharing is removed", (Object[])new Object[0]);
        long l5 = this.z.incrementAndGet();
        q.execute(() -> {
            try {
                AppearanceState appearanceState = this.M;
                if (!this.G) {
                    Path path = w1.z();
                    if (Files.exists(path, new LinkOption[0]) && Files.size(path) <= 360000L) {
                        appearanceState = AppearanceState.parse((JsonObject)JsonParser.parseString((String)Files.readString(path)).getAsJsonObject());
                    }
                    this.G = true;
                }
                this.d(appearanceState, l5, false);
            }
            catch (Exception exception) {
                this.r = "Could not load appearance: " + exception.getMessage();
                BlacklistLog.warn((String)"Appearance", (String)"Load stage failed; original textures kept: {}", (Object[])new Object[]{exception.getMessage()});
            }
        });
    }

    public void deactivate() {
        this.z.incrementAndGet();
        LocalAppearance.clear();
        BlacklistLog.debug((String)"Appearance", (String)"Local appearance disabled; original textures restored", (Object[])new Object[0]);
    }

    public void reset(String string) {
        long l5 = this.z.incrementAndGet();
        q.execute(() -> {
            AppearanceState appearanceState = this.M;
            this.F(new AppearanceState(string.equals("skin") || string.equals("all") ? "" : appearanceState.skin(), string.equals("cape") || string.equals("all") ? "" : appearanceState.cape(), appearanceState.slim(), string.equals("cape") || string.equals("all") ? false : appearanceState.hideCape(), string.equals("name") || string.equals("all") ? "" : appearanceState.name(), new JsonObject()), l5);
        });
    }

    public void slim(boolean bl) {
        long l5 = this.z.incrementAndGet();
        q.execute(() -> {
            AppearanceState appearanceState = this.M;
            this.F(new AppearanceState(appearanceState.skin(), appearanceState.cape(), bl, appearanceState.hideCape(), appearanceState.name(), new JsonObject()), l5);
        });
    }

    public void select(String string, boolean bl) {
        long l5 = this.z.incrementAndGet();
        this.r = "Loading PNG...";
        q.execute(() -> {
            try {
                byte[] byArray;
                Path path = Path.of(string, new String[0]);
                if (Files.size(path) > 131072L) {
                    throw new IllegalArgumentException("PNG exceeds 128 KiB");
                }
                try (InputStream object = Files.newInputStream(path, new OpenOption[0]);){
                    byArray = ((InputStream)object).readNBytes(131073);
                }
                TextureCache.validate((byte[])byArray, (boolean)bl);
                String object = Base64.getEncoder().encodeToString(byArray);
                AppearanceState appearanceState = this.M;
                this.d(new AppearanceState((String)(bl ? object : appearanceState.skin()), (String)(bl ? appearanceState.cape() : object), appearanceState.slim(), bl && appearanceState.hideCape(), appearanceState.name(), new JsonObject()), l5, true);
            }
            catch (Exception exception) {
                this.r = "Load failed: " + exception.getMessage();
            }
        });
    }

    public void importUser(String string) {
        if (!string.matches("[A-Za-z0-9_]{1,16}")) {
            this.r = "Enter a Minecraft username";
            return;
        }
        if (System.nanoTime() < Z || !this.X.compareAndSet(false, true)) {
            this.r = "Please wait before starting another lookup";
            return;
        }
        Z = System.nanoTime() + TimeUnit.SECONDS.toNanos(5L);
        long l5 = this.z.incrementAndGet();
        this.r = "Looking up " + string + "...";
        BlacklistLog.info((String)"Appearance", (String)"Copying the appearance of {}", (Object[])new Object[]{string});
        q.execute(() -> {
            try {
                JsonObject jsonObject = AppearanceHttp.getJson((String)("https://api.mojang.com/users/profiles/minecraft/" + string), (int)8192);
                String string2 = jsonObject.get("id").getAsString();
                if (!string2.matches("[0-9a-fA-F]{32}")) {
                    throw new IllegalArgumentException("Invalid profile");
                }
                JsonObject jsonObject2 = AppearanceHttp.getJson((String)("https://sessionserver.mojang.com/session/minecraft/profile/" + string2), (int)32768);
                JsonObject jsonObject3 = null;
                for (JsonElement jsonElement : jsonObject2.getAsJsonArray("properties")) {
                    JsonObject jsonObject4 = jsonElement.getAsJsonObject();
                    if (!jsonObject4.get("name").getAsString().equals("textures")) continue;
                    jsonObject3 = JsonParser.parseString((String)new String(Base64.getDecoder().decode(jsonObject4.get("value").getAsString()), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures");
                }
                if (jsonObject3 == null || !jsonObject3.has("SKIN")) {
                    throw new IllegalArgumentException("No public skin");
                }
                JsonObject iterator = jsonObject3.getAsJsonObject("SKIN");
                boolean bl = iterator.has("metadata") && "slim".equals(iterator.getAsJsonObject("metadata").get("model").getAsString());
                this.d(new AppearanceState(w1.v((JsonObject)iterator, true), jsonObject3.has("CAPE") ? w1.v(jsonObject3.getAsJsonObject("CAPE"), false) : "", bl, !jsonObject3.has("CAPE"), jsonObject.get("name").getAsString(), new JsonObject()), l5, true);
            }
            catch (Exception exception) {
                this.r = "Import failed: " + exception.getMessage();
                BlacklistLog.warn((String)"Appearance", (String)"Import stage failed for {}; previous appearance kept: {}", (Object[])new Object[]{string, exception.getMessage()});
            }
            finally {
                this.X.set(false);
            }
        });
    }

    private static String v(JsonObject jsonObject, boolean bl) throws Exception {
        String string = jsonObject.get("url").getAsString().replace("http://", "https://");
        if (!string.matches("https://textures\\.minecraft\\.net/texture/[a-fA-F0-9]+")) {
            throw new IllegalArgumentException("Untrusted texture URL");
        }
        byte[] byArray = AppearanceHttp.getBytes((String)string, (int)131072);
        TextureCache.validate((byte[])byArray, (boolean)bl);
        return Base64.getEncoder().encodeToString(byArray);
    }

    private void F(AppearanceState appearanceState, long l5) {
        try {
            this.d(appearanceState, l5, true);
        }
        catch (Exception exception) {
            this.r = "Appearance failed: " + exception.getMessage();
        }
    }

    private void d(AppearanceState appearanceState, long l5, boolean bl) throws Exception {
        Object object;
        NativeImage nativeImage = TextureCache.decode((String)appearanceState.skin(), (boolean)true);
        NativeImage nativeImage2 = null;
        try {
            nativeImage2 = TextureCache.decode((String)appearanceState.cape(), (boolean)false);
        }
        catch (Exception exception) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            throw exception;
        }
        if (l5 != this.z.get()) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            if (nativeImage2 != null) {
                nativeImage2.close();
            }
            return;
        }
        try {
            if (bl) {
                object = w1.z();
                Files.createDirectories(((Path)object).getParent(), new FileAttribute[0]);
                Path path = ((Path)object).resolveSibling(String.valueOf(((Path)object).getFileName()) + ".tmp");
                Files.writeString(path, (CharSequence)appearanceState.json().toString(), new OpenOption[0]);
                Files.move(path, (Path)object, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
        }
        catch (Exception exception) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            if (nativeImage2 != null) {
                nativeImage2.close();
            }
            throw exception;
        }
        this.M = appearanceState;
        NativeImage secondImage = nativeImage2;
        MinecraftClient.getInstance().execute(() -> this.F(l5, nativeImage, secondImage, appearanceState));
    }

    private /* synthetic */ void F(long l5, NativeImage nativeImage, NativeImage nativeImage2, AppearanceState appearanceState) {
        if (l5 != this.z.get()) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            if (nativeImage2 != null) {
                nativeImage2.close();
            }
            return;
        }
        LocalAppearance.clear();
        Mimic blacklist = Mimic.getInstance();
        if (blacklist != null && blacklist.isOperational()) {
            LocalAppearance.own = LocalAppearance.create((String)"own", (AppearanceState)appearanceState, (NativeImage)nativeImage, (NativeImage)nativeImage2);
        } else {
            if (nativeImage != null) {
                nativeImage.close();
            }
            if (nativeImage2 != null) {
                nativeImage2.close();
            }
        }
        this.r = "Appearance saved";
    }
}

