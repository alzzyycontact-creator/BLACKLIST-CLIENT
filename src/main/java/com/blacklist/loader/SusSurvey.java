package com.blacklist.loader;


public interface SusSurvey
extends ChunkSurvey {

    public static interface Host
    extends ChunkSurvey.Host {
        public int maximumScanY();

        public int minimumScanY();

        public int minimumMatureClusters();

        public int minimumMaturePercent();

        public int sensitivity();

        public boolean amethystLight();

        public boolean kelp();

        public boolean bamboo();

        public boolean berries();

        public boolean vines();

        public boolean dripstone();

        public boolean smartMode();

        public int mergeRadius();

        public boolean centroidMarker();
    }
}

