package com.blacklist.loader;

import java.util.function.BooleanSupplier;
import net.minecraft.client.network.ClientPlayerEntity;

public interface AppleChoice
extends AutoCloseable {
    public void eat(ClientPlayerEntity var1, BooleanSupplier var2, BooleanSupplier var3);

    public void release();

    @Override
    default public void close() {
        this.release();
    }
}

