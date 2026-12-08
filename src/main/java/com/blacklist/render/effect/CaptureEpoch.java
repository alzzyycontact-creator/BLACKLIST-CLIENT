/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.effect;

public final class CaptureEpoch {
    private long f;
    private long R;
    private long d;
    private long x = -1L;
    private long w = -1L;
    private long r = -1L;
    private long c = -1L;

    public void beginFrame() {
        ++this.f;
        this.d = 0L;
        this.R = 0L;
    }

    public void colorChanged() {
        ++this.R;
    }

    public void depthChanged() {
        ++this.d;
    }

    public boolean colorValid() {
        return this.x == this.f && this.r == this.R;
    }

    public boolean depthValid() {
        return this.w == this.f && this.c == this.d;
    }

    public void capturedColor() {
        this.x = this.f;
        this.r = this.R;
    }

    public void capturedDepth() {
        this.w = this.f;
        this.c = this.d;
    }

    public void invalidate() {
        this.w = -1L;
        this.x = -1L;
    }
}

