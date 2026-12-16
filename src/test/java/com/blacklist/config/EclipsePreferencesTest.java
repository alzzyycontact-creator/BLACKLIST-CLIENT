package com.blacklist.config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EclipsePreferencesTest {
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
