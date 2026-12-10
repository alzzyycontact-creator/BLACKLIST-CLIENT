/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.fov.FovFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.FovTransform;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class CustomFOV
extends Module {
    private static final boolean G = CustomFOV.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FovTransform> O;
    private static CustomFOV M;
    private final NumberSetting u = this.addSetting(new NumberSetting("FOV", "Field of view in degrees", 110.0, 30.0, 160.0, 1.0));

    public CustomFOV() {
        super("Custom FOV", "Changes your field of view", Category.RENDER, -1);
        M = this;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    public static float fieldOfView(float f) {
        CustomFOV customFOV = M;
        if (customFOV == null || !customFOV.isRuntimeActive()) {
            return f;
        }
        FovTransform fovTransform = G ? (O == null ? null : O.get()) : com.blacklist.loader.features.fov.y.s;
        return fovTransform == null ? f : fovTransform.transform(f, ((Double)customFOV.u.getValue()).floatValue());
    }

    public static void useStreamedTransform(Supplier<FovTransform> supplier) {
        if (!G) {
            throw new IllegalStateException("The streamed FOV host requires its bootstrap marker");
        }
        O = Objects.requireNonNull(supplier);
    }
}

