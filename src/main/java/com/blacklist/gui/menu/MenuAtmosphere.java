/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

public enum MenuAtmosphere {

        NEBULA("nebula", "Blacklist Nebula"),
        GOLDEN("golden-hour", "Golden Hour"),
        MIDNIGHT("midnight", "Midnight");
    public final String id;
    public final String title;

    private MenuAtmosphere(String string2, String string3) {
        this.id = string2;
        this.title = string3;
    }

    public static MenuAtmosphere fromId(String string) {
        for (MenuAtmosphere menuAtmosphere : MenuAtmosphere.values()) {
            if (!menuAtmosphere.id.equals(string)) continue;
            return menuAtmosphere;
        }
        return NEBULA;
    }
    }

