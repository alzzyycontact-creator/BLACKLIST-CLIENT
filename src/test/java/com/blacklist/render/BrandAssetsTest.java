package com.blacklist.render;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;

class BrandAssetsTest {
    private byte[] asset(String name) throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/assets/blacklist-client/" + name)) {
            assertNotNull(in, name);
            return in.readAllBytes();
        }
    }

    @Test void allLogosAreReplacedAndRemainTransparent() throws Exception {
        // Prevent accidentally restoring the inherited mark from the recovered client.
        String legacy = "a66cdd40d9389151fdc77379d101cc8a0942432119f2337638e029bd09aee05b";
        for (String path : new String[]{"icon.png", "textures/gui/logo.png", "textures/gui/logo-hd.png"}) {
            byte[] bytes = asset(path);
            assertNotEquals(legacy, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)), path);
            assertNotEquals("dba9bcf8ffe3564ef095fea243818792ff708178afb224705ad4ab1d31ec1dac", HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)), path);
            BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(bytes));
            assertNotNull(image, path);
            assertTrue(image.getColorModel().hasAlpha(), path);
            assertEquals(image.getWidth(), image.getHeight(), path);
        }
        var icons = JsonParser.parseString(new String(asset("textures/gui/hud_sdf.json"), StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonArray("icons");
        for (var icon : icons) assertNotEquals("logo", icon.getAsJsonObject().get("name").getAsString());
    }

    @Test void startupAtlasMatchesCurrentTitleLayout() throws Exception {
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/startup-brand.png")));
        assertEquals(StartupPresentation.ATLAS_WIDTH, image.getWidth());
        assertEquals(StartupPresentation.ATLAS_HEIGHT, image.getHeight());
        int row = StartupPresentation.TITLE.length() * StartupPresentation.ROW_HEIGHT;
        boolean hasInk = false;
        for (int y = row; y < row + StartupPresentation.ROW_HEIGHT && !hasInk; y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) { hasInk = true; break; }
            }
        }
        assertTrue(hasInk, "Final title row must not be empty");
    }
}
