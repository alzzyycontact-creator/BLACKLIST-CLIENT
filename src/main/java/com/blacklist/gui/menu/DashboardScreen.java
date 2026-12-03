/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.MenuAtmosphere;

public interface DashboardScreen {
    default public MenuAtmosphere atmosphere() {
        return MenuServices.preferences().background;
    }

    default public boolean dimAtmosphere() {
        return false;
    }
}

