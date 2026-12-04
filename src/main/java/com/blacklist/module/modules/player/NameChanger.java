/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.StringSetting;

public final class NameChanger
extends Module {
    private static NameChanger b;
    private final StringSetting H = this.addSetting(new StringSetting("Name", "Shown instead of your username on your screen. Any text works", ""));

    public NameChanger() {
        super("Name Changer", "Shows any name you want instead of your username. Only you can see it", Category.PLAYER, -1);
        b = this;
        this.H.placeholder("Type any name");
    }

    public static NameChanger getInstance() {
        return b;
    }

    public String alias() {
        return this.isOperational() ? ((String)this.H.getValue()).strip() : "";
    }

    @Override
    public String getStatus() {
        String string = ((String)this.H.getValue()).strip();
        return string.isEmpty() ? "Type a name to use" : "Showing as " + string;
    }
}

