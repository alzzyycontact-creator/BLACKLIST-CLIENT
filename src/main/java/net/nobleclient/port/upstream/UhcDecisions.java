package net.nobleclient.port.upstream;

import java.util.WeakHashMap;
import net.nobleclient.upstream.uhc.Action;
import net.nobleclient.upstream.uhc.HeuristicPolicy;
import net.nobleclient.upstream.uhc.Obs;

/** Deterministic decision policy recovered from Noble's tournament UHC engine. */
public final class UhcDecisions {
    private static final WeakHashMap<HeuristicPolicy, Integer> TICKS = new WeakHashMap<>();

    private UhcDecisions() {
    }

    public static Action decide(HeuristicPolicy policy, Obs o) {
        Action a = new Action();
        HeuristicPolicy.Params p = policy.p;
        int tick = TICKS.merge(policy, 1, Integer::sum);
        if (!Double.isFinite(o.dist) || !Double.isFinite(o.hp) || o.hp <= 0.0) {
            a.note = "Waiting";
            return a;
        }

        a.aimSpeed = 1.0;
        a.forward = o.hdist > p.spacing + 0.25 ? 1 : o.hdist < p.spacing - 0.35 ? -1 : 0;
        a.strafe = (tick / 18 & 1) == 0 ? 1 : -1;
        a.sprint = a.forward > 0;
        a.note = "Approaching";

        if (p.useWater && o.waterBuckets > 0 && (o.inLava || o.onFire && !o.fireResist || o.fallDanger)) {
            a.water = true;
            a.note = "Water rescue";
            return a;
        }
        if (o.inWeb && p.breakWebs) {
            a.breakWeb = true;
            a.note = "Clearing web";
            return a;
        }
        if (p.smartEat && o.gapples > 0 && (o.hp < p.eatAnywayAt || o.hp < p.healAt && !o.regen)) {
            a.eat = true;
            a.forward = -1;
            a.sprint = false;
            a.note = "Healing";
            return a;
        }
        if (p.fastHeal && o.fastHeals > 0 && o.hp < p.fastHealAt) {
            a.eatFast = true;
            a.forward = -1;
            a.note = "Fast heal";
            return a;
        }
        if (!o.los) {
            a.note = "Repositioning";
            return a;
        }
        if (p.useShield && o.hasShield && o.shieldReady && (o.arrowComing || o.tgtBow && o.tgtBowCharge > 15)) {
            a.block = true;
            a.sprint = false;
            a.note = "Blocking";
            return a;
        }

        boolean utilityReady = o.utilAgo >= p.utilGap && o.hitsSinceUtil >= p.utilHits;
        if (p.useWeb && o.webReady && o.cobwebs > 0 && utilityReady && o.dist < p.webMaxDist && !o.tgtInWeb) {
            a.web = true;
            a.note = "Web";
            return a;
        }
        if (p.useLava && o.lavaReady && o.lavaBuckets > 0 && utilityReady && o.dist < p.lavaMaxDist && !o.tgtOnFire && !o.tgtInWater && !o.inLava) {
            a.lava = true;
            a.note = "Lava";
            return a;
        }
        if (p.pickupLava && o.lavaToPickUp && o.emptyBuckets > 0) {
            a.pickupLava = true;
            a.note = "Recovering lava";
            return a;
        }
        if (p.useCrossbow && o.hasCrossbow && o.dist > p.crossbowMinDist && o.dist <= 32.0 && o.arrows > 0) {
            a.crossbow = true;
            a.note = "Crossbow";
            return a;
        }
        if (p.useBow && o.hasBow && o.arrows > 0 && o.dist >= p.bowMinDist && o.dist <= 32.0) {
            a.bow = true;
            a.forward = 0;
            a.sprint = false;
            a.note = "Bow";
            return a;
        }

        boolean crit = !o.onGround && o.vy < 0.0 && !o.inWater && !o.inLava;
        a.axe = p.useAxe && o.tgtBlocking && o.hasAxe;
        a.attack = o.dist <= Math.min(3.0, p.critReach)
                && o.aimErr < 18.0
                && o.strNow >= (crit ? p.critAttackAt : p.attackAt)
                && (!p.strictCrit || crit || o.inWater || o.inWeb);
        a.jump = o.onGround && !o.inWater && !o.inLava && !o.inWeb
                && o.hdist < p.critMaxDist && (!p.strictCrit || p.critChance >= 0.5)
                && o.strNow >= 0.75;
        if (a.attack) {
            a.sprint = !crit;
            a.note = a.axe ? "Axe" : crit ? "Critical hit" : "Attack";
        }
        if (p.jumpReset && o.justHit && o.onGround) {
            a.jump = true;
        }
        return a;
    }

    public static boolean secondWeb(HeuristicPolicy policy, Obs o) {
        return policy.p.doubleWeb && o.cobwebs > 1 && o.los
                && o.dist <= policy.p.webMaxDist && !o.tgtInWeb;
    }
}
