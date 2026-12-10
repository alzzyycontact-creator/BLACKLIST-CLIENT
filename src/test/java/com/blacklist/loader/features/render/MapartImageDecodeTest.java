package com.blacklist.loader.features.render;

import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class MapartImageDecodeTest {
    @Test void decodesPngWithArgbPixels() throws IOException {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(1, 0, 0x80402010);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, "png", bytes));
        m.w result = m.g(bytes.toByteArray());
        assertEquals(2, result.V());
        assertEquals(2, result.H());
        assertEquals(0x80402010, result.n()[1]);
    }

    @Test void rejectsInvalidAndOversizedInput() {
        assertThrows(IOException.class, () -> m.g(new byte[]{1, 2, 3}));
        assertThrows(IOException.class, () -> m.g(new byte[32 * 1024 * 1024 + 1]));
    }
}
