package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeadwearRemovalTest {
    @Test void flaggedEmeraldAssetIsNotPackagedAndRemainingModelsStayAligned() {
        assertNull(getClass().getResource("/assets/blacklist/models/hats/emerald_valkyrie.bin"));
        assertNull(getClass().getResource("/assets/blacklist-client/models/hats/emerald_valkyrie.bin"));
        assertNull(getClass().getResource("/assets/blacklist-client/models/hats/emerald_valkyrie.png"));
        for (Headwear.Model model : Headwear.Model.values()) {
            assertNotEquals("emerald_valkyrie", model.id);
            assertSame(model, g8.W(model).C);
        }
    }
}
