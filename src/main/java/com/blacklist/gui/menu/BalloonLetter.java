package com.blacklist.gui.menu;

/** Independent foil letter coordinates, cropped from the project's traced BL mark. */
public enum BalloonLetter {
    B("b", 4, 308, 190, 179, 130, 0),
    L("l", 249, 512, 350, 179, 410, 1.8);

    public static final int TOP = 153, BOTTOM = 359;
    private final String asset;
    private final int left, right, pickX, pickY, knotX;
    private final double phaseOffset;

    BalloonLetter(String asset, int left, int right, int pickX, int pickY, int knotX, double phaseOffset) {
        this.asset=asset; this.left=left; this.right=right;
        this.pickX=pickX; this.pickY=pickY; this.knotX=knotX; this.phaseOffset=phaseOffset;
    }
    public String asset() { return asset; }
    public int textureWidth() { return (right-left)*2; }
    public int textureHeight() { return (BOTTOM-TOP)*2; }
    public double originalX(double u) { return left+u*(right-left); }
    public double originalY(double v) { return TOP+v*(BOTTOM-TOP); }
    public double u(double x) { return (x-left)/(right-left); }
    public double v(double y) { return (y-TOP)/(BOTTOM-TOP); }
    public double width(double groupWidth) { return groupWidth*(right-left)/512; }
    public double height(double groupWidth) { return groupWidth*(BOTTOM-TOP)/512; }
    public double anchorOffset(double groupWidth) {
        double otherWidth=groupWidth*(this==B ? 263 : 304)/512;
        return (otherWidth/2+7)*(this==B ? -1 : 1);
    }
    public double pickU() { return u(pickX); }
    public double pickV() { return v(pickY); }
    public double knotU() { return u(knotX); }
    public double phaseOffset() { return phaseOffset; }
}
