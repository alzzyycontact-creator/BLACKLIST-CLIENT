package com.blacklist.config;

import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ProfileFileTest {
    @TempDir Path dir;
    @Test void roundTripDoesNotOverwriteOrMutateCurrentState() throws Exception {
        JsonObject config = new JsonObject(), modules = new JsonObject(), m = new JsonObject();
        config.addProperty("schema", 2); config.add("ui", new JsonObject());
        m.addProperty("enabled", true); m.add("settings", new JsonObject()); modules.add("Example", m); config.add("modules", modules);
        Path p = dir.resolve("share.json");
        ProfileFile.exportFile(p, "Example", config);
        var preview = ProfileFile.readFile(p, List.of());
        assertEquals("Example", preview.name()); assertEquals(1, preview.enabled());
        byte[] before = Files.readAllBytes(p);
        assertThrows(java.nio.file.FileAlreadyExistsException.class, () -> ProfileFile.exportFile(p, "Again", config));
        assertArrayEquals(before, Files.readAllBytes(p));
    }
    @Test void rejectsMalformedLargeAndCredentialLikeData() throws Exception {
        Path p = dir.resolve("bad.json"); Files.write(p, new byte[131073]);
        assertThrows(java.io.IOException.class, () -> ProfileFile.readFile(p, List.of()));
        Files.writeString(p, "{\"schema\":2,\"modules\":{},\"ui\":{},\"password\":\"secret\"}");
        assertThrows(RuntimeException.class, () -> ProfileFile.readFile(p, List.of()));
    }
}
