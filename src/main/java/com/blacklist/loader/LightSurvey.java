package com.blacklist.loader;

import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.world.ClientWorld;

public interface LightSurvey
extends AutoCloseable {
    public void reset();

    public void start(ClientWorld var1);

    public void stop();

    public void unload(ClientWorld var1, WorldChunk var2);

    public void tick(Host var1);

    public void draw(Host var1);

    public int litChunks();

    public int trackedChunks();

    @Override
    default public void close() {
        this.stop();
    }

    public static interface Host {
        public int maximumY();

        public int radius();

        public double alpha();

        public int renderLimit();
    }
}

