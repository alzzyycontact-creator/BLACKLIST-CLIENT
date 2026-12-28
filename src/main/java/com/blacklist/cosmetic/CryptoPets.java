/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.CryptoPetsFactory
 *  net.minecraft.client.render.state.CameraRenderState
 */
package com.blacklist.cosmetic;

import com.blacklist.loader.CoinRing;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;

public final class CryptoPets
extends Module {
    public static final int MAX_COINS = 12;
    private static final boolean f = CryptoPets.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CoinRing> G;
    private static Supplier<CoinRing> g;
    private static CryptoPets N;
    private final Map<BitcoinRenderer.Coin, BooleanSetting> o = new LinkedHashMap<BitcoinRenderer.Coin, BooleanSetting>();
    private final NumberSetting P = this.addSetting(new NumberSetting("Count", "How many coins circle you", 5.0, 1.0, 12.0, 1.0));
    private final NumberSetting S = this.addSetting(new NumberSetting("Size", "Coin size", 1.3, 0.5, 2.5, 0.05));
    private final NumberSetting R = this.addSetting(new NumberSetting("Radius", "Distance from you in blocks", 1.2, 0.6, 3.0, 0.05));
    private final NumberSetting x = this.addSetting(new NumberSetting("Orbit speed", "How fast the ring turns", 1.0, 0.0, 3.0, 0.05));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Sparkle trail", "Sparks follow each coin", true));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("In first person", "Show the coins in first person", true));
    private final CoinRing z = f ? null : new com.blacklist.loader.features.render.wh();

    public CryptoPets() {
        super("Crypto Pets", "Crypto coins that spin around you", Category.RENDER, -1);
        N = this;
        for (BitcoinRenderer.Coin coin : BitcoinRenderer.COINS) {
            this.o.put(coin, this.addSetting(new BooleanSetting(coin.style(), "Include " + coin.style() + " coins", true)));
        }
    }

    public static CryptoPets getInstance() {
        return N;
    }

    public List<BitcoinRenderer.Coin> menuCoins() { return this.o.entrySet().stream().filter(e->e.getValue().getValue()).map(java.util.Map.Entry::getKey).toList(); }

    public List<Setting<?>> coinSettings() {
        return List.copyOf(this.o.values());
    }

    public List<Setting<?>> ringSettings() {
        return List.of(this.P, this.S, this.R, this.x, this.r, this.Q);
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.debug("Pets", "Crypto Pets activated: {} coins", ((Double)this.P.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        CoinRing coinRing = this.r();
        if (coinRing != null) {
            coinRing.clear();
        }
    }

    private List<BitcoinRenderer.Coin> Q() {
        ArrayList<BitcoinRenderer.Coin> arrayList = new ArrayList<BitcoinRenderer.Coin>();
        this.o.forEach((coin, booleanSetting) -> {
            if (((Boolean)booleanSetting.getValue()).booleanValue()) {
                arrayList.add((BitcoinRenderer.Coin)coin);
            }
        });
        return arrayList;
    }

    public void prepare(float f, CameraRenderState cameraRenderState) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            CoinRing coinRing = this.r();
            if (coinRing != null) {
                coinRing.prepare(null, f);
            }
            return;
        }
        CoinRing coinRing = this.u();
        if (coinRing != null) {
            coinRing.prepare(new CoinRing.Ring(this.Q(), ((Double)this.P.getValue()).intValue(), (Double)this.S.getValue(), (Double)this.R.getValue(), (Double)this.x.getValue(), (Boolean)this.r.getValue(), (Boolean)this.Q.getValue()), f);
        }
    }

    public static double visualScale(BitcoinRenderer.Coin coin, double d) {
        return d * coin.scale();
    }

    public boolean preparedGlowing() {
        CoinRing coinRing = this.r();
        return coinRing != null && coinRing.glowing();
    }

    public void render(Render3D render3D, boolean bl) {
        CoinRing coinRing = this.r();
        if (coinRing != null) {
            coinRing.render(render3D, bl, (Double)this.S.getValue());
        }
    }

    private CoinRing u() {
        return f ? (G == null ? null : G.get()) : this.z;
    }

    private CoinRing r() {
        return f ? (g == null ? null : g.get()) : this.z;
    }

    public static void useStreamedRing(Supplier<CoinRing> supplier, Supplier<CoinRing> supplier2) {
        if (!f) {
            throw new IllegalStateException("The streamed Crypto Pets host requires its bootstrap marker");
        }
        G = Objects.requireNonNull(supplier);
        g = Objects.requireNonNull(supplier2);
    }
}

