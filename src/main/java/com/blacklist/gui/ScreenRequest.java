/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

final class ScreenRequest<T> {
    private final Executor b;
    private final BooleanSupplier W;
    private CompletableFuture<T> o;

    ScreenRequest(Executor executor, BooleanSupplier booleanSupplier) {
        this.b = executor;
        this.W = booleanSupplier;
    }

    boolean start(CompletableFuture<T> completableFuture, BiConsumer<T, Throwable> biConsumer) {
        if (this.o != null) {
            completableFuture.cancel(true);
            return false;
        }
        this.o = completableFuture;
        completableFuture.whenComplete((object, throwable) -> this.b.execute(() -> {
            if (this.o != completableFuture) {
                return;
            }
            this.o = null;
            if (this.W.getAsBoolean()) {
                biConsumer.accept((T)object, (Throwable)throwable);
            }
        }));
        return true;
    }

    void cancel() {
        CompletableFuture<T> completableFuture = this.o;
        this.o = null;
        if (completableFuture != null) {
            completableFuture.cancel(true);
        }
    }
}

