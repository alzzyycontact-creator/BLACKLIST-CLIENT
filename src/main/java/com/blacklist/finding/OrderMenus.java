/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.finding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OrderMenus {
    public static final int ITEM_SLOTS = 45;
    public static final int MAX_SIDE = 32;

    private OrderMenus() {
    }

    public static Menu menu(String string) {
        String string2;
        String string3 = OrderMenus.plain(string);
        if (string3.startsWith("orders (page")) {
            return Menu.MAIN;
        }
        if (!string3.startsWith("orders ->")) {
            return Menu.OTHER;
        }
        return switch (string2 = string3.substring("orders ->".length()).trim()) {
            case "your orders" -> Menu.YOUR_ORDERS;
            case "edit order" -> Menu.EDIT_ORDER;
            case "collect items" -> Menu.COLLECT;
            default -> Menu.OTHER;
        };
    }

    public static Control control(String string, String string2) {
        String string3 = OrderMenus.plain(string2);
        if (string3.equals("sell") || string3.contains("sell") || "minecraft:emerald".equals(string)) {
            return Control.SELL;
        }
        if ("minecraft:chest".equals(string) && string3.equals("your orders")) {
            return Control.YOUR_ORDERS;
        }
        if ("minecraft:chest".equals(string) && string3.equals("collect")) {
            return Control.COLLECT;
        }
        if ("minecraft:dropper".equals(string) && string3.equals("drop")) {
            return Control.DROP;
        }
        if ("minecraft:arrow".equals(string) && string3.equals("next page")) {
            return Control.NEXT_PAGE;
        }
        return Control.NONE;
    }

    public static boolean ownOrder(String string, String string2, List<String> list) {
        if (!string.equals(string2)) {
            return false;
        }
        for (String string3 : list) {
            if (!OrderMenus.plain(string3).endsWith("delivered")) continue;
            return true;
        }
        return false;
    }

    public static String itemId(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        if (string2.isEmpty()) {
            return "";
        }
        if (!string2.matches("([a-z0-9_.-]+:)?[a-z0-9_./-]+")) {
            return "";
        }
        return string2.contains(":") ? string2 : "minecraft:" + string2;
    }

    public static List<Pos> area(Pos pos, Pos pos2) {
        int n = Math.abs(pos.x() - pos2.x());
        int n2 = Math.abs(pos.y() - pos2.y());
        int n3 = Math.abs(pos.z() - pos2.z());
        if (n >= 32 || n2 >= 32 || n3 >= 32) {
            return List.of();
        }
        int n4 = Integer.signum(pos2.x() - pos.x());
        int n5 = Integer.signum(pos2.y() - pos.y());
        int n6 = Integer.signum(pos2.z() - pos.z());
        ArrayList<Pos> arrayList = new ArrayList<Pos>((n + 1) * (n2 + 1) * (n3 + 1));
        for (int i = 0; i <= n2; ++i) {
            for (int j = 0; j <= n; ++j) {
                for (int k = 0; k <= n3; ++k) {
                    arrayList.add(new Pos(pos.x() + n4 * j, pos.y() + n5 * i, pos.z() + n6 * k));
                }
            }
        }
        return List.copyOf(arrayList);
    }

    public static String plain(String string) {
        if (string == null) {
            return "";
        }
        return string.replaceAll("\u00a7.", "").trim().toLowerCase(Locale.ROOT);
    }

    public static enum Menu {

        MAIN,
        YOUR_ORDERS,
        EDIT_ORDER,
        COLLECT,
        OTHER;

    }

    public static enum Control {

        YOUR_ORDERS,
        COLLECT,
        DROP,
        NEXT_PAGE,
        SELL,
        NONE;

    }

    public record Pos(int x, int y, int z) {
    }
}

