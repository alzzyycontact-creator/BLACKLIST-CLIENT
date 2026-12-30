package com.blacklist.loader;


public interface SpawnerSurvey
extends ChunkSurvey {

    public static interface Host
    extends ChunkSurvey.Host {
        public boolean trialSpawners();

        public boolean spawnerBoxes();

        public boolean spawnerLabels();

        public boolean rangeRings();

        public boolean spawnerTracers();
    }
}

