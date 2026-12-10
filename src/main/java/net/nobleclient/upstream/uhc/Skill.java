/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.IllegalArgumentException;
import java.lang.Object;
import java.lang.String;
import java.util.Locale;
import net.nobleclient.upstream.uhc.HeuristicPolicy;
import net.nobleclient.upstream.uhc.HumanAim;

public enum Skill {
    NOOB,
    AVERAGE,
    GOOD,
    PRO,
    UNBEATABLE,
    CLASSIC;

    public static final Skill[] CYCLE;

    public static Skill parse(String name) {
        try {
            return Skill.valueOf(name.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e) {
            return PRO;
        }
    }

    public Skill next() {
        for (int i = 0; i < CYCLE.length; ++i) {
            if (CYCLE[i] != this) continue;
            return CYCLE[(i + 1) % CYCLE.length];
        }
        return PRO;
    }

    public String label() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public HeuristicPolicy.Params params() {
        HeuristicPolicy.Params p = new HeuristicPolicy.Params();
        switch (this.ordinal()) {
            case 0: {
                p.attackAt = 0.55;
                p.critChance = 0.0;
                p.critReset = false;
                p.cooldownSpacing = false;
                p.closeAimBoost = false;
                p.critPredict = false;
                p.strafeSwitch = 0.02;
                p.healAt = 6.0;
                p.smartEat = false;
                break;
            }
            case 1: {
                p.attackAt = 0.9;
                p.critChance = 0.3;
                p.critReset = false;
                p.cooldownSpacing = false;
                p.critPredict = false;
                p.healAt = 8.0;
                p.useBow = true;
                p.bowMinDist = 12.0;
                p.useWater = true;
                p.useShield = true;
                p.useAxe = true;
                break;
            }
            case 2: {
                p.critChance = 0.6;
                p.strictCrit = true;
                p.critWindowEnd = 0.75;
                p.useBow = true;
                p.useWater = true;
                p.useLava = true;
                p.pickupLava = true;
                p.useShield = true;
                p.useAxe = true;
                p.fastHeal = true;
                p.breakWebs = true;
                p.useDrain = true;
                p.useCrossbow = true;
                p.jumpReset = true;
                p.eatPunish = true;
                p.finishHp = 6.0;
                p.wTapTicks = 1.0;
                p.stallTicks = 160.0;
                break;
            }
            case 3: {
                Skill.proParams(p);
                break;
            }
            case 4: {
                Skill.proParams(p);
                break;
            }
        }
        return p;
    }

    private static void proParams(HeuristicPolicy.Params p) {
        p.critChance = 0.7;
        p.strictCrit = true;
        p.critMaxDist = 4.0;
        p.critReach = 3.0;
        p.critWindowEnd = 0.75;
        p.healAt = 12.0;
        p.fastHealAt = 9.0;
        p.useBow = true;
        p.useWater = true;
        p.useLava = true;
        p.pickupLava = true;
        p.useWeb = true;
        p.doubleWeb = true;
        p.doubleWebAlways = true;
        p.lavaTap = true;
        p.waterEat = true;
        p.pushHazard = true;
        p.shieldArrows = true;
        p.webRush = true;
        p.eatPunish = true;
        p.finishHp = 6.0;
        p.wTapTicks = 2.0;
        p.useDrain = true;
        p.useCrossbow = true;
        p.jumpReset = true;
        p.stallTicks = 120.0;
        p.useShield = true;
        p.useAxe = true;
        p.fastHeal = true;
        p.breakWebs = true;
    }

    public void configureAim(HumanAim aim) {
        switch (this.ordinal()) {
            case 0: {
                Skill.set(aim, 4, 0.25, 25.0, 8.0, 0.5, 0.3);
                break;
            }
            case 1: {
                Skill.set(aim, 3, 0.33, 32.0, 11.0, 0.3, 0.6);
                break;
            }
            case 3: {
                Skill.set(aim, 1, 0.5, 50.0, 18.0, 0.12, 0.95);
                break;
            }
            case 4: {
                Skill.set(aim, 0, 0.75, 90.0, 40.0, 0.04, 1.0);
                break;
            }
            default: {
                Skill.set(aim, 2, 0.42, 42.0, 14.0, 0.18, 0.85);
            }
        }
    }

    private static void set(HumanAim aim, int reaction, double gain, double maxSpeed, double accel, double jitter, double pursuit) {
        aim.reaction = reaction;
        aim.gain = gain;
        aim.maxSpeed = maxSpeed;
        aim.accel = accel;
        aim.jitter = jitter;
        aim.pursuit = pursuit;
    }

    static {
        CYCLE = new Skill[]{NOOB, AVERAGE, GOOD, PRO, UNBEATABLE};
    }
}
