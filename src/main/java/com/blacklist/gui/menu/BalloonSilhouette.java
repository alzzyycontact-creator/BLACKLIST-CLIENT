package com.blacklist.gui.menu;

/** Filled BL foil contours derived from the project's supplied logo. Used for precise picking. */
public final class BalloonSilhouette {
    private BalloonSilhouette() { }
    private static final double[][] OUTER_B = {{72,161},{278,161},{303,196},{282,226},{259,248},{282,281},{262,322},{214,351},{8,351},{31,324},{96,195}};
    private static final double[][] UPPER_COUNTER = {{158,201},{233,201},{239,209},{226,230},{216,236},{141,236}};
    private static final double[][] LOWER_COUNTER = {{126,271},{205,271},{214,281},{204,299},{195,306},{108,306}};
    private static final double[][] OUTER_L = {{301,161},{399,161},{334,303},{507,303},{461,351},{253,351},{289,313},{299,282},{289,264},{319,196}};

    public static boolean contains(BalloonLetter letter, double u, double v) {
        return containsOriginal(letter, letter.originalX(u), letter.originalY(v));
    }
    public static boolean containsOriginal(BalloonLetter letter, double x, double y) {
        return letter == BalloonLetter.B
                ? inside(OUTER_B,x,y) && !inside(UPPER_COUNTER,x,y) && !inside(LOWER_COUNTER,x,y)
                : inside(OUTER_L,x,y);
    }
    private static boolean inside(double[][] points, double x, double y) {
        boolean result = false;
        for (int i=0,j=points.length-1;i<points.length;j=i++) {
            double[] a=points[i],b=points[j];
            if ((a[1]>y)!=(b[1]>y) && x < (b[0]-a[0])*(y-a[1])/(b[1]-a[1])+a[0]) result=!result;
        }
        return result;
    }
}
