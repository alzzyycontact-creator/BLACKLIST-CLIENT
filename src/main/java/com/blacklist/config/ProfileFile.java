package com.blacklist.config;

import com.blacklist.module.Module;
import com.blacklist.platform.ClientVersion;
import com.blacklist.platform.Profiles;
import com.blacklist.updater.StrictJson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Bounded, offline-only config file transfer. No file is ever overwritten. */
public final class ProfileFile {
    private ProfileFile() {}
    public static void exportFile(Path path, String name, JsonObject config) throws IOException {
        JsonObject safe = Profiles.compatibleConfig(config);
        JsonObject envelope = new JsonObject();
        envelope.addProperty("name", Profiles.safeName(name));
        envelope.addProperty("blacklistVersion", ClientVersion.VERSION);
        envelope.addProperty("minecraftVersion", ClientVersion.MINECRAFT);
        envelope.add("schemaVersion", safe.get("schema").deepCopy());
        envelope.add("config", safe);
        byte[] bytes = envelope.toString().getBytes(StandardCharsets.UTF_8);
        StrictJson.configObject(bytes);
        Files.write(path, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
    }
    public static Profiles.Preview readFile(Path path, List<Module> modules) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Choose a regular config file");
        byte[] bytes;
        try (InputStream in = Files.newInputStream(path)) { bytes = in.readNBytes(StrictJson.MAX_DOCUMENT + 1); }
        JsonObject root = StrictJson.configObject(bytes);
        // In addition to exported envelopes, accept an ordinary saved profile.
        if (!root.has("config")) {
            String name = path.getFileName().toString().replaceFirst("(?i)\\.json$", "");
            JsonObject wrapper = new JsonObject();
            wrapper.addProperty("name", Profiles.safeName(name));
            wrapper.addProperty("blacklistVersion", "unknown");
            wrapper.addProperty("minecraftVersion", "unknown");
            wrapper.add("config", root);
            root = wrapper;
        }
        Profiles.Preview result = Profiles.preview(root, modules);
        if (result.config().get("schema").getAsInt() != 2) throw new IOException("Unsupported config schema");
        return result;
    }
}
