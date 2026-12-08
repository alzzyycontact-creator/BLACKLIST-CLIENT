package com.blacklist.loader.features.donut;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DonutServerTrustTest {
    @Test void onlyDonutHostsAreAccepted() {
        assertTrue(lf.trustedDonutServer("donutsmp.net"));
        assertTrue(lf.trustedDonutServer("PLAY.DONUTSMP.NET:25565"));
        assertFalse(lf.trustedDonutServer("donutsmp.net.attacker.test"));
        assertFalse(lf.trustedDonutServer("fakedonutsmp.net"));
        assertFalse(lf.trustedDonutServer(null));
    }
}
