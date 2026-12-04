/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonNull
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  com.google.gson.stream.JsonReader
 *  com.google.gson.stream.JsonToken
 */
package com.blacklist.updater;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

public final class StrictJson {
    public static final int MAX_DOCUMENT = 131072;
    static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    private static final Pattern g = Pattern.compile("0|[1-9][0-9]*");
    private static final int y = 20000;

    private StrictJson() {
    }

    public static JsonObject object(byte[] byArray) throws IOException {
        return StrictJson.e(byArray, true, 131072);
    }

    public static JsonObject object(byte[] byArray, int n) throws IOException {
        if (n < 131072 || n > 0x100000) {
            throw new IllegalArgumentException("JSON size bound");
        }
        return StrictJson.e(byArray, true, n);
    }

    public static JsonObject configObject(byte[] byArray) throws IOException {
        return StrictJson.e(byArray, false, 131072);
    }

    static JsonObject metadataObject(byte[] byArray) throws IOException {
        return StrictJson.e(byArray, false, 131072);
    }

    private static JsonObject e(byte[] byArray, boolean bl, int n) throws IOException {
        JsonObject jsonObject;
        String string;
        if (byArray.length == 0 || byArray.length > n) {
            throw StrictJson.fail("JSON document size");
        }
        try {
            string = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(byArray)).toString();
        }
        catch (CharacterCodingException characterCodingException) {
            throw StrictJson.fail("Invalid UTF-8");
        }
        StrictJson.e(string);
        JsonReader jsonReader = new JsonReader((Reader)new StringReader(string));
        try {
            jsonReader.setLenient(false);
            int[] nArray = new int[]{(int)(20000L * (long)n / 131072L)};
            JsonElement jsonElement = StrictJson.N(jsonReader, 0, nArray, bl);
            if (jsonReader.peek() != JsonToken.END_DOCUMENT || !jsonElement.isJsonObject()) {
                throw StrictJson.fail("Expected one JSON object");
            }
            jsonObject = jsonElement.getAsJsonObject();
        }
        catch (Throwable throwable) {
            try {
                try {
                    jsonReader.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IllegalStateException | NumberFormatException runtimeException) {
                throw StrictJson.fail("Malformed JSON");
            }
        }
        jsonReader.close();
        return jsonObject;
    }

