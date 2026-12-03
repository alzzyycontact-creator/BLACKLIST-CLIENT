/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;

public interface EntityTracers
extends AutoCloseable {
    public void draw(Settings var1);

    @Override
    default public void close() {
    }

    public record Settings(BooleanSetting players, BooleanSetting mobs, BooleanSetting animals, NumberSetting range, NumberSetting limit, EspStyle style) {
    }
}

