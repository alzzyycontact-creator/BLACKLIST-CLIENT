package com.blacklist.auth;

import com.blacklist.loader.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LocalFeatureDeliveryTest {
    @Test void fovFactoryLoadsAndTransforms() throws Exception {
        try (FeatureGroup group = LocalFeatureDelivery.fetch("custom-fov", 1)) {
            FovTransform fov = group.createFactory(FovTransform.class);
            assertEquals(110f, fov.transform(70f, 110f));
        }
    }
    @Test void unknownAndClosedGroupsAreRejected() throws Exception {
        assertThrows(java.io.IOException.class, () -> LocalFeatureDelivery.fetch("untrusted", 1));
        FeatureGroup group = LocalFeatureDelivery.fetch("custom-fov", 1);
        group.close();
        assertThrows(java.io.IOException.class, () -> group.createFactory(FovTransform.class));
        assertNull(LocalFeatureDelivery.class.getResource("/blacklist-features/groups/gameplay.bin"));
    }
    @Test void cameraImplementationsLoadFromDeliveredBundles() throws Exception {
        try (FeatureGroup visuals = LocalFeatureDelivery.fetch("visuals", 1);
             FeatureGroup gameplay = LocalFeatureDelivery.fetch("gameplay", 1)) {
            FeatureBundle v = visuals.createFactory(FeatureBundle.class);
            FeatureBundle g = gameplay.createFactory(FeatureBundle.class);
            assertNotNull(v.create(FreelookOrbit.class));
            assertNotNull(g.create(DetachedCamera.class));
        }
    }
}
