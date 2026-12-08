/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.ItemPhysicFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.ItemPoseModel;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public final class ItemPhysic
extends Module {
    private static final boolean u = ItemPhysic.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ItemPoseModel> B;
    private static ItemPhysic z;
    private final ModeSetting w = this.addSetting(new ModeSetting("Physics", "Dropped-item presentation", "Normal", "Normal", "2D"));

    public ItemPhysic() {
        super("Item Physic", "Dropped items lie flat on the ground, float in water and tumble through the air", Category.VISUALS, -1);
        z = this;
    }

    public static ItemPhysic getInstance() {
        return z;
    }

    public boolean appliesPose() {
        return this.isRuntimeActive();
    }

    public boolean faceCamera() {
        return this.w.is("2D");
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("ItemPhysic", "Dropped-item render choreography enabled; native physics retained", new Object[0]);
    }

    public static ItemPoseModel poseModel() {
        return u ? (B == null ? null : B.get()) : com.blacklist.loader.features.visuals.f.c;
    }

    public static void useStreamedPose(Supplier<ItemPoseModel> supplier) {
        if (!u) {
            throw new IllegalStateException("The streamed Item Physic host requires its bootstrap marker");
        }
        B = Objects.requireNonNull(supplier);
    }
}

