package com.blacklist.auth;

import com.blacklist.loader.FeatureGroup;
import java.io.IOException;

/** Provides only the named implementations compiled into this build. */
public final class LocalFeatureDelivery {
    private LocalFeatureDelivery() {}

    public static FeatureGroup fetch(String id, long authorizationGeneration) throws IOException {
        return FeatureGroup.bundled(id);
    }
}
