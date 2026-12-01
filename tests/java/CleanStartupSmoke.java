package com.blacklistclient;

/** Execute the original timeline, retaining its original completion semantics. */
public final class CleanStartupSmoke {
    public static void main(String[] args) {
        StartupTimeline timeline = new StartupTimeline();
        long start = 1_000_000_000L;
        if (timeline.j()) throw new AssertionError("premature completion");
        timeline.n(start);
        if (timeline.c(start, true) != 0) throw new AssertionError("initial title");
        long revealed = start + (750 + 16 * 75L) * 1_000_000L;
        if (timeline.c(revealed, true) != 16) throw new AssertionError("full title");
        timeline.a(revealed);
        if (!timeline.j()) throw new AssertionError("completion state");
        if (timeline.q$asboolean(revealed, true)) throw new AssertionError("fade must finish first");
        long finished = start + (StartupTimeline.M + StartupTimeline.H + StartupTimeline.G + 1L) * 1_000_000L;
        if (!timeline.q$asboolean(finished, true)) throw new AssertionError("fade never finished");
        if (timeline.c(start, false) != 16) throw new AssertionError("reduced motion title");
        if (!timeline.q$asboolean(revealed, false)) throw new AssertionError("reduced motion completion");
        System.out.println("PASS: original startup timeline, full 16-character title and both motion modes");
    }
}
