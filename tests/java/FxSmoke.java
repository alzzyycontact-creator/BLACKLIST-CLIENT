import com.blacklistclient.fx;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Exercise the repaired, Minecraft-independent traversal class with real javac. */
public final class FxSmoke {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void traverse(fx.o box, int startX, int startZ, int expectedDirection) {
        fx traversal = new fx(box, 3, 3, startX, startZ);
        require(traversal.X().equals(box), "public X() must remain the bounds accessor");
        require(traversal.l() == box.rowsAlongX(), "long-axis orientation");
        require(traversal.l(0, 0) == expectedDirection, "nearest endpoint determines first direction");
        require(traversal.l(1, 0) == -expectedDirection, "alternate rows reverse direction");
        require(traversal.r() == (box.sizeY() + 2) / 3, "layer count");
        int crossMin = box.rowsAlongX() ? box.minZ() : box.minX();
        int crossMax = box.rowsAlongX() ? box.maxZ() : box.maxX();
        for (int layer = 0; layer < traversal.r(); layer++) {
            fx.i band = traversal.V(layer);
            require(band.height() >= 1 && band.height() <= 3, "clipped layer height");
            require(band.contains(band.top()) && band.contains(band.bottom()), "inclusive layer bounds");
            for (int y = band.bottom(); y <= band.top(); y++) {
                require(traversal.J(y) == layer, "layer lookup round trip");
            }
            Set<Integer> covered = new HashSet<>();
            for (int row = 0; row < traversal.w(); row++) {
                int[] range = traversal.O(row, layer);
                require(range[0] <= range[1], "normalized row bounds");
                for (int coordinate = range[0]; coordinate <= range[1]; coordinate++) {
                    require(coordinate >= crossMin && coordinate <= crossMax, "clipped row");
                    require(covered.add(coordinate), "row partitions do not overlap");
                    int x = box.rowsAlongX() ? startX : coordinate;
                    int z = box.rowsAlongX() ? coordinate : startZ;
                    require(traversal.c(x, z, layer) == row, "row lookup round trip");
                }
            }
            require(covered.size() == crossMax - crossMin + 1, "rows cover entire cross-axis");
        }
        // The key is a GROUP priority: all cross-axis coordinates in one row
        // band intentionally share it. Distinct (row, along-axis, y) groups
        // must not collide; individual blocks in a width-three band may tie.
        Set<Long> indices = new HashSet<>();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    int layer = traversal.J(y);
                    indices.add(traversal.l(x, y, z, layer));
                    int row = traversal.c(x, z, layer);
                    int representative = traversal.b(row, layer);
                    long bandKey = box.rowsAlongX()
                        ? traversal.l(x, y, representative, layer)
                        : traversal.l(representative, y, z, layer);
                    require(traversal.l(x, y, z, layer) == bandKey, "one priority per cross-axis band");
                }
            }
        }
        int alongSize = box.rowsAlongX() ? box.sizeX() : box.sizeZ();
        require(indices.size() == (long) traversal.w() * alongSize * box.sizeY(),
                "distinct row/along-axis/y groups have unique priorities");
        int minAlong = box.rowsAlongX() ? box.minX() : box.minZ();
        int maxAlong = box.rowsAlongX() ? box.maxX() : box.maxZ();
        for (int row = 0; row < traversal.w(); row++) {
            int cross = traversal.b(row, 0);
            int from = traversal.l(row, 0) > 0 ? minAlong : maxAlong;
            int to = traversal.l(row, 0) > 0 ? maxAlong : minAlong;
            long first = box.rowsAlongX() ? traversal.l(from, box.maxY(), cross, 0) : traversal.l(cross, box.maxY(), from, 0);
            long last = box.rowsAlongX() ? traversal.l(to, box.maxY(), cross, 0) : traversal.l(cross, box.maxY(), to, 0);
            require(first <= last, "key increases in actual travel direction");
        }
    }

    public static void main(String[] args) {
        fx.o xLong = new fx.o(-4, -2, -3, 4, 4, 1);
        fx.o zLong = new fx.o(-3, -2, -4, 1, 4, 4);
        traverse(xLong, -4, -3, 1);
        traverse(xLong, 4, 1, -1);
        traverse(zLong, -3, -4, 1);
        traverse(zLong, 1, 4, -1);
        traverse(new fx.o(0, 0, 0, 0, 0, 0), 0, 0, 1);
        fx clamped = new fx(xLong, 0, -1, -4, -3);
        require(clamped.K() == 1 && clamped.i() == 1, "nonpositive sizes clamp to one");
        require(clamped.J(xLong.minY() - 1) == -1 && clamped.J(xLong.maxY() + 1) == -1, "outside bounds");
        require(new fx(xLong, 3, 3, -4, -3).S(0, 0), "full three-by-three band");
        require(!new fx(xLong, 3, 3, -4, -3).S(1, 0), "partial edge band");
        require(fx.o.of(new int[]{4, 4, 1}, new int[]{-4, -2, -3}).equals(xLong), "normalize opposite corners");
        require(xLong.contains(-4, -2, -3) && !xLong.contains(5, 0, 0), "bounds containment");
        require(Arrays.equals(fx.C("-1, 2, 3"), new int[]{-1, 2, 3}), "parse coordinates");
        require(fx.C(null) == null && fx.C("1 2") == null && fx.C("a 2 3") == null, "invalid coordinates");
        require(fx.A(-1, 2, 3).equals("-1 2 3"), "format coordinates");
        System.out.println("PASS: fx traversal, both axes and endpoints, layers, unique ordering keys and parsing");
    }
}
