/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.Object;
import java.lang.Override;
import java.util.Random;
import net.nobleclient.port.upstream.UhcDecisions;
import net.nobleclient.upstream.uhc.Action;
import net.nobleclient.upstream.uhc.HumanAim;
import net.nobleclient.upstream.uhc.Obs;
import net.nobleclient.upstream.uhc.Policy;
import net.nobleclient.upstream.uhc.Skill;
import net.nobleclient.upstream.uhc.Style;

public class HeuristicPolicy
implements Policy {
    public final Params p;
    private final Skill skill;
    private final Random rnd = new Random();
    private int strafeDir;
    private boolean critPlan;
    private int bowHold;

    public HeuristicPolicy(Skill skill, Style style) {
        this(skill, HeuristicPolicy.paramsFor(skill, style));
    }

    public HeuristicPolicy(Skill skill, Params p) {
        this.skill = skill;
        this.p = p;
        this.strafeDir = this.rnd.nextBoolean() ? -1 : 1;
    }

    @Override
    public boolean closeAimBoost() {
        return this.p.closeAimBoost;
    }

    public static Params paramsFor(Skill skill, Style style) {
        Params p = skill.params();
        style.apply(p);
        return p;
    }

    @Override
    public void configureAim(HumanAim aim) {
        this.skill.configureAim(aim);
    }

    @Override
    public boolean jumpReset() {
        return this.p.jumpReset;
    }

    @Override
    public Action decide(Obs o) {
        return UhcDecisions.decide(this, o);
    }

    @Override
    public boolean secondWeb(Obs o) {
        return UhcDecisions.secondWeb(this, o);
    }

    public static class Params {
        public double engageDist = 3.4;
        public double attackAt = 0.97;
        public double critAttackAt = 0.92;
        public boolean strictCrit = false;
        public double critChance = 0.7;
        public boolean critReset = true;
        public boolean critPredict = true;
        public double critMaxDist = 5.0;
        public double critReach = 3.0;
        public double critWindowEnd = 0.62;
        public boolean cooldownSpacing = true;
        public boolean closeAimBoost = true;
        public double spacing = 2.4;
        public double retreatUntil = 3.4;
        public double strafeSwitch = 0.05;
        public double sprintJumpDist = 7.0;
        public double stallTicks = 1.0E9;
        public double healAt = 10.0;
        public boolean smartEat = true;
        public boolean fastHeal = false;
        public double fastHealAt = 8.0;
        public boolean useTower = false;
        public double eatAnywayAt = 6.0;
        public boolean useBow = false;
        public double bowMinDist = 9.0;
        public double bowMaxClosing = 0.12;
        public boolean bowPoke = false;
        public boolean useCrossbow = false;
        public double crossbowLoadDist = 18.0;
        public double crossbowFireDist = 14.0;
        public double crossbowMinDist = 4.5;
        public double utilHits = 2.0;
        public double utilGap = 100.0;
        public boolean useLava = false;
        public boolean pickupLava = false;
        public double lavaMaxDist = 4.0;
        public boolean lavaAnytime = false;
        public boolean useWater = false;
        public boolean useWeb = false;
        public double webMaxDist = 3.6;
        public boolean webNeedsLava = true;
        public boolean breakWebs = false;
        public boolean useDrain = false;
        public boolean doubleWeb = false;
        public boolean doubleWebAlways = false;
        public boolean webRush = false;
        public boolean eatPunish = false;
        public boolean lavaTap = false;
        public boolean waterEat = false;
        public boolean pushHazard = false;
        public boolean shieldArrows = false;
        public boolean sTap = false;
        public double finishHp = 0.0;
        public double wTapTicks = 0.0;
        public boolean useShield = false;
        public boolean useAxe = false;
        public boolean jumpReset = false;
    }
}
