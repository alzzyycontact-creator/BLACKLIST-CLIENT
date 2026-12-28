/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class Setting<T> {
    private final String o;
    private final String B;
    private T z;
    private final T g;
    private Consumer<T> t;
    private BooleanSupplier N = () -> true;
    private String Q;

    public Setting<T> visibleWhen(BooleanSupplier booleanSupplier) {
        this.N = booleanSupplier;
        return this;
    }

    /** Add a context without discarding a setting's existing dependency predicate. */
    public Setting<T> visibleAlsoWhen(BooleanSupplier condition) {
        BooleanSupplier previous=this.N;
        this.N=()->condition.getAsBoolean() && previous.getAsBoolean();
        return this;
    }

    public boolean isVisible() {
        return this.N.getAsBoolean();
    }

    public Setting(String string, String string2, T t) {
        this.o = string;
        this.B = string2;
        this.z = t;
        this.g = t;
    }

    public String getName() {
        return this.o;
    }

    public String getDisplayName() {
        return this.Q != null ? this.Q : this.o;
    }

    public Setting<T> label(String string) {
        this.Q = string;
        return this;
    }

    public String getDescription() {
        return this.B;
    }

    public T getValue() {
        return this.z;
    }

    public void setValue(T t) {
        this.z = t;
        if (this.t != null) {
            this.t.accept(t);
        }
    }

    public T getDefaultValue() {
        return this.g;
    }

    public void reset() {
        this.setValue(this.g);
    }

    public Setting<T> onChange(Consumer<T> consumer) {
        this.t = consumer;
        return this;
    }

    public abstract String getValueAsString();
}

