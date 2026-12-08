/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.player;

import com.blacklist.audio.BassBoostAudio;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Locale;
import java.util.Set;

public final class BassBooster
extends Module {
    private static BassBooster O;
    private final NumberSetting g = this.addSetting(new NumberSetting("Boost", "How much louder the bass gets, in decibels; high values also duck the rest of the mix", 16.0, 0.0, 30.0, 0.5));
    private final NumberSetting d = this.addSetting(new NumberSetting("Frequency", "Bass below about this many hertz is boosted; lower values only touch the deepest rumble", 120.0, 50.0, 250.0, 5.0));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("Music and Discs", "Boost background music and music discs", true));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Game Sounds", "Boost blocks, mobs, players, weather and ambient sounds", true));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Menu Sounds", "Boost interface clicks and other menu sounds", false));

    public BassBooster() {
        super("Bass Booster", "Adds more bass to game sounds and music", Category.PLAYER, -1);
        O = this;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public String getStatus() {
        if (BassBoostAudio.unsupported()) {
            return "Unsupported";
        }
        double d = BassBoostAudio.maxBoostDb();
        return (Double)this.g.getValue() > d ? String.format(Locale.ROOT, "Max %.0f dB", Math.floor(d)) : "";
    }

    public static BassBoostAudio.Tuning tuning() {
        boolean bl;
        BassBooster bassBooster = O;
        if (bassBooster == null || !bassBooster.isRuntimeActive()) {
            return null;
        }
        double d = (Double)bassBooster.g.getValue();
        boolean bl2 = bl = (Boolean)bassBooster.f.getValue() != false || (Boolean)bassBooster.F.getValue() != false || (Boolean)bassBooster.x.getValue() != false;
        if (!(d > 0.0) || !bl) {
            return null;
        }
        return new BassBoostAudio.Tuning(d, (Double)bassBooster.d.getValue(), (Boolean)bassBooster.f.getValue(), (Boolean)bassBooster.F.getValue(), (Boolean)bassBooster.x.getValue());
    }
}

