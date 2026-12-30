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

public final class DonutFeatureBundle
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = DonutFeatureBundle.j(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object j(Class<?> clazz) {
        if (clazz == SellRun.class) {
            return new SellRunRuntime();
        }
        if (clazz == ChestLoot.class) {
            return new ChestLootRuntime();
        }
        if (clazz == PaySimulation.class) {
            return new PaySimulationRuntime();
        }
        if (clazz == HomeReplacer.class) {
            return new HomeReplacerRuntime();
        }
        if (clazz == OrderRun.class) {
            return new l();
        }
        if (clazz == ArmorGameRig.class) {
            return new ArmorGameRigRuntime();
        }
        if (clazz == ArrowRig.class) {
            return new ArrowRigRuntime();
        }
        if (clazz == BaccaratRig.class) {
            return new BaccaratRigRuntime();
        }
        if (clazz == BlackjackRig.class) {
            return new p();
        }
        if (clazz == BlackjackForceRig.class) {
            return new BlackjackForceRigRuntime();
        }
        if (clazz == EvenOddRig.class) {
            return new EvenOddRigRuntime();
        }
        if (clazz == SpawnerDisguise.class) {
            return new f();
        }
        if (clazz == FiftyFiftyRig.class) {
            return new u();
        }
        if (clazz == FishingRig.class) {
            return new FishingRigRuntime();
        }
        if (clazz == FortyFiveTenRig.class) {
            return new FortyFiveTenRigRuntime();
        }
        if (clazz == HigherLowerRig.class) {
            return new HigherLowerRigRuntime();
        }
        if (clazz == HorseRaceRig.class) {
            return new h();
        }
        if (clazz == MexicanJackRig.class) {
            return new MexicanJackRigRuntime();
        }
        if (clazz == PaperRig.class) {
            return new PaperRigRuntime();
        }
        if (clazz == RouletteRig.class) {
            return new m();
        }
        return null;
    }
}

