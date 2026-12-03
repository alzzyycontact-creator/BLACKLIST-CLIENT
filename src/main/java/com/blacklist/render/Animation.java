/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.util.Objects;
import java.util.function.LongSupplier;

public final class Animation {
    private final LongSupplier X;
    private double d;
    private double f;
    private long n;
    private double c = 1.0;
    private Ease j = Ease.CUBIC_OUT;

    public Animation(double d) {
        this(d, System::nanoTime);
    }

    public Animation(double d, LongSupplier longSupplier) {
        this.X = Objects.requireNonNull(longSupplier);
        this.d = this.f = d;
        this.n = longSupplier.getAsLong();
    }

    public void reset(double d) {
        this.d = this.f = d;
        this.n = this.X.getAsLong();
    }

    public double value() {
        return this.d + (this.f - this.d) * this.j.apply((double)(this.X.getAsLong() - this.n) / this.c);
    }

    public void enter(int n) {
        if (this.value() >= 1.0) {
            this.reset(0.0);
        }
        this.to(1.0, n, Ease.CUBIC_OUT);
    }

    public double to(double d, int n) {
        return this.to(d, n, Ease.CUBIC_OUT);
    }

    public double to(double d, int n, Ease ease) {
        if (this.f != d) {
            this.d = this.value();
            this.f = d;
            this.n = this.X.getAsLong();
            this.c = (double)Math.max(1, n) * 1000000.0;
            this.j = ease;
        }
        return this.value();
    }

    public static enum Ease {

        LINEAR,
        QUAD_IN,
        QUAD_OUT,
        QUAD_IN_OUT,
        CUBIC_IN,
        CUBIC_OUT,
        CUBIC_IN_OUT,
        EXPO_OUT,
        SINE_OUT,
        BACK_OUT;

        public double apply(double d) {
            double d2 = Math.clamp(d, 0.0, 1.0);
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> d2;
                case 1 -> d2 * d2;
                case 2 -> 1.0 - (1.0 - d2) * (1.0 - d2);
                case 3 -> {
                    if (d2 < 0.5) {
                        yield 2.0 * d2 * d2;
                    }
                    yield 1.0 - Math.pow(-2.0 * d2 + 2.0, 2.0) / 2.0;
                }
                case 4 -> d2 * d2 * d2;
                case 5 -> 1.0 - Math.pow(1.0 - d2, 3.0);
                case 6 -> {
                    if (d2 < 0.5) {
                        yield 4.0 * d2 * d2 * d2;
                    }
                    yield 1.0 - Math.pow(-2.0 * d2 + 2.0, 3.0) / 2.0;
                }
                case 7 -> {
                    if (d2 == 1.0) {
                        yield 1.0;
                    }
                    yield 1.0 - Math.pow(2.0, -10.0 * d2);
                }
                case 8 -> Math.sin(d2 * Math.PI / 2.0);
                case 9 -> 1.0 + 2.70158 * Math.pow(d2 - 1.0, 3.0) + 1.70158 * Math.pow(d2 - 1.0, 2.0);
            };
        }

    }
}

