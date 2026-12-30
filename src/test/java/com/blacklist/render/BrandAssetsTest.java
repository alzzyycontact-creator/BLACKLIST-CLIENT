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

    @Test void croppedGuiMarkIsExactlyTheSuppliedLogoNotParticles() throws Exception {
        BufferedImage original = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/logo-hd.png")));
        BufferedImage mark = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/brand-mark.png")));
        assertEquals(506,mark.getWidth()); assertEquals(196,mark.getHeight());
        int ink=0;
        for (int y=0;y<196;y++) for (int x=0;x<506;x++) {
            assertEquals(original.getRGB(x+3,y+158),mark.getRGB(x,y));
            if ((mark.getRGB(x,y)>>>24)>128) ink++;
        }
        assertTrue(ink>25000,"A substantial complete logo, not a few dots");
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

    @Test void letterMasksReconstructSuppliedLogo() throws Exception {
        BufferedImage logo = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/logo-hd.png")));
        BufferedImage b = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/startup-b.png")));
        BufferedImage l = ImageIO.read(new java.io.ByteArrayInputStream(asset("textures/gui/startup-l.png")));
        assertEquals(512, logo.getWidth());
        for (int y = 0; y < 512; y++) for (int x = 0; x < 512; x++) {
            int original = logo.getRGB(x, y), bp = b.getRGB(x, y), lp = l.getRGB(x, y);
            assertFalse((bp >>> 24) != 0 && (lp >>> 24) != 0, "Masks overlap");
            if ((original >>> 24) != 0) assertEquals(original, (bp >>> 24) != 0 ? bp : lp);
            else assertEquals(0, (bp | lp) >>> 24);
        }
    }

    @Test void convergesBeforeTitleAndRetainsLoadingUntilReady() {
        StartupTransition transition = new StartupTransition();
        transition.begin(0);
        assertEquals(1.0, transition.letterOffset(0, true), 0.001);
        assertEquals(0.0, transition.letterOffset(900_000_000L, true), 0.001);
        assertEquals(0, transition.characters(1_000_000_000L, true));
        assertFalse(transition.finished(30_000_000_000L, true));
        transition.resourcesReady(30_000_000_000L);
        assertTrue(transition.finished(31_000_000_000L, true));
    }
}
