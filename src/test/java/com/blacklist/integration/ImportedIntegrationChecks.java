package com.blacklist.integration;

import com.blacklist.gui.ImportedMenuGeometry;
import com.blacklist.render.fusion.FusionTimeline;
import java.util.List;

/** Dependency-free checks against production geometry and lifecycle policy. No Minecraft stubs. */
public final class ImportedIntegrationChecks {
    private static int assertions;
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        geometry(); timeline();
        System.out.println("PASS: " + assertions + " imported-menu geometry / visual lifecycle assertions");
    }
    private static void geometry() {
        for (int width = 280; width <= 1920; width += 31) for (int height = 120; height <= 1080; height += 29) {
            for (int count : new int[]{1, 5, 8, 12}) {
                var cells = ImportedMenuGeometry.panels(width, height, count);
                check(cells.size() == count, "every category must have a cell, never a second page");
                for (int i = 0; i < cells.size(); i++) {
                    var cell = cells.get(i);
                    inside(cell, width, height);
                    for (int j = 0; j < i; j++) check(!overlap(cell, cells.get(j)), "panels overlap");
                }
            }
            for (int count : new int[]{1, 4, 9, 11, 12}) {
                var home = ImportedMenuGeometry.categoryOrbit(width, height, count);
                check(home.size() == count, "every real category must be reachable from home");
                for (int i = 0; i < home.size(); i++) {
                    inside(home.get(i), width, height);
                    for (int j = 0; j < i; j++) check(!overlap(home.get(i), home.get(j)), "category home overlap");
                }
            }
            List<ImportedMenuGeometry.Cell> cross = ImportedMenuGeometry.cross(width, height);
            check(cross.size() == 4, "cross has four categories");
            for (int i = 0; i < 4; i++) {
                inside(cross.get(i), width, height);
                for (int j = 0; j < i; j++) check(!overlap(cross.get(i), cross.get(j)), "cross tiles overlap");
            }
        }
        check(ImportedMenuGeometry.panels(0, 100, 12).isEmpty(), "zero width");
        check(ImportedMenuGeometry.panels(300, 100, 0).isEmpty(), "zero categories");
        check(ImportedMenuGeometry.cross(0, 20).isEmpty(), "zero cross");
        for (int width = 304; width < 1000; width++) {
            boolean compact = width < 470;
            int brandEnd = compact ? 38 : 94;
            int searchStart = compact ? 44 : 100;
            int searchEnd = searchStart + width - (compact ? 226 : 340);
            int alternateStart = width - 26 - 3 * (compact ? 20 : 24) - (compact ? 44 : 55) - (compact ? 48 : 60);
            check(brandEnd < searchStart && searchEnd < alternateStart, "toolbar overlaps at " + width);
        }
    }
    private static void inside(ImportedMenuGeometry.Cell cell, int width, int height) {
        check(cell.x() >= 0 && cell.y() >= 0 && cell.width() > 0 && cell.height() > 0
                && cell.x() + cell.width() <= width && cell.y() + cell.height() <= height, "out of bounds");
    }
    private static boolean overlap(ImportedMenuGeometry.Cell a, ImportedMenuGeometry.Cell b) {
        return a.x() < b.x() + b.width() && a.x() + a.width() > b.x()
                && a.y() < b.y() + b.height() && a.y() + a.height() > b.y();
    }
    private static void timeline() {
        FusionTimeline history = new FusionTimeline();
        history.tick(0, 64, 0, 0, true, true, true, 96, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "first tick must not manufacture an event");
        history.tick(.3, 64.2, 0, .05, false, true, true, 96, 3);
        check(history.cubes().size() == 1 && history.rings().size() == 1, "movement and takeoff");
        for (int i = 2; i < 10000; i++) {
            history.tick(i * .3, 64, 0, i * .001, i % 2 == 0, true, true, 5000, 3);
            check(history.cubes().size() <= 96 && history.rings().size() <= 8, "unbounded history");
        }
        history.tick(4000, 64, 0, 20, true, true, true, 96, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "teleport clears old events");
        history.tick(4000.3, 64, 0, 20.05, false, true, true, 12, 3);
        check(history.rings().size() == 1, "new session takeoff");
        history.tick(4000.3, 64, 0, 24, false, true, true, 12, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "expired events pruned without movement");
        history.tick(4000.6, 64, 0, 24.05, true, true, true, 12, 3);
        history.tick(4000.9, 64, 0, 24.1, false, false, false, 12, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "individual switches clear history");
        history.tick(4001.2, 64, 0, 1, false, true, true, 12, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "clock rewind clears history");
        history.tick(Double.NaN, 64, 0, 2, true, true, true, 96, 3);
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "invalid positions fail closed");
        history.clear();
        check(history.cubes().isEmpty() && history.rings().isEmpty(), "disable/world clear");
        check(FusionTimeline.snap(-.1, 12) == -12 && FusionTimeline.snap(-12, 12) == -12, "negative grid floor");
        check(FusionTimeline.snap(11.9, 12) == 0 && FusionTimeline.snap(12, 12) == 12, "positive grid floor");
        check(FusionTimeline.fade(0, 1) == 1 && FusionTimeline.fade(1, 1) == 0, "fade endpoints");
        check(FusionTimeline.fade(-1, 1) == 1 && FusionTimeline.fade(10, 1) == 0, "fade clamps");
        check(FusionTimeline.fade(Double.NaN, 1) == 0 && FusionTimeline.fade(1, 0) == 0, "invalid fade");
        boolean immutable = false;
        try { history.cubes().clear(); } catch (UnsupportedOperationException expected) { immutable = true; }
        check(immutable, "render views must not mutate simulation history");
    }
}
