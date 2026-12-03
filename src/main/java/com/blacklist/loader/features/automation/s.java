/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.AirPlacement
 *  com.blacklist.loader.AnchorHunt
 *  com.blacklist.loader.AreaDig
 *  com.blacklist.loader.BuildRun
 *  com.blacklist.loader.CropHarvest
 *  com.blacklist.loader.FeatureBundle
 *  com.blacklist.loader.PilotFlight
 *  com.blacklist.loader.ToolSwitch
 *  com.blacklist.loader.TunnelDig
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.AirPlacement;
import com.blacklist.loader.AnchorHunt;
import com.blacklist.loader.AreaDig;
import com.blacklist.loader.BuildRun;
import com.blacklist.loader.CropHarvest;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.PilotFlight;
import com.blacklist.loader.ToolSwitch;
import com.blacklist.loader.TunnelDig;
import com.blacklist.loader.features.automation.a;
import com.blacklist.loader.features.automation.d;
import com.blacklist.loader.features.automation.h;
import com.blacklist.loader.features.automation.i;
import com.blacklist.loader.features.automation.j;
import com.blacklist.loader.features.automation.l;
import com.blacklist.loader.features.automation.zd;
import com.blacklist.loader.features.automation.ze;

public final class s
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = s.p(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object p(Class<?> clazz) {
        if (clazz == AirPlacement.class) {
            return new l();
        }
        if (clazz == AnchorHunt.class) {
            return new j();
        }
        if (clazz == AreaDig.class) {
            return new a();
        }
        if (clazz == BuildRun.class) {
            return new ze();
        }
        if (clazz == CropHarvest.class) {
            return new zd();
        }
        if (clazz == ToolSwitch.class) {
            return new h();
        }
        if (clazz == TunnelDig.class) {
            return new d();
        }
        if (clazz == PilotFlight.class) {
            return new i();
        }
        return null;
    }
}

