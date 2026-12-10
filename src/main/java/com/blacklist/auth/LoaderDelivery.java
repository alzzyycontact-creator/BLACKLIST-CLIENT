package com.blacklist.auth;

import com.blacklist.loader.FeatureGroup;
import com.blacklist.loader.FeatureSlot;
import java.io.IOException;

/** All supported feature groups are compiled into the installed client. */
public final class LoaderDelivery {
    private LoaderDelivery() {}
    public static boolean configured() { return true; }
    public static FeatureSlot.Authorization authorization() { return new FeatureSlot.Authorization(1L, true); }
    public static FeatureGroup fetch(String id, long generation) throws IOException, InterruptedException {
        return LocalFeatureDelivery.fetch(id, generation);
    }
}
