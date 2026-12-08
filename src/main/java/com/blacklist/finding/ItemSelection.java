/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.finding;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ItemSelection {
    public static final int CAPACITY = 32;
    public static final String VERSION = "Selection Version";
    public static final String ERROR = "Selection Error";
    public static final String MODE = "Item Mode";
    public static final String HOTBAR = "Protect Hotbar";
    public static final String NAMED = "Protect Named Items";
    public static final String ENCHANTED = "Protect Enchanted Items";
    public static final String FILLED = "Protect Filled Containers";
    public static final List<String> MODES = List.of("Selected items", "All except excluded", "All inventory items");

    public static String selectedKey(int n) {
        return "Selected Item " + (n + 1);
    }

    public static String excludedKey(int n) {
        return "Excluded Item " + (n + 1);
    }

    public static boolean validId(String string) {
        return string != null && string.length() <= 128 && string.matches("[a-z0-9_.-]+:[a-z0-9/._-]+");
    }

    public static Policy policy(Map<String, ?> map) {
        try {
            if (!"1".equals(map.get(VERSION))) {
                throw new IllegalArgumentException("Unsupported item selection version");
            }
            String string = ItemSelection.X(map.get(ERROR));
            String string2 = ItemSelection.X(map.get(MODE));
            if (!MODES.contains(string2)) {
                throw new IllegalArgumentException("Invalid item selection mode");
            }
            return new Policy(string2, ItemSelection.n(map, false), ItemSelection.n(map, true), ItemSelection.d(map.get(HOTBAR)), ItemSelection.d(map.get(NAMED)), ItemSelection.d(map.get(ENCHANTED)), ItemSelection.d(map.get(FILLED)), string);
        }
        catch (RuntimeException runtimeException) {
            return new Policy(MODES.getFirst(), Set.of(), Set.of(), true, true, true, true, "Invalid item selection. Open Choose items and save to repair.");
        }
    }

    private static Set<String> n(Map<String, ?> map, boolean bl) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        for (int i = 0; i < 32; ++i) {
            String string = ItemSelection.X(map.get(bl ? ItemSelection.excludedKey(i) : ItemSelection.selectedKey(i)));
            if (!string.isEmpty() && !ItemSelection.validId(string)) {
                throw new IllegalArgumentException("Invalid item ID");
            }
            if (string.isEmpty()) continue;
            linkedHashSet.add(string);
        }
        return linkedHashSet;
    }

    private static String X(Object object) {
        if (!(object instanceof String)) {
            throw new IllegalArgumentException("Expected selection text");
        }
        String string = (String)object;
        return string;
    }

    private static boolean d(Object object) {
        if (!(object instanceof Boolean)) {
            throw new IllegalArgumentException("Expected selection boolean");
        }
        Boolean bl = (Boolean)object;
        return bl;
    }

    public static List<String> normalized(Collection<String> collection) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        for (String string : collection) {
            if (!ItemSelection.validId(string)) {
                throw new IllegalArgumentException("Use an exact namespaced item ID: " + string);
            }
            linkedHashSet.add(string);
        }
        if (linkedHashSet.size() > 32) {
            throw new IllegalArgumentException("Each item list supports up to 32 items.");
        }
        return List.copyOf(linkedHashSet);
    }

    public static Set<String> keys() {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>(List.of(VERSION, ERROR, MODE, HOTBAR, NAMED, ENCHANTED, FILLED));
        for (int i = 0; i < 32; ++i) {
            linkedHashSet.add(ItemSelection.selectedKey(i));
            linkedHashSet.add(ItemSelection.excludedKey(i));
        }
        return Set.copyOf(linkedHashSet);
    }

    public static void migrate(JsonObject jsonObject) {
        boolean bl = jsonObject.keySet().stream().noneMatch(string -> ItemSelection.keys().contains(string) || string.startsWith("Selected Item ") || string.startsWith("Excluded Item ") || string.startsWith("Selection "));
        if (bl) {
            ItemSelection.i(jsonObject, true, "");
            return;
        }
        try {
            if (jsonObject.keySet().stream().anyMatch(string -> (string.startsWith("Selected Item ") || string.startsWith("Excluded Item ")) && !ItemSelection.keys().contains(string))) {
                throw new IllegalArgumentException("Unsupported item selection slot");
            }
            LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
            for (String string2 : ItemSelection.keys()) {
                JsonElement jsonElement = jsonObject.get(string2);
                if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
                    throw new IllegalArgumentException("Missing selection field");
                }
                JsonPrimitive jsonPrimitive = jsonElement.getAsJsonPrimitive();
                if (List.of(HOTBAR, NAMED, ENCHANTED, FILLED).contains(string2)) {
                    if (!jsonPrimitive.isBoolean()) {
                        throw new IllegalArgumentException("Invalid protection");
                    }
                    linkedHashMap.put(string2, jsonPrimitive.getAsBoolean());
                    continue;
                }
                if (!jsonPrimitive.isString()) {
                    throw new IllegalArgumentException("Invalid item ID field");
                }
                linkedHashMap.put(string2, jsonPrimitive.getAsString());
            }
            Policy policy = ItemSelection.policy(linkedHashMap);
            if (!policy.error.isEmpty()) {
                throw new IllegalArgumentException(policy.error);
            }
        }
        catch (RuntimeException runtimeException) {
            ItemSelection.i(jsonObject, false, "Invalid item selection. Open Choose items and save to repair.");
        }
    }

    private static void i(JsonObject jsonObject, boolean bl, String string) {
        jsonObject.addProperty(VERSION, "1");
        jsonObject.addProperty(ERROR, string);
        jsonObject.addProperty(MODE, bl ? MODES.get(2) : MODES.getFirst());
        for (String string2 : List.of(HOTBAR, NAMED, ENCHANTED, FILLED)) {
            jsonObject.addProperty(string2, Boolean.valueOf(!bl));
        }
        for (int i = 0; i < 32; ++i) {
            jsonObject.addProperty(ItemSelection.selectedKey(i), "");
            jsonObject.addProperty(ItemSelection.excludedKey(i), "");
        }
    }

    private ItemSelection() {
    }

    public record Policy(String mode, Set<String> selected, Set<String> excluded, boolean hotbar, boolean named, boolean enchanted, boolean filled, String error) {
        public Policy {
            selected = Set.copyOf(selected);
            excluded = Set.copyOf(excluded);
        }

        public String rejection(Stack stack) {
            if (!this.error.isEmpty()) {
                return this.error;
            }
            if (stack.count <= 0 || stack.id.equals("minecraft:air")) {
                return "Empty stack";
            }
            if (this.excluded.contains(stack.id)) {
                return "Excluded item";
            }
            if (this.mode.equals(MODES.getFirst()) && !this.selected.contains(stack.id)) {
                return "Item is not selected";
            }
            if (this.hotbar && stack.inventorySlot >= 0 && stack.inventorySlot < 9) {
                return "Protected hotbar";
            }
            if (this.named && stack.named) {
                return "Protected custom name";
            }
            if (this.enchanted && stack.enchanted) {
                return "Protected enchantments";
            }
            if (this.filled && stack.filled) {
                return "Protected container contents";
            }
            return "";
        }

        public boolean eligible(Stack stack) {
            return this.rejection(stack).isEmpty();
        }

        public boolean needsSelection() {
            return this.error.isEmpty() && this.mode.equals(MODES.getFirst()) && this.selected.isEmpty();
        }
    }

    public record Stack(String id, int count, int inventorySlot, boolean named, boolean enchanted, boolean filled) {
    }
}

