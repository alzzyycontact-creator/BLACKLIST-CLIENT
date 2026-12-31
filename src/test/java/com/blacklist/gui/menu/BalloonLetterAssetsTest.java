package com.blacklist.gui.menu;

import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BalloonLetterAssetsTest {
    @Test void bothLettersUseIndependentNeutralFoilAndWhiteReflections() throws Exception {
        for (var letter : BalloonLetter.values()) {
            String base="/assets/blacklist-client/textures/gui/logo-balloon-"+letter.asset();
            try (var foilStream=getClass().getResourceAsStream(base+".png");
                 var lightStream=getClass().getResourceAsStream(base+"-reflection.png")) {
                assertNotNull(foilStream);assertNotNull(lightStream);
                var foil=ImageIO.read(foilStream);var light=ImageIO.read(lightStream);
                assertEquals(letter.textureWidth(),foil.getWidth());
                assertEquals(letter.textureHeight(),foil.getHeight());
                assertEquals(foil.getWidth(),light.getWidth());assertEquals(foil.getHeight(),light.getHeight());
                int opaque=0,reflection=0,min=255,max=0;
                for (int y=0;y<foil.getHeight();y+=3) for (int x=0;x<foil.getWidth();x+=3) {
                    int rgb=foil.getRGB(x,y);
                    if ((rgb>>>24)>200) {
                        int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
                        assertEquals(r,g,"No baked-in theme color");assertEquals(g,b);
                        min=Math.min(min,r);max=Math.max(max,r);opaque++;
                    }
                    int spec=light.getRGB(x,y);
                    if((spec>>>24)>30) {assertEquals(0xFFFFFF,spec&0xFFFFFF);reflection++;}
                }
                assertTrue(opaque>1000);assertTrue(reflection>100);assertTrue(max-min>60,"Foil shading must survive tinting");
            }
        }
    }
}
