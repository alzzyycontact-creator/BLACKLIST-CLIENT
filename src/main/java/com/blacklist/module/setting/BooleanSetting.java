/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;

public class BooleanSetting
extends Setting<Boolean> {
    public BooleanSetting(Module module, String string, String string2, boolean bl) {
        this(string, string2, bl);
    }

    public BooleanSetting(String string, String string2, boolean bl) {
        super(string, string2, bl);
    }

    public void toggle() {
        this.setValue((Boolean)this.getValue() == false);
    }

    @Override
    public String getValueAsString() {
        return (Boolean)this.getValue() != false ? "ON" : "OFF";
    }
}

