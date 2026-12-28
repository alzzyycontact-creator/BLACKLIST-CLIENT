package com.blacklist.gui.menu;

/** Fit both cosmetics and body into the actual extracted skin rectangle, not just its height. */
public final class PreviewBounds {
    private PreviewBounds() { }
    public static float scale(int width,int height,double totalHeight,double cosmeticHalfSpan,double companionSpan) {
        double span=Math.max(.65,Math.max(cosmeticHalfSpan,companionSpan));
        return (float)Math.max(1,Math.min(height/Math.max(3.0,totalHeight),width/(2*span+.45))*.91);
    }
}
