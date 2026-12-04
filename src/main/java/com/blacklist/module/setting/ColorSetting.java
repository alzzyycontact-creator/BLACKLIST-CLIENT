/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import com.blacklist.module.setting.Setting;

public final class ColorSetting
extends Setting<Integer> {
    public ColorSetting(String string, String string2, int n) {
        super(string, string2, n);
    }

    @Override
    public String getValueAsString() {
        return String.format("#%08X", this.getValue());
    }
}

