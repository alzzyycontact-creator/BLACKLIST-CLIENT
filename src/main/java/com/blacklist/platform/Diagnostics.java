/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.platform;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.platform.ClientVersion;
import com.blacklist.platform.PlatformException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class Diagnostics {
    private static final ArrayDeque<String> c = new ArrayDeque();
    private static String G = "";
    private static final Set<String> w = Set.of("Auth", "Config", "Render", "API", "Module", "Error", "Releases", "Reports", "Status");
    private static final Pattern u = Pattern.compile("(?i)BLACKLIST-[A-F0-9]{4}(?:-[A-F0-9]{4}){3}|BLACKLIST-[A-F0-9]{16}|\\b[a-f0-9]{64}\\b|\\bBearer\\s+\\S+|\\bmfa\\.[\\w-]+|\\b[\\w-]{20,}\\.[\\w-]{6}\\.[\\w-]{20,}\\b|(?:license[_ -]?key|access[_ -]?token|refresh[_ -]?token|install[_ -]?token|session[_ -]?token|token|password|client[_ -]?secret|authorization|auth\\.json|hwid)\\s*[\"']?\\s*[:=][^\\r\\n]*|-----BEGIN .*PRIVATE KEY-----[\\s\\S]*?-----END .*PRIVATE KEY-----");

    public static String redact(String string) {
        if (string == null) {
            return "";
        }
        return u.matcher(string).replaceAll("[redacted]").replaceAll("(?:[A-Za-z]:\\\\|/home/|/Users/)[^\\s\"']+", "[path]").replace('\u00a7', ' ');
    }

    public static synchronized void event(String string, Event event) {
        Diagnostics.u(string, event.name());
    }

    public static synchronized void logLevel(String string, String string2, Throwable throwable) {
        if (!w.contains(string)) {
            return;
        }
        Diagnostics.u(string, string2 + " event");
        if (throwable != null) {
            G = "[Blacklist/" + string + "] " + throwable.getClass().getSimpleName();
        }
    }

    private static void u(String string, String string2) {
        if (!w.contains(string)) {
            return;
        }
        if (c.size() == 80) {
            c.removeFirst();
        }
        c.addLast("[Blacklist/" + string + "] " + string2);
    }

    public static synchronized String logs() {
        return String.join((CharSequence)"\n", c);
    }

    public static synchronized String exception() {
        return G;
    }

    public static JsonObject report(String string2, String string3, String string4, String string5, List<String> list) {
        string2 = Diagnostics.redact(string2).trim();
        string3 = Diagnostics.redact(string3).trim();
        if (string2.isEmpty() || string2.length() > 120 || string3.length() < 10 || string3.length() > 4000) {
            throw new IllegalArgumentException("Enter a title (1\u2013120 characters) and description (10\u20134000 characters).");
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("title", string2);
        jsonObject.addProperty("description", string3);
        jsonObject.addProperty("minecraftVersion", ClientVersion.MINECRAFT);
        jsonObject.addProperty("blacklistVersion", ClientVersion.VERSION);
        jsonObject.addProperty("fabricVersion", Diagnostics.redact(string4));
        jsonObject.addProperty("operatingSystem", string5.contains("Windows") ? "Windows" : (string5.contains("Mac") ? "macOS" : (string5.contains("Linux") ? "Linux" : "Other")));
        JsonArray jsonArray = new JsonArray();
        list.stream().sorted().limit(200L).filter(string -> string.matches("[A-Za-z0-9][A-Za-z0-9 _.-]{0,63}")).forEach(arg_0 -> ((JsonArray)jsonArray).add(arg_0));
        jsonObject.add("enabledModules", (JsonElement)jsonArray);
        jsonObject.addProperty("logs", Diagnostics.logs());
        jsonObject.addProperty("exception", Diagnostics.exception());
        if (jsonObject.toString().getBytes(StandardCharsets.UTF_8).length > 32768) {
            throw new PlatformException(413, "REQUEST_TOO_LARGE");
        }
        return jsonObject;
    }

    public static enum Event {

        REQUEST_STARTED,
        REQUEST_SUCCEEDED,
        REQUEST_FAILED,
        IMPORT_VALIDATED,
        IMPORT_REJECTED,
        REPORT_ACCEPTED;

    }
}

