package com.blacklist.loader.features.visuals;

import com.blacklist.loader.ArmourVisibility;

public final class e
implements ArmourVisibility {
    public static final ArmourVisibility r = new e();

    public boolean hides(boolean bl, boolean bl2) {
        return !bl || bl2;
    }
}

