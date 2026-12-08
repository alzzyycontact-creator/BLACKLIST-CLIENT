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
import com.blacklist.platform.PlatformException;
import com.blacklist.platform.PlatformModels;
import com.blacklist.platform.Profiles;
import java.util.ArrayList;
import java.util.List;

public record MarketplacePage(List<JsonObject> items, int total, int offset, int limit) {
    public static MarketplacePage validate(JsonObject jsonObject) {
        try {
            int n = jsonObject.get("total").getAsInt();
            int n2 = jsonObject.get("offset").getAsInt();
            int n3 = jsonObject.get("limit").getAsInt();
            if (n < 0 || n2 < 0 || n3 < 1 || n3 > 100) {
                throw PlatformException.invalid();
            }
            JsonArray jsonArray = jsonObject.getAsJsonArray("items");
            if (jsonArray.size() > n3) {
                throw PlatformException.invalid();
            }
            ArrayList<JsonObject> arrayList = new ArrayList<JsonObject>();
            for (JsonElement jsonElement : jsonArray) {
                JsonObject jsonObject2 = Profiles.object(jsonElement).deepCopy();
                for (String string : List.of("description", "author", "minecraftVersion", "blacklistVersion")) {
                    if (jsonObject2.has(string) && !jsonObject2.get(string).isJsonNull()) continue;
                    jsonObject2.addProperty(string, "");
                }
                PlatformModels.identifier(jsonObject2, "id");
                Profiles.safeName(Profiles.text(jsonObject2, "name", 32));
                PlatformModels.shareCode(jsonObject2);
                Profiles.text(jsonObject2, "description", 4000);
                Profiles.text(jsonObject2, "author", 160);
                Profiles.text(jsonObject2, "minecraftVersion", 40);
                Profiles.text(jsonObject2, "blacklistVersion", 40);
                arrayList.add(jsonObject2.deepCopy());
            }
            return new MarketplacePage(List.copyOf(arrayList), n, n2, n3);
        }
        catch (RuntimeException runtimeException) {
            throw PlatformException.invalid();
        }
    }
}

