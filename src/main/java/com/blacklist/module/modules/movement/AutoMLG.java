/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.MlgFactory
 */
package com.blacklist.module.modules.movement;

import com.blacklist.loader.BucketLanding;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class AutoMLG
extends Module {
    private final NumberSetting P = this.addSetting(new NumberSetting("Fall Distance", "Blocks fallen before the water bucket is readied", 8.0, 3.0, 40.0, 1.0));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Pick Up", "Pick the water back up after landing", true));
    private final BucketLanding.Host N = new BucketLanding.Host(){

        @Override
        public Module module() {
            return AutoMLG.this;
        }

        @Override
        public NumberSetting fallDistance() {
            return AutoMLG.this.P;
        }

        @Override
        public BooleanSetting pickUp() {
            return AutoMLG.this.s;
        }
    };
    private static final boolean l = AutoMLG.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BucketLanding> F;
    private static Supplier<BucketLanding> T;
    private BucketLanding Y;
    private BucketLanding C;
    private boolean S;

    public AutoMLG() {
        super("Auto MLG", "Places water under you right before you land from a big fall", Category.MOVEMENT, -1);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        if (!this.isEnabled()) {
            return "";
        }
        BucketLanding bucketLanding = this.K();
        if (bucketLanding == null) {
            return "Waiting for the feature to load";
        }
        return bucketLanding.status();
    }

    @Override
    public void onEnable() {
        this.S = false;
        BucketLanding bucketLanding = this.p(this.D());
        if (bucketLanding == null) {
            return;
        }
        this.S = true;
        bucketLanding.enable();
    }

    @Override
    public void onDisable() {
        BucketLanding bucketLanding = this.K();
        if (bucketLanding != null) {
            bucketLanding.disable();
        }
        this.S = false;
    }

    @Override
    public void onTick() {
        BucketLanding bucketLanding = this.R();
        if (bucketLanding != null) {
            bucketLanding.tick();
        }
    }

    private BucketLanding R() {
        BucketLanding bucketLanding = this.p(this.D());
        if (bucketLanding != null && !this.S && this.isRuntimeActive()) {
            this.S = true;
            bucketLanding.enable();
        }
        return bucketLanding;
    }

    private BucketLanding K() {
        if (!l) {
            return this.p(this.g());
        }
        BucketLanding bucketLanding = T == null ? null : T.get();
        return bucketLanding != null && bucketLanding == this.C ? bucketLanding : null;
    }

    private BucketLanding D() {
        return l ? (F == null ? null : F.get()) : this.g();
    }

    private BucketLanding g() {
        if (this.Y == null) {
            this.Y = null;
        }
        return this.Y;
    }

    private BucketLanding p(BucketLanding bucketLanding) {
        if (bucketLanding != this.C) {
            this.C = bucketLanding;
            this.S = false;
            if (bucketLanding != null) {
                bucketLanding.attach(this.N);
                if (l) {
                    BlacklistLog.info("AutoMLG", "Delivered landing attached", new Object[0]);
                }
            }
        }
        return bucketLanding;
    }

    public static void useStreamedLanding(Supplier<BucketLanding> supplier, Supplier<BucketLanding> supplier2) {
        if (!l) {
            throw new IllegalStateException("The streamed Auto MLG host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        T = Objects.requireNonNull(supplier2);
    }
}

