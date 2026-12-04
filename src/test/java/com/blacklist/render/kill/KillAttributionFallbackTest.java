package com.blacklist.render.kill;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KillAttributionFallbackTest {
    @Test void unknownAttackerNeedsRecentLocalSwingAndDamage() {
        var a = new KillAttribution(); Object player = new Object(), enemy = new Object(), other = new Object();
        a.damage(enemy, null, player, 1); assertFalse(a.death(enemy, 1.1));
        a.clear(); a.attack(enemy, 2); a.damage(enemy, null, player, 2.2); assertTrue(a.death(enemy, 2.3));
        a.clear(); a.attack(enemy, 3); a.damage(enemy, other, player, 3.2); assertFalse(a.death(enemy, 3.3));
        a.clear(); a.attack(enemy, 4); a.damage(enemy, null, player, 5.2); assertFalse(a.death(enemy, 5.3));
    }
}
