/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import com.blacklist.control.InputBinding;
import com.blacklist.module.setting.Setting;

public final class KeybindSetting
extends Setting<Integer> {
    private boolean a = true;

    public KeybindSetting(String string, String string2, int n) {
        super(string, string2, n);
    }

    public KeybindSetting withoutPrimaryButtons() {
        this.a = false;
        return this;
    }

    public boolean acceptsPrimaryButtons() {
        return this.a;
    }

    @Override
    public void setValue(Integer n) {
        if (n < -1 || n > 348) {
            throw new IllegalArgumentException("Invalid key code");
        }
        super.setValue(n);
    }

    @Override
    public String getValueAsString() {
        if (InputBinding.isMouse((Integer)this.getValue())) {
            return InputBinding.mouseName((Integer)this.getValue());
        }
        return (Integer)this.getValue() < 0 ? "Unbound" : "Key " + String.valueOf(this.getValue());
    }
}

