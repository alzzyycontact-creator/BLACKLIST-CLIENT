package com.blacklist.performance;

/** Standalone checks also called by JUnit; compiles without Minecraft or test libraries. */
public final class FarmRenderPolicyChecks {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        checks = 0;
        FarmRenderPolicy p = new FarmRenderPolicy();
        check(!p.active(false), "idle by default");
        check(p.active(true), "Always immediate");
        check(!p.active(false), "Always does not poison Auto");
        p.sample(96, 96, 48);
        check(!p.active(false), "one hot second does not activate");
        p.sample(0, 96, 48);
        p.sample(96, 96, 48);
        check(!p.active(false), "hot seconds must be consecutive");
        p.sample(96, 96, 48);
        check(p.active(false), "two hot seconds activate");
        for (int i = 0; i < 4; i++) {
            p.sample(95, 96, 48);
            check(p.active(false), "retain during cooldown");
        }
        p.sample(95, 96, 48);
        check(!p.active(false), "five calm seconds recover");

        p.reset();
        for (int tick = 0; tick < 100; tick++) {
            p.beginTick();
            int admitted = 0;
            for (int i = 0; i < 1000; i++) {
                if (!p.dropParticle(true, 200)) admitted++;
            }
            check(admitted == 200, "exact per-tick budget");
        }
        check(!p.dropParticle(false, 0), "inactive bypasses exhausted budget");
        p.beginTick();
        check(p.dropParticle(true, 0), "zero budget");
        check(p.dropParticle(true, -5), "negative defensive budget");
        p.reset();
        check(!p.dropParticle(true, 1), "reset clears particles");
        check(p.dropParticle(true, 1), "one is exact");
        p.beginTick();
        check(!p.dropParticle(true, 1), "tick resets particles");

        int piston = FarmRenderPolicy.machineSoundIndex("block.piston.extend");
        int dispenser = FarmRenderPolicy.machineSoundIndex("block.dispenser.dispense");
        check(piston >= 0 && dispenser >= 0 && piston != dispenser, "stable distinct sound buckets");
        for (String path : new String[]{null, "", "entity.generic.explode", "entity.player.hurt",
                "entity.experience_orb.pickup", "block.note_block.harp", "block.piston.extend.custom"}) {
            check(FarmRenderPolicy.machineSoundIndex(path) == -1, "non-machine protected: " + path);
        }
        check(!p.dropSound(-1, true, true, false, 1), "invalid index fails open");
        check(!p.dropSound(Integer.MAX_VALUE, true, true, false, 1), "invalid high index");
        p.reset();
        for (int i = 0; i < 10000; i++) {
            check(!p.dropSound(piston, false, true, false, 3), "idle observes without dropping");
        }
        p.sample(0, 96, 48);
        check(!p.active(false), "one sound-pressure sample not enough");
        for (int i = 0; i < 48; i++) p.dropSound(piston, false, false, true, 3);
        p.sample(0, 96, 48);
        check(p.active(false), "observes original pressure even reduction disabled/near");
        // A protected near sound must not consume a far sound's quota.
        p.beginTick();
        for (int i = 0; i < 100; i++) check(!p.dropSound(piston, true, true, true, 3), "near sound preserved");
        for (int i = 0; i < 3; i++) check(!p.dropSound(piston, true, true, false, 3), "first three retained");
        check(p.dropSound(piston, true, true, false, 3), "fourth suppressed");
        check(!p.dropSound(dispenser, true, true, false, 3), "independent bucket");
        check(!p.dropSound(piston, true, false, false, 3), "toggle bypass");
        p.beginTick();
        check(!p.dropSound(piston, true, true, false, 3), "sound tick reset");
        p.reset();
        check(!p.active(false), "world/module reset clears auto");
        p.sample(0, 96, 48);
        p.sample(0, 96, 48);
        check(!p.active(false), "reset clears observed sounds too");
        for (int count = -1; count <= 1000; count++) {
            check(FarmRenderPolicy.renderedItemCopies(count, false) == count, "disabled stack detail unchanged");
            check(FarmRenderPolicy.renderedItemCopies(count, true) == Math.min(count, 1), "copies clamp only");
        }
        System.out.println("PASS: FarmRenderPolicy " + checks + " checks");
    }
}
