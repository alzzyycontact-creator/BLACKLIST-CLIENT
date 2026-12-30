package com.blacklist.loader;

import com.blacklist.waypoint.Waypoint;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public interface WaypointMarkers
extends AutoCloseable {
    public void drawWorld(Host var1);

    public void drawLabels(Host var1, DrawContext var2);

    @Override
    default public void close() {
    }

    public static interface Host {
        public List<Waypoint> waypoints();

        public String dimension();

        public boolean beams();

        public boolean tracers();

        public boolean distance();

        public float labelScale();
    }
}

