/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.FeatureGroup;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FeatureSlot<T extends AutoCloseable>
implements AutoCloseable {
    private final Thread o = Thread.currentThread();
    private final String b;
    private final ExecutorService s;
    private final Supplier<Authorization> A;
    private final Delivery W;
    private final Attachment<T> a;
    private final Consumer<Failure> G;
    private State h = State.INACTIVE;
    private long e;
    private CompletableFuture<FeatureGroup> Y;
    private Future<?> p;
    private FeatureGroup I;
    private T L;

    public FeatureSlot(String string, ExecutorService executorService, Supplier<Authorization> supplier, Delivery delivery, Attachment<T> attachment, Consumer<Failure> consumer) {
        this.b = Objects.requireNonNull(string);
        this.s = Objects.requireNonNull(executorService);
        this.A = Objects.requireNonNull(supplier);
        this.W = Objects.requireNonNull(delivery);
        this.a = Objects.requireNonNull(attachment);
        this.G = Objects.requireNonNull(consumer);
    }

    public void update(boolean bl) {
        this.N();
        if (this.h == State.CLOSED) {
            return;
        }
        Authorization authorization = this.A.get();
        if (!bl || !authorization.allowed() || authorization.generation() != this.e) {
            this.x(State.INACTIVE);
        }
        if (!bl || !authorization.allowed()) {
            return;
        }
        if (this.h == State.INACTIVE) {
            this.e = authorization.generation();
            this.S();
        } else if (this.h == State.FETCHING && this.Y.isDone()) {
            this.x();
        }
    }

    public State state() {
        this.N();
        return this.h;
    }

    public T active() {
        this.N();
        return this.h == State.ACTIVE && this.L() ? (T)this.L : null;
    }

    public void retry() {
        this.N();
        if (this.h == State.FAILED) {
            this.h = State.INACTIVE;
        }
    }

    @Override
    public void close() {
        this.N();
        this.x(State.CLOSED);
    }

    private boolean L() {
        Authorization authorization = this.A.get();
        return authorization.allowed() && authorization.generation() == this.e;
    }

    private void S() {
        CompletableFuture completableFuture = new CompletableFuture();
        long l = this.e;
        try {
            this.p = this.s.submit(() -> this.L(completableFuture, l));
            this.Y = completableFuture;
            this.h = State.FETCHING;
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            this.h = State.FAILED;
            this.G.accept(new Failure(Stage.DELIVERY, rejectedExecutionException));
        }
    }

    private void L(CompletableFuture<FeatureGroup> completableFuture, long l) {
        try {
            FeatureGroup featureGroup = this.W.fetch(this.b, l);
            if (!featureGroup.id().equals(this.b)) {
                featureGroup.close();
                throw new IOException("Delivery returned a different feature group");
            }
            if (!completableFuture.complete(featureGroup)) {
                featureGroup.close();
            }
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            completableFuture.completeExceptionally(interruptedException);
        }
        catch (IOException | LinkageError | RuntimeException throwable) {
            completableFuture.completeExceptionally(throwable);
        }
    }

    private void x() {
        CompletableFuture<FeatureGroup> completableFuture = this.Y;
        this.Y = null;
        this.p = null;
        try {
            this.I = completableFuture.join();
        }
        catch (CancellationException | CompletionException runtimeException) {
            this.h = State.FAILED;
            Throwable throwable = runtimeException instanceof CompletionException ? runtimeException.getCause() : runtimeException;
            this.G.accept(new Failure(Stage.DELIVERY, throwable));
            return;
        }
        try {
            if (this.L()) {
                this.L = Objects.requireNonNull((AutoCloseable)this.a.attach(this.I));
            }
        }
        catch (Exception | LinkageError throwable) {
            this.x(State.FAILED);
            this.G.accept(new Failure(Stage.ATTACH, throwable));
            return;
        }
        if (this.L != null && this.L()) {
            this.h = State.ACTIVE;
        } else {
            this.x(State.INACTIVE);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void x(State state) {
        Object object;
        CompletableFuture<FeatureGroup> completableFuture;
        this.h = state;
        if (this.Y != null) {
            completableFuture = this.Y;
            object = this.p;
            this.Y = null;
            this.p = null;
            if (!completableFuture.cancel(false)) {
                completableFuture.thenAccept(FeatureGroup::close);
            }
            object.cancel(true);
        }
        completableFuture = this.L;
        object = this.I;
        this.L = null;
        this.I = null;
        try {
            if (completableFuture != null) {
                completableFuture.close();
            }
        }
        catch (Exception | LinkageError throwable) {
            this.G.accept(new Failure(Stage.DETACH, throwable));
        }
        finally {
            if (object != null) {
                ((FeatureGroup)object).close();
            }
        }
    }

    private void N() {
        if (Thread.currentThread() != this.o) {
            throw new IllegalStateException("Feature lifecycle must run on the client thread");
        }
    }

    public static enum State {

        INACTIVE,
        FETCHING,
        ACTIVE,
        FAILED,
        CLOSED;

    }

    @FunctionalInterface
    public static interface Delivery {
        public FeatureGroup fetch(String var1, long var2) throws IOException, InterruptedException;
    }

    @FunctionalInterface
    public static interface Attachment<T> {
        public T attach(FeatureGroup var1) throws Exception;
    }

    public record Authorization(long generation, boolean allowed) {
    }

    public record Failure(Stage stage, Throwable cause) {
    }

    public static enum Stage {

        DELIVERY,
        ATTACH,
        DETACH;

    }
}

