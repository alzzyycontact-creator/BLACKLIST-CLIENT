package com.blacklist.render;

import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CillopsMeshTest {
    @Test void allBundledCharactersHaveValidMeshesAndTextures() throws Exception {
        for (CillopsCharacter model : CillopsCharacter.values()) {
            String path = "/assets/blacklist-client/models/player/cillops/" + model.id;
            try (var input = getClass().getResourceAsStream(path + ".b3d.gz")) {
                assertNotNull(input, model.label);
                CillopsMesh mesh = CillopsMesh.read(input);
                assertTrue(mesh.positions.length >= 9, model.label);
                assertTrue(mesh.indices.length >= 3, model.label);
                assertTrue(mesh.height > 0, model.label);
            }
            try (var texture = getClass().getResourceAsStream(path + ".png")) {
                assertNotNull(texture, model.label);
                assertArrayEquals(new byte[]{(byte)137,80,78,71,13,10,26,10}, texture.readNBytes(8), model.label);
            }
        }
    }

    @Test void rejectsMalformedData() {
        assertThrows(java.io.IOException.class, () -> CillopsMesh.read(new ByteArrayInputStream(new byte[]{1,2,3})));
    }
}
