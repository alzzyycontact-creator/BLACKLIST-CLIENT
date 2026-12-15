package com.blacklist.gui;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReviewRegistrationTest {
    @Test void unwantedModulesAndExclusiveHooksStayRemoved() throws Exception {
        var source = Files.readString(Path.of("src/main/java/com/blacklist/module/ClientModules.java"));
        for (String retired : new String[]{"SwordInspect", "new Emotes()", "new IdleEmote()"}) assertFalse(source.contains(retired));
        assertTrue(source.contains("new SwordModels()"));
        var bindings = Files.readString(Path.of("src/main/java/com/blacklist/loader/StreamedVisuals.java"));
        assertFalse(bindings.contains("getModule(Emotes.class)"), "Retired module must not leave a required binding");
        var chat = Files.readString(Path.of("src/main/java/com/blacklist/mixin/ChatScreenMixin.java"));
        assertFalse(chat.contains("public void tick()"));
        var model = Files.readString(Path.of("src/main/java/com/blacklist/mixin/spawner/ItemModelResolverMixin.java"));
        assertFalse(model.contains("@Redirect("));
        assertTrue(model.contains("blacklist$modelArgument"));
    }
}
