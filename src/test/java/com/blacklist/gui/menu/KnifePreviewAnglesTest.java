package com.blacklist.gui.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

final class KnifePreviewAnglesTest {
    @Test
    void newPreviewsCycleThroughThreeDistinctAngles() {
        Set<Float> angles = new HashSet<>();
        for (int i = 0; i < 3; i++) angles.add(KnifePreviewAngles.initial());
        assertEquals(3, angles.size());
    }

    @Test
    void clickAdvancesToAnotherPresentationAngle() {
        float first = KnifePreviewAngles.initial();
        float second = KnifePreviewAngles.next(first);
        assertNotEquals(first, second);
        assertEquals(first, KnifePreviewAngles.next(KnifePreviewAngles.next(second)));
    }
}
