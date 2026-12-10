/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.lang.Boolean;
import java.lang.CharSequence;
import java.lang.Double;
import java.lang.Exception;
import java.lang.NoSuchFieldException;
import java.lang.Number;
import java.lang.Object;
import java.lang.String;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Map;
import net.nobleclient.upstream.uhc.HeuristicPolicy;
import net.nobleclient.upstream.uhc.UhcBotMod;

public final class ParamsFile {
    private ParamsFile() {
    }

    public static void apply(String file, HeuristicPolicy.Params p) {
        if (file == null || file.isEmpty()) {
            return;
        }
        Path path = Path.of((String)file, (String[])new String[0]);
        try {
            if (!Files.exists((Path)path, (LinkOption[])new LinkOption[0])) {
                ParamsFile.write(path, p);
                return;
            }
            JsonObject json = JsonParser.parseString((String)Files.readString((Path)path)).getAsJsonObject();
            for (Map.Entry e : json.entrySet()) {
                Field f;
                try {
                    f = HeuristicPolicy.Params.class.getField((String)e.getKey());
                }
                catch (NoSuchFieldException ignored) {
                    continue;
                }
                if (f.getType() == Double.TYPE) {
                    f.setDouble((Object)p, ((JsonElement)e.getValue()).getAsDouble());
                    continue;
                }
                if (f.getType() != Boolean.TYPE) continue;
                f.setBoolean((Object)p, ((JsonElement)e.getValue()).getAsBoolean());
            }
        }
        catch (Exception e) {
            UhcBotMod.LOG.warn("Cannot read params {}: {}", (Object)file, (Object)e.toString());
        }
    }

    private static void write(Path path, HeuristicPolicy.Params p) throws Exception {
        JsonObject json = new JsonObject();
        for (Field f : HeuristicPolicy.Params.class.getFields()) {
            if (f.getType() == Double.TYPE) {
                json.addProperty(f.getName(), (Number)Double.valueOf((double)f.getDouble((Object)p)));
                continue;
            }
            if (f.getType() != Boolean.TYPE) continue;
            json.addProperty(f.getName(), Boolean.valueOf((boolean)f.getBoolean((Object)p)));
        }
        if (path.getParent() != null) {
            Files.createDirectories((Path)path.getParent(), (FileAttribute[])new FileAttribute[0]);
        }
        Files.writeString((Path)path, (CharSequence)new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)json), (OpenOption[])new OpenOption[0]);
    }
}
