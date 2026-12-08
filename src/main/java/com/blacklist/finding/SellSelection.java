/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.finding;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SellSelection {
    public static Map<Key, Integer> change(Map<Key, Integer> map, Key key, int n) {
        HashMap<Key, Integer> hashMap = new HashMap<Key, Integer>(map);
        int n2 = hashMap.getOrDefault(key, 0) + n;
        if (n2 < 0) {
            return Map.of();
        }
        if (n2 == 0) {
            hashMap.remove(key);
        } else {
            hashMap.put(key, n2);
        }
        return Map.copyOf(hashMap);
    }

    public static boolean completed(int n, int n2, Map<Key, Integer> map, Map<Key, Integer> map2, Map<Key, Integer> map3) {
        return n != n2 && map.isEmpty() && map2.equals(map3);
    }

    public static CloseResult afterClose(boolean bl, int n, boolean bl2, Map<Key, Integer> map, Map<Key, Integer> map2) {
        if (!bl || !map.equals(map2) || n >= 100) {
            return CloseResult.STOP;
        }
        return bl2 && n >= 5 ? CloseResult.CONTINUE : CloseResult.WAIT;
    }

    public static boolean hasCapacity(boolean bl, boolean bl2, boolean bl3, int n, int n2) {
        return bl3 && n2 > 0 && (bl || bl2 && n < n2);
    }

    public static boolean confirmation(String string, String string2, int n, int n2) {
        return SellSelection.confirmation(string, string2, List.of(), n, n2);
    }

    public static boolean confirmation(String string, String string2, List<String> list, int n, int n2) {
        if (n < n2 - 9 || n >= n2 || !Set.of("minecraft:lime_stained_glass_pane", "minecraft:green_stained_glass_pane").contains(string)) {
            return false;
        }
        String string3 = string2.strip().toLowerCase(Locale.ROOT);
        if (string3.equals("sell") || string3.equals("confirm") || string3.equals("confirm sale") || string3.startsWith("sell ") || string3.startsWith("confirm ")) {
            return true;
        }
        for (String string4 : list) {
            String string5 = string4.strip().toLowerCase(Locale.ROOT);
            if (!string5.equals("click to sell") && !string5.startsWith("click to sell ")) continue;
            return true;
        }
        return false;
    }

    public static boolean decoration(String string, String string2, int n, int n2) {
        if (n < n2 - 9 || n >= n2) {
            return false;
        }
        String string3 = string2.strip().toLowerCase(Locale.ROOT);
        if (Set.of("minecraft:black_stained_glass_pane", "minecraft:gray_stained_glass_pane").contains(string)) {
            return string3.isEmpty();
        }
        return string.equals("minecraft:red_stained_glass_pane") && (string3.equals("cancel") || string3.equals("close") || string3.equals("back") || string3.startsWith("cancel ") || string3.startsWith("close "));
    }

    private SellSelection() {
    }

    public static enum CloseResult {

        WAIT,
        CONTINUE,
        STOP;

    }

    public record Transfer(int revision, Key key, int sourceCount, Map<Key, Integer> input, Map<Key, Integer> inventory) {
        public Transfer {
            input = Map.copyOf(input);
            inventory = Map.copyOf(inventory);
        }

        public int accepted(int n, int n2, Map<Key, Integer> map, Map<Key, Integer> map2) {
            if (this.revision == n || n2 < 0 || n2 >= this.sourceCount) {
                return 0;
            }
            int n3 = this.sourceCount - n2;
            return SellSelection.change(this.input, this.key, n3).equals(map) && SellSelection.change(this.inventory, this.key, -n3).equals(map2) ? n3 : 0;
        }
    }

    public record Key(String id, Object components) {
    }
}

