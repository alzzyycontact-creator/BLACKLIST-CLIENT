/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.ChunkSurvey;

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

