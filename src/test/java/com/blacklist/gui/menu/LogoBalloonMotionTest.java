package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LogoBalloonMotionTest {
    private static final long SECOND = 1_000_000_000L;
    private static LogoBalloonMotion balloon() {
        var result = new LogoBalloonMotion(); result.layout(640,400); result.update(0,true); return result;
    }
    // A solid location in the B's upper stroke, not one of its transparent counters.
    private static double pickX(LogoBalloonMotion b) { return b.x() - b.width()*.13; }
    private static double pickY(LogoBalloonMotion b) { return b.y() - b.height()*.30; }
    private static void advance(LogoBalloonMotion b, long from, int frames, boolean motion) {
        for(int i=1;i<=frames;i++) b.update(from+i*16_666_667L,motion);
    }
    @Test void silhouetteHasCountersAndDoesNotConsumeBackground() {
        var b=balloon();
        assertTrue(b.contains(pickX(b),pickY(b)));
        assertFalse(b.contains(b.x()+b.width()*.4,b.y()-b.height()*.3));
        assertFalse(BalloonSilhouette.contains(190/512.0,(215-128)/256.0));
        assertFalse(BalloonSilhouette.contains(155/512.0,(285-128)/256.0));
        assertFalse(b.press(1,1,SECOND));
    }
    @Test void dragThrowsThenReturnsWithoutVerticalDrift() {
        var b=balloon();double x=pickX(b),y=pickY(b);
        assertTrue(b.press(x,y,SECOND));
        assertTrue(b.drag(x+45,y-22,SECOND+50_000_000));
        double releasedX=b.x();
        assertTrue(b.release(SECOND+55_000_000));
        b.update(SECOND+55_000_000,true);
        b.update(SECOND+71_666_667,true);
        assertTrue(b.x()>releasedX,"Release must retain throw velocity");
        advance(b,SECOND+71_666_667,1200,false);
        assertEquals(b.anchorX(),b.x(),.01);
        assertEquals(b.anchorY(),b.y(),.01);
    }
    @Test void doubleClickPopsThenReplacementRisesFromBelow() {
        var b=balloon();double x=pickX(b),y=pickY(b);
        b.press(x,y,0); b.release(40_000_000);
        assertTrue(b.press(x,y,180_000_000));
        assertEquals(LogoBalloonMotion.State.POPPED,b.state());
        assertFalse(b.contains(x,y));
        assertFalse(b.drag(x+100,y+100,200_000_000));
        advance(b,0,34,true);
        assertEquals(LogoBalloonMotion.State.RISING,b.state());
        assertTrue(b.y()>400);
        double below=b.y();advance(b,34*16_666_667L,35,true);
        assertTrue(b.y()<below);
        advance(b,69*16_666_667L,100,true);
        assertEquals(LogoBalloonMotion.State.FLOATING,b.state());
        assertEquals(1,b.generation());
        assertEquals(b.anchorX(),b.x(),.1);
        assertEquals(b.anchorY(),b.y(),4);
    }
    @Test void longHoldDoesNotReplayStaleFlick() {
        var b=balloon();double x=pickX(b),y=pickY(b);
        b.press(x,y,0);b.drag(x+40,y,50_000_000);b.release(SECOND);
        b.update(SECOND,false);double before=b.x();b.update(SECOND+16_666_667,false);
        assertTrue(b.x()<before);
    }
    @Test void dragIsNotCountedAsFirstClickOfDoubleClick() {
        var b=balloon();double x=pickX(b),y=pickY(b);
        b.press(x,y,0);b.drag(x+25,y,40_000_000);b.release(50_000_000);
        assertTrue(b.press(pickX(b),pickY(b),180_000_000));
        assertEquals(LogoBalloonMotion.State.HELD,b.state());
    }
    @Test void resizeCloseAndReopenNeverLeaveAStuckGrab() {
        var b=balloon();b.press(pickX(b),pickY(b),0);b.layout(960,540);
        assertFalse(b.held());assertEquals(b.anchorX(),b.x());assertEquals(b.anchorY(),b.y());
        b.press(pickX(b),pickY(b),SECOND);b.resetToAnchor();
        assertFalse(b.drag(1,1,2*SECOND));assertFalse(b.release(2*SECOND));
        assertEquals(b.anchorY(),b.y());
    }
    @Test void reducedMotionStillPopsAndReplacesWithoutRiseAnimation() {
        var b=balloon();double x=pickX(b),y=pickY(b);
        b.press(x,y,0);b.release(10_000_000);b.press(x,y,100_000_000);
        advance(b,0,70,false);
        assertEquals(LogoBalloonMotion.State.FLOATING,b.state());
        assertEquals(b.anchorY(),b.y(),.01);
    }
    @Test void frameStallAndExtremeDragRemainFiniteAndBounded() {
        var b=balloon();b.press(pickX(b),pickY(b),0);
        b.drag(1e7,-1e7,1);b.release(2);b.update(60*SECOND,true);
        assertTrue(Double.isFinite(b.x())&&Double.isFinite(b.y()));
        assertTrue(b.x()>=0&&b.x()<=640);assertTrue(b.y()>=0&&b.y()<=400);
    }
}
