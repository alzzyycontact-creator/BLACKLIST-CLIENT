import com.blacklistclient.BuilderTraversalLayout;
import java.util.HashSet;

/** Regression coverage for the recovered builder's strip/layer traversal. */
public final class BuilderLayoutSmoke {
   private static void require(boolean ok, String message) {
      if (!ok) throw new AssertionError(message);
   }

   public static void main(String[] args) {
      for (BuilderTraversalLayout.o bounds : new BuilderTraversalLayout.o[]{new BuilderTraversalLayout.o(-3, 2, -6, 5, 8, 2), new BuilderTraversalLayout.o(-3, 2, -6, 1, 8, 8)}) {
         for (int anchorX : new int[]{bounds.minX(), bounds.maxX()}) {
            for (int anchorZ : new int[]{bounds.minZ(), bounds.maxZ()}) {
               for (int thickness : new int[]{1, 2, 3, 4}) {
                  BuilderTraversalLayout layout = new BuilderTraversalLayout(bounds, 3, thickness, anchorX, anchorZ);
                  require(layout.X().equals(bounds), "Public bounds accessor retained");
                  require(layout.r() == 3, "Layer count");
                  require(layout.J(9) == -1 && layout.J(1) == -1, "Outside vertical bounds");
                  var visited = new HashSet<Long>();
                  for (int layer = 0; layer < layout.r(); layer++) {
                     BuilderTraversalLayout.i band = layout.V(layer);
                     require(band.height() >= 1 && band.height() <= 3, "Band height");
                     for (int y = band.bottom(); y <= band.top(); y++) {
                        require(layout.J(y) == layer, "Layer inverse");
                        for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
                           for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                              int stripe = layout.c(x, z, layer);
                              require(stripe >= 0 && stripe < layout.w(), "Stripe index");
                              int[] range = layout.O(stripe, layer);
                              int cross = layout.l() ? z : x;
                              require(cross >= range[0] && cross <= range[1], "Stripe inverse");
                              visited.add(layout.l(x, y, z, layer)); // Columns inside one strip intentionally share a sort key.
                              require(Math.abs(layout.l(stripe, layer)) == 1, "Traversal direction");
                           }
                        }
                     }
                  }
                  long expectedKeys = (long)(layout.l() ? bounds.sizeX() : bounds.sizeZ()) * bounds.sizeY() * layout.w();
                  require(visited.size() == expectedKeys, "Missing row/strip/layer keys");
               }
            }
         }
      }
      require(BuilderTraversalLayout.C("1, -2, 3")[1] == -2, "Coordinate parser");
      require(BuilderTraversalLayout.C("bad") == null, "Invalid coordinates accepted");
      System.out.println("PASS: builder layout compiles and covers both axes, corners, strips and layers");
   }
}
