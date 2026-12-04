/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ArmorGameRig
 *  com.blacklist.loader.ArrowRig
 *  com.blacklist.loader.BaccaratRig
 *  com.blacklist.loader.BlackjackForceRig
 *  com.blacklist.loader.BlackjackRig
 *  com.blacklist.loader.ChestLoot
 *  com.blacklist.loader.EvenOddRig
 *  com.blacklist.loader.FeatureBundle
 *  com.blacklist.loader.FiftyFiftyRig
 *  com.blacklist.loader.FishingRig
 *  com.blacklist.loader.FortyFiveTenRig
 *  com.blacklist.loader.HigherLowerRig
 *  com.blacklist.loader.HomeReplacer
 *  com.blacklist.loader.HorseRaceRig
 *  com.blacklist.loader.MexicanJackRig
 *  com.blacklist.loader.OrderRun
 *  com.blacklist.loader.PaperRig
 *  com.blacklist.loader.PaySimulation
 *  com.blacklist.loader.RouletteRig
 *  com.blacklist.loader.SellRun
 *  com.blacklist.loader.SpawnerDisguise
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.ArmorGameRig;
import com.blacklist.loader.ArrowRig;
import com.blacklist.loader.BaccaratRig;
import com.blacklist.loader.BlackjackForceRig;
import com.blacklist.loader.BlackjackRig;
import com.blacklist.loader.ChestLoot;
import com.blacklist.loader.EvenOddRig;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.FiftyFiftyRig;
import com.blacklist.loader.FishingRig;
import com.blacklist.loader.FortyFiveTenRig;
import com.blacklist.loader.HigherLowerRig;
import com.blacklist.loader.HomeReplacer;
import com.blacklist.loader.HorseRaceRig;
import com.blacklist.loader.MexicanJackRig;
import com.blacklist.loader.OrderRun;
import com.blacklist.loader.PaperRig;
import com.blacklist.loader.PaySimulation;
import com.blacklist.loader.RouletteRig;
import com.blacklist.loader.SellRun;
import com.blacklist.loader.SpawnerDisguise;
import com.blacklist.loader.features.donut.f;
import com.blacklist.loader.features.donut.h;
import com.blacklist.loader.features.donut.l;
import com.blacklist.loader.features.donut.l0;
import com.blacklist.loader.features.donut.l3;
import com.blacklist.loader.features.donut.l4;
import com.blacklist.loader.features.donut.ld;
import com.blacklist.loader.features.donut.lq;
import com.blacklist.loader.features.donut.lr;
import com.blacklist.loader.features.donut.lx;
import com.blacklist.loader.features.donut.m;
import com.blacklist.loader.features.donut.m5;
import com.blacklist.loader.features.donut.m6;
import com.blacklist.loader.features.donut.mg;
import com.blacklist.loader.features.donut.mm;
import com.blacklist.loader.features.donut.mq;
import com.blacklist.loader.features.donut.mw;
import com.blacklist.loader.features.donut.my;
import com.blacklist.loader.features.donut.p;
import com.blacklist.loader.features.donut.u;

public final class m0
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = m0.j(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object j(Class<?> clazz) {
        if (clazz == SellRun.class) {
            return new l0();
        }
        if (clazz == ChestLoot.class) {
            return new l3();
        }
        if (clazz == PaySimulation.class) {
            return new lq();
        }
        if (clazz == HomeReplacer.class) {
            return new mg();
        }
        if (clazz == OrderRun.class) {
            return new l();
        }
        if (clazz == ArmorGameRig.class) {
            return new mm();
        }
        if (clazz == ArrowRig.class) {
            return new mw();
        }
        if (clazz == BaccaratRig.class) {
            return new my();
        }
        if (clazz == BlackjackRig.class) {
            return new p();
        }
        if (clazz == BlackjackForceRig.class) {
            return new m6();
        }
        if (clazz == EvenOddRig.class) {
            return new l4();
        }
        if (clazz == SpawnerDisguise.class) {
            return new f();
        }
        if (clazz == FiftyFiftyRig.class) {
            return new u();
        }
        if (clazz == FishingRig.class) {
            return new m5();
        }
        if (clazz == FortyFiveTenRig.class) {
            return new ld();
        }
        if (clazz == HigherLowerRig.class) {
            return new lx();
        }
        if (clazz == HorseRaceRig.class) {
            return new h();
        }
        if (clazz == MexicanJackRig.class) {
            return new mq();
        }
        if (clazz == PaperRig.class) {
            return new lr();
        }
        if (clazz == RouletteRig.class) {
            return new m();
        }
        return null;
    }
}

