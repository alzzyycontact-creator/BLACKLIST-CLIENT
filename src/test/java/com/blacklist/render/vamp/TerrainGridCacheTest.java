package com.blacklist.render.vamp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerrainGridCacheTest {
    @Test void adjacentColumnsUseHighestFiniteValue() {
        var cache = new TerrainGridCache();
        var h = cache.get(this, 0, 0, 0, 2, 1, (x,y,z) -> x == 0 ? Double.NaN : z + 3, false);
        assertEquals(4, h[1][1]);
    }
    @Test void emptyColumnsRemainEmpty() {
        assertTrue(Double.isNaN(new TerrainGridCache().get(this,0,0,0,2,1,(x,y,z)->Double.NaN,false)[1][1]));
    }
    @Test void repeatedFramesDoNotRequeryWorld() {
        var cache = new TerrainGridCache();
        for (int i = 0; i < 10; i++) cache.get(this,0,0,0,50,1+i*10_000_000L,(x,y,z)->2,false);
        assertEquals(2500, cache.queries());
        assertEquals(1, cache.rebuilds());
    }
    @Test void terrainChangesAppearWithinOneHundredMilliseconds() {
        var cache = new TerrainGridCache();
        cache.get(this,0,0,0,2,1,(x,y,z)->2,false);
        assertEquals(7, cache.get(this,0,0,0,2,100_000_001L,(x,y,z)->7,false)[1][1]);
    }
    @Test void worldMovementRadiusAndClockInvalidate() {
        var c = new TerrainGridCache();
        c.get(this,0,0,0,2,100,(x,y,z)->1,false);
        c.get(this,1,0,0,2,101,(x,y,z)->1,false);
        c.get(this,1,1,0,2,102,(x,y,z)->1,false);
        c.get(this,1,1,1,2,103,(x,y,z)->1,false);
        c.get(this,1,1,1,3,104,(x,y,z)->1,false);
        c.get(new Object(),1,1,1,3,105,(x,y,z)->1,false);
        c.get(this,1,1,1,3,10,(x,y,z)->1,false);
        assertEquals(7,c.rebuilds());
        c.clear(); c.get(this,1,1,1,3,11,(x,y,z)->1,false);
        assertEquals(8,c.rebuilds());
    }
    @Test void cachedAndUncachedGeometryAreIdentical() {
        var cached = new TerrainGridCache(); var direct = new TerrainGridCache();
        TerrainGridCache.HeightReader reader = (x,y,z)-> (x+z)%3 == 0 ? Double.NaN : x*.2+z;
        var a=cached.get(this,-3,8,-5,26,1,reader,false);
        var b=direct.get(this,-3,8,-5,26,1,reader,true);
        for(int i=1;i<26;i++) for(int j=1;j<26;j++) assertEquals(a[i][j],b[i][j]);
    }
    @Test void invalidSizesAreRejected() {
        assertThrows(IllegalArgumentException.class,()->new TerrainGridCache().get(this,0,0,0,51,0,(x,y,z)->0,false));
    }
    @Test void constellationCapExitsWholeScan() throws Exception {
        var source=java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/blacklist/render/vamp/ConstellationModule.java"));
        assertTrue(source.contains("break scan;"));
        assertTrue(source.contains("detailLimit(160)"));
    }
}
