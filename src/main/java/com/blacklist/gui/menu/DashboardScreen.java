package com.blacklist.gui.menu;

import com.blacklist.gui.MenuServices;

public interface DashboardScreen {
    default public MenuAtmosphere atmosphere() {
        return MenuServices.preferences().background;
    }

    default public boolean dimAtmosphere() {
        return false;
    }
}

