package com.blacklist.config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EclipsePreferencesTest {
    @Test void allSkySourcesPersistIncludingLegacyNames() {
        for(String source: new String[]{"World","Shader","Vamp"}) {
            var p=new MenuPreferences();p.skySource=source;
            assertEquals(source,MenuPreferences.load(p.save()).skySource);
        }
    }
    @Test void allSupportedOpeningEffectsPersistIndependently() {
        for(String mode:MenuPreferences.ECLIPSE_OPEN_ANIMATIONS) {
            var p=new MenuPreferences();p.eclipseAnimation=mode;p.clickGuiAnimation="Tilt";
            var q=MenuPreferences.load(p.save());
            assertEquals(mode,q.eclipseAnimation);assertEquals("Tilt",q.clickGuiAnimation);
        }
    }
    @Test void separateControlsSurviveRoundTripWithoutOverwritingClassic() {
        var p=new MenuPreferences();p.clickGuiLayout="Eclipse Menu";p.eclipsePlayerPreview=false;p.eclipseFollowMouse=false;
        p.homeFollowMouse=false;p.homePlatform=false;p.eclipseAnimation="Slide";p.eclipseDuration=410;p.eclipseCloseAnimation="Slice";p.clickGuiCloseAnimation="Implode";p.clickGuiAnimation="Zoom";
        var q=MenuPreferences.load(p.save());
        assertEquals("Slice",q.eclipseCloseAnimation);assertEquals("Implode",q.clickGuiCloseAnimation);
        assertFalse(q.eclipsePlayerPreview);assertFalse(q.eclipseFollowMouse);assertFalse(q.homeFollowMouse);assertFalse(q.homePlatform);
        assertEquals("Slide",q.openingAnimation());assertEquals(410,q.animationDuration());assertEquals("Zoom",q.clickGuiAnimation);
        q.clickGuiLayout="Classic Menu";assertEquals("Zoom",q.openingAnimation());
    }
}
