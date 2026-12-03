/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module;

public enum Category {

        COMBAT("Combat"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        VISUALS("Visuals"),
        PLAYER("Player");
    public final String displayName;

    private Category(String string2) {
        this.displayName = string2;
    }
    }

