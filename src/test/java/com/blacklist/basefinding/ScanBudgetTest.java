package com.blacklist.basefinding;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ScanBudgetTest {
    @BeforeEach void reset() { ScanBudget.beginTick(); }
    @Test void startsLazilyAndExpiresAtBoundary() {
        assertFalse(ScanBudget.exhaustedAt(100));
        assertFalse(ScanBudget.exhaustedAt(3_000_099));
        assertTrue(ScanBudget.exhaustedAt(3_000_100));
    }
    @Test void nextTickRevivesExhaustedScanner() {
        assertFalse(ScanBudget.exhaustedAt(0));
        assertTrue(ScanBudget.exhaustedAt(4_000_000));
        ScanBudget.beginTick();
        assertFalse(ScanBudget.exhaustedAt(100_000_000));
    }
    @Test void laterModulesReceiveTheirOwnShare() {
        ScanBudget.beginModule(4);
        assertFalse(ScanBudget.exhaustedAt(0));
        assertTrue(ScanBudget.exhaustedAt(750_000));
        ScanBudget.beginModule(4);
        assertFalse(ScanBudget.exhaustedAt(100_000_000));
        assertFalse(ScanBudget.exhaustedAt(100_749_999));
        assertTrue(ScanBudget.exhaustedAt(100_750_000));
    }
    @Test void aggregateSharesDoNotExceedThreeMilliseconds() {
        long now = 0;
        for (int i = 0; i < 29; i++) {
            ScanBudget.beginModule(29);
            assertFalse(ScanBudget.exhaustedAt(now));
            now += ScanBudget.TICK_NANOS / 29;
            assertTrue(ScanBudget.exhaustedAt(now));
        }
        assertTrue(now <= ScanBudget.TICK_NANOS);
    }
    @Test void invalidCountsStillAllowOneScanner() {
        for (int n : new int[]{0, -1}) {
            ScanBudget.beginModule(n);
            assertFalse(ScanBudget.exhaustedAt(1));
            assertTrue(ScanBudget.exhaustedAt(3_000_001));
        }
    }
    @Test void nanoTimeWraparoundUsesElapsedSubtraction() {
        assertFalse(ScanBudget.exhaustedAt(Long.MAX_VALUE - 1_000_000));
        assertTrue(ScanBudget.exhaustedAt(Long.MIN_VALUE + 2_000_000));
    }
    @Test void beginningNewTickRestoresDefaultAllowance() {
        ScanBudget.beginModule(10);
        ScanBudget.beginTick();
        assertFalse(ScanBudget.exhaustedAt(0));
        assertFalse(ScanBudget.exhaustedAt(2_999_999));
    }
}
