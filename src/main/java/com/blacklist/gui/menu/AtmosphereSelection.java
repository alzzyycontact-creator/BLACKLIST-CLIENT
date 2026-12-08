/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.menu.MenuAtmosphere;

public final class AtmosphereSelection {
    private final MenuAtmosphere t;
    private int j;

    public AtmosphereSelection(MenuAtmosphere menuAtmosphere) {
        this.t = menuAtmosphere;
        this.j = menuAtmosphere.ordinal();
    }

    public MenuAtmosphere focused() {
        return MenuAtmosphere.values()[this.j];
    }

    public MenuAtmosphere applied() {
        return this.t;
    }

    public void select(int n) {
        this.j = Math.clamp((long)n, 0, MenuAtmosphere.values().length - 1);
    }

    public void move(int n) {
        this.select(this.j + Integer.signum(n));
    }

    public MenuAtmosphere cancel() {
        return this.t;
    }

    public MenuAtmosphere apply() {
        return this.focused();
    }
}

