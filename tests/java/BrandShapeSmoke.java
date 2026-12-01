import com.blacklistclient.BlackListBrandShape;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

/** Standalone AWT regression check; does not compile or launch the Minecraft client. */
public final class BrandShapeSmoke {
    public static void main(String[] args) {
        Area emblem = BlackListBrandShape.emblem();
        Area wordmark = BlackListBrandShape.wordmark();
        check(!emblem.isEmpty() && !wordmark.isEmpty(), "Brand geometry is empty");
        Rectangle2D compact = emblem.getBounds2D();
        Rectangle2D wide = wordmark.getBounds2D();
        check(compact.getWidth() / compact.getHeight() > 1.5, "BL aspect ratio lost");
        check(wide.getWidth() / wide.getHeight() > 3.5, "BLACKLIST wordmark aspect ratio lost");
        for (BlackListBrandShape.Run run : BlackListBrandShape.EMBLEM_RUNS) {
            check(run.width() > 0 && run.height() > 0, "Invalid filled run");
            check(emblem.contains(run.x() + run.width() / 2, run.y() + run.height() / 2),
                  "Filled run missing from the AWT area");
        }
        check(!emblem.contains(-0.89, -0.36), "Transparent margin was filled");
        emblem.reset();
        wordmark.reset();
        check(!BlackListBrandShape.emblem().isEmpty(), "Emblem cache exposed a mutable Area");
        check(!BlackListBrandShape.wordmark().isEmpty(), "Wordmark cache exposed a mutable Area");
        System.out.println("PASS: standalone BL and BLACKLIST AWT shapes");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
