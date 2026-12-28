package com.blacklist.render.vamp;

import com.blacklist.config.SettingValues;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.google.gson.JsonPrimitive;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisualIntegrationTest {
    @Test void originalHostNamesExistIncludingPlayerTrail() throws Exception {
        var names=new HashSet<String>();
        try(var files=Files.walk(Path.of("src/main/java/com/blacklist"))) {
            for(var file:files.filter(p->p.toString().endsWith(".java")).toList()) {
                var matcher=Pattern.compile("super\\(\\s*\"([^\"]+)\"").matcher(Files.readString(file));
                while(matcher.find())names.add(matcher.group(1).replace(" ",""));
            }
        }
        String adapter=Files.readString(Path.of("src/main/java/com/blacklist/render/vamp/ExpandedVisuals.java"));
        String map=adapter.substring(adapter.indexOf("HOSTS=Map.of("),adapter.indexOf("private static Object world"));
        var pairs=Pattern.compile("\"([^\"]+)\",\"([^\"]+)\"").matcher(map);
        int count=0;
        while(pairs.find()){assertTrue(names.contains(pairs.group(2).replace(" ","")),pairs.group(2));count++;}
        assertEquals(8,count);
    }
    @Test void sourceSwitchPreservesClassicDependenciesAndProfileValues() {
        var enabled=new BooleanSetting("Detail","",true);
        var source=new ModeSetting("Visual Source","","Classic","Classic","Expanded");
        var dependency=new BooleanSetting("Enabled","",true);
        enabled.visibleWhen(dependency::getValue).visibleAlsoWhen(()->source.is("Classic"));
        assertTrue(enabled.isVisible());
        source.setValue((String)SettingValues.decode(source,new JsonPrimitive("Expanded"),true));
        assertFalse(enabled.isVisible());assertTrue(enabled.getValue());
        source.setValue("Classic");dependency.setValue(false);assertFalse(enabled.isVisible());
        dependency.setValue(true);assertTrue(enabled.isVisible());
        assertThrows(IllegalArgumentException.class,()->SettingValues.decode(source,new JsonPrimitive("missing"),true));
    }
}
