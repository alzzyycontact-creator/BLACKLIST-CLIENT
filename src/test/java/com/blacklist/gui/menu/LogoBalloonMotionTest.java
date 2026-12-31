package com.blacklist.gui.menu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LogoBalloonMotionTest {
    private static final long SECOND = 1_000_000_000L;
    private static LogoBalloonMotion balloon() {
        var result = new LogoBalloonMotion(); result.layout(640,400); result.update(0,true); return result;
    }
    // A solid location in the B's upper stroke, not one of its transparent counters.
    private static double pickX(LogoBalloonMotion b) { return b.pickX(); }
    private static double pickY(LogoBalloonMotion b) { return b.pickY(); }
    private static void advance(LogoBalloonMotion b, long from, int frames, boolean motion) {
        for(int i=1;i<=frames;i++) b.update(from+i*16_666_667L,motion);
    }
    @Test void silhouetteHasCountersAndDoesNotConsumeBackground() {
        var b=balloon();
        assertTrue(b.contains(pickX(b),pickY(b)));
        assertFalse(b.contains(b.x()-b.width()*.48,b.y()-b.height()*.4));
        assertFalse(BalloonSilhouette.containsOriginal(BalloonLetter.B,190,215));
        assertFalse(BalloonSilhouette.containsOriginal(BalloonLetter.B,155,285));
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
    @Test void lettersHaveSeparateAnchorsHitTestsAndPopLifecycles() {
        var b=balloon();var l=new LogoBalloonMotion(BalloonLetter.L);l.layout(640,400);l.update(0,true);
        assertTrue(b.x()+b.width()/2+10 < l.x()-l.width()/2);
        assertTrue(l.contains(l.pickX(),l.pickY()));
        assertFalse(b.contains(l.pickX(),l.pickY()));
        assertFalse(l.contains(b.pickX(),b.pickY()));
        b.press(b.pickX(),b.pickY(),0);b.release(10_000_000);b.press(b.pickX(),b.pickY(),100_000_000);
        assertEquals(LogoBalloonMotion.State.POPPED,b.state());
        assertEquals(LogoBalloonMotion.State.FLOATING,l.state());
        advance(b,0,150,true);advance(l,0,150,true);
        assertEquals(1,b.generation());assertEquals(0,l.generation());
        l.press(l.pickX(),l.pickY(),3*SECOND);l.release(3*SECOND+10_000_000);
        l.press(l.pickX(),l.pickY(),3*SECOND+100_000_000);
        assertEquals(LogoBalloonMotion.State.POPPED,l.state());
        assertEquals(LogoBalloonMotion.State.FLOATING,b.state());
    }
    @Test void throwingLDoesNotMoveBAndBothResetWithoutDrift() {
        var b=balloon();var l=new LogoBalloonMotion(BalloonLetter.L);l.layout(640,400);l.update(0,true);
        double bx=b.x(),by=b.y();
        l.press(l.pickX(),l.pickY(),0);l.drag(l.pickX()+25,l.pickY()-20,50_000_000);l.release(55_000_000);
        advance(b,0,300,false);advance(l,0,300,false);
        assertEquals(bx,b.x(),.001);assertEquals(by,b.y(),.001);
        assertEquals(l.anchorY(),l.y(),.1);
        b.resetToAnchor();l.resetToAnchor();
        assertEquals(b.anchorY(),b.y());assertEquals(l.anchorY(),l.y());
    }
}
