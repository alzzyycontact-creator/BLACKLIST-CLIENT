package com.blacklist.loader;

@FunctionalInterface
public interface AspectTransform
extends AutoCloseable {
    public float factor(float var1);

    @Override
    default public void close() {
    }
}