    private static void e(String string) throws IOException {
        boolean bl = false;
        boolean bl2 = false;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (bl) {
                if (c < ' ') {
                    throw StrictJson.fail("Unescaped JSON control character");
                }
                if (bl2) {
                    bl2 = false;
                    continue;
                }
                if (c == '\\') {
                    bl2 = true;
                    continue;
                }
                if (c != '\"') continue;
                bl = false;
                continue;
            }
            if (c == '\"') {
                bl = true;
                continue;
            }
            if (c != '\ufeff') continue;
            throw StrictJson.fail("Unexpected JSON byte order mark");
        }
    }

    private static JsonElement N(JsonReader jsonReader, int n, int[] nArray, boolean bl) throws IOException {
        if (n > 24 || (nArray[0] = nArray[0] - 1) < 0) {
            throw StrictJson.fail("JSON structure limit");
        }
        return switch (jsonReader.peek()) {
            case BEGIN_OBJECT -> {
                jsonReader.beginObject();
                JsonObject var5_4 = new JsonObject();
                while (jsonReader.hasNext()) {
                    String var6_8 = jsonReader.nextName();
                    StrictJson.validateString(var6_8, 256);
                    if (var5_4.has(var6_8)) {
                        throw StrictJson.fail("Duplicate JSON key");
                    }
                    var5_4.add(var6_8, StrictJson.N(jsonReader, n + 1, nArray, bl));
                }
                jsonReader.endObject();
                JsonObject var4_11 = var5_4;
                yield var4_11;
            }
            case BEGIN_ARRAY -> {
                jsonReader.beginArray();
                JsonArray var5_5 = new JsonArray();
                while (jsonReader.hasNext()) {
                    var5_5.add(StrictJson.N(jsonReader, n + 1, nArray, bl));
                }
                jsonReader.endArray();
                JsonArray var4_12 = var5_5;
                yield var4_12;
            }
            case STRING -> {
                String var5_6 = jsonReader.nextString();
                StrictJson.validateString(var5_6, 131072);
                JsonPrimitive var4_13 = new JsonPrimitive(var5_6);
                yield var4_13;
            }
            case NUMBER -> {
                long var6_10;
                String var5_7 = jsonReader.nextString();
                if (!bl) {
                    if (var5_7.length() > 128 || !var5_7.matches("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")) {
                        throw StrictJson.fail("Invalid metadata JSON number");
                    }
                    try {
                        JsonPrimitive var4_14 = new JsonPrimitive((Number)new BigDecimal(var5_7));
                        yield var4_14;
                    }
                    catch (NumberFormatException var6_9) {
                        throw StrictJson.fail("Invalid metadata JSON number");
                    }
                }
                if (!g.matcher(var5_7).matches() || var5_7.length() > 16) {
                    throw StrictJson.fail("Expected unsigned integer");
                }
                try {
                    var6_10 = Long.parseLong(var5_7);
                }
                catch (NumberFormatException var8_18) {
                    throw StrictJson.fail("Integer overflow");
                }
                if (var6_10 > 0x1FFFFFFFFFFFFFL) {
                    throw StrictJson.fail("Integer outside interoperable range");
                }
                JsonPrimitive var4_15 = new JsonPrimitive((Number)var6_10);
                yield var4_15;
            }
            case BOOLEAN -> {
                JsonPrimitive var4_16 = new JsonPrimitive(Boolean.valueOf(jsonReader.nextBoolean()));
                yield var4_16;
            }
            case NULL -> {
                JsonNull var4_17;
                jsonReader.nextNull();
                yield var4_17 = JsonNull.INSTANCE;
            }
            default -> throw StrictJson.fail("Unexpected JSON token");
        };
    }

    public static void fields(JsonObject jsonObject, String ... stringArray) throws IOException {
        if (!jsonObject.keySet().equals(Set.of(stringArray))) {
            throw StrictJson.fail("Unexpected or missing JSON fields");
        }
    }

    public static JsonObject child(JsonObject jsonObject, String string) throws IOException {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonObject()) {
            throw StrictJson.fail("Expected object: " + string);
        }
        return jsonElement.getAsJsonObject();
    }

    public static String string(JsonObject jsonObject, String string, int n) throws IOException {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isString()) {
            throw StrictJson.fail("Expected string: " + string);
        }
        String string2 = jsonElement.getAsString();
        StrictJson.validateString(string2, n);
        return string2;
    }

    public static String identifier(JsonObject jsonObject, String string) throws IOException {
        String string2 = StrictJson.string(jsonObject, string, 128);
        if (!IDENTIFIER.matcher(string2).matches()) {
            throw StrictJson.fail("Invalid identifier: " + string);
        }
        return string2;
    }

    public static long number(JsonObject jsonObject, String string, long l, long l2) throws IOException {
        long l3;
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive() || !jsonElement.getAsJsonPrimitive().isNumber()) {
            throw StrictJson.fail("Expected integer: " + string);
        }
        try {
            l3 = jsonElement.getAsBigDecimal().longValueExact();
        }
        catch (ArithmeticException | NumberFormatException runtimeException) {
            throw StrictJson.fail("Expected exact integer: " + string);
        }
        if (l3 < l || l3 > l2) {
            throw StrictJson.fail("Integer out of range: " + string);
        }
        return l3;
    }

    static void validateString(String string, int n) throws IOException {
        if (string.length() > n) {
            throw StrictJson.fail("String limit");
        }
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (Character.isHighSurrogate(c)) {
                if (++i < string.length() && Character.isLowSurrogate(string.charAt(i))) continue;
                throw StrictJson.fail("Unpaired surrogate");
            }
            if (!Character.isLowSurrogate(c) && c != '\u0000') continue;
            throw StrictJson.fail("Invalid string character");
        }
    }

    static IOException fail(String string) {
        return new IOException(string);
    }
}

