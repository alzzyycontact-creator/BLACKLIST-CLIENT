/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;

public interface DropHighlight
extends AutoCloseable {
    public void draw(Settings var1);

    @Override
    default public void close() {
    }

    public record Settings(NumberSetting range, NumberSetting limit, ModeSetting mode, BooleanSetting orbs, BooleanSetting labels, EspStyle style) {
    }
}

