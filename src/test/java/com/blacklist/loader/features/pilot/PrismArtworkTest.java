package com.blacklist.loader.features.pilot;

import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class PrismArtworkTest {
    private byte[] mesh() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(1347572557);
            out.writeByte(1);
            out.write(new byte[]{0, 0, 32, 0, 0, 32});
        }
        return bytes.toByteArray();
    }

    private byte[] image(int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(1, 1, 0xffff0000);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, "png", bytes));
        return bytes.toByteArray();
    }

    @Test void composesValidArtwork() throws IOException {
        int[] pixels = new d().compose(new ByteArrayInputStream(mesh()), new ByteArrayInputStream(image(32, 32)));
        assertEquals(1024, pixels.length);
        assertEquals(0xffff0000, pixels[33]);
    }

    @Test void rejectsUnexpectedDimensionsAndInvalidData() throws IOException {
        d artwork = new d();
        assertThrows(IOException.class, () -> artwork.compose(new ByteArrayInputStream(mesh()), new ByteArrayInputStream(image(33, 32))));
        assertThrows(IOException.class, () -> artwork.compose(new ByteArrayInputStream(mesh()), new ByteArrayInputStream(new byte[]{1, 2, 3})));
        assertThrows(IOException.class, () -> artwork.compose(new ByteArrayInputStream(mesh()), new ByteArrayInputStream(new byte[8193])));
    }
}
