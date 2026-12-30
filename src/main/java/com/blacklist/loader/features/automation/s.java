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
            return new BuildRunRuntime();
        }
        if (clazz == CropHarvest.class) {
            return new CropHarvestRuntime();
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

