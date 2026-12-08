/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.time.TimeChangerFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.TimeTransform;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public class TimeChanger
extends Module {
    private static final boolean T = TimeChanger.class.getResource("/blacklist-time-loader.marker") != null;
    private static volatile Supplier<TimeTransform> C;
    private final NumberSetting H = this.addSetting(new NumberSetting("Time", "Local clock: 6000 is noon, 18000 is midnight", 6000.0, 0.0, 24000.0, 500.0));
    private static TimeChanger J;

    public TimeChanger() {
        super("TimeChanger", "Changes the time of day on your screen", Category.RENDER, -1);
        J = this;
    }

    public static TimeChanger getInstance() {
        return J;
    }

    public long getCustomTime() {
        return (long)((Double)this.H.getValue()).doubleValue();
    }

    public long overrideTime(long l) {
        return this.isRuntimeActive() ? TimeChanger.timeWithinDay(l, this.getCustomTime()) : l;
    }

    public static long timeWithinDay(long l, long l2) {
        if (!T) {
            return com.blacklist.loader.features.time.l.j.transform(l, l2);
        }
        Supplier<TimeTransform> supplier = C;
        TimeTransform timeTransform = supplier == null ? null : supplier.get();
        return timeTransform == null ? l : timeTransform.transform(l, l2);
    }

    public static void useStreamedTransform(Supplier<TimeTransform> supplier) {
        if (!T) {
            throw new IllegalStateException("The streamed TimeChanger host requires its bootstrap marker");
        }
        C = Objects.requireNonNull(supplier);
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("TimeChanger", "Local overworld clock override enabled; time={}; server clock retained", this.getCustomTime());
    }

    @Override
    public void onDisable() {
        BlacklistLog.debug("TimeChanger", "Local clock override released; native time resumes", new Object[0]);
    }
}

