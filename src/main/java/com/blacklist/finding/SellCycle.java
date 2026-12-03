/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.finding;

import java.util.random.RandomGenerator;

public final class SellCycle {
    private State z = State.IDLE;
    private int b;
    private int K = 1;

    public State state() {
        return this.z;
    }

    public int elapsed() {
        return this.b;
    }

    public boolean ready() {
        return this.b >= this.K;
    }

    public boolean openTimedOut() {
        return this.b >= this.K + 20;
    }

    public void tick() {
        if (this.b < Integer.MAX_VALUE) {
            ++this.b;
        }
    }

    public void enter(State state, int n) {
        this.z = state;
        this.K = Math.max(0, n);
        this.b = 0;
    }

    public void reset() {
        this.enter(State.IDLE, 1);
    }

    public static int rangeDelay(int n, int n2, boolean bl, RandomGenerator randomGenerator) {
        int n3 = Math.min(n, n2);
        int n4 = Math.max(n, n2);
        return Math.max(0, bl ? randomGenerator.nextInt(n3, n4 + 1) + randomGenerator.nextInt(-2, 3) : n3);
    }

    public static int fixedDelay(int n, boolean bl, RandomGenerator randomGenerator) {
        return Math.max(0, n + (bl ? randomGenerator.nextInt(-1, 2) : 0));
    }

    public static boolean acknowledged(int n, int n2, long l, long l2) {
        return n != n2 && l != l2;
    }

    public static boolean matchesTitle(String string, String string2) {
        return string != null && string2 != null && string.trim().equalsIgnoreCase(string2.trim());
    }

    public static boolean confirmation(String string) {
        return "lime_stained_glass_pane".equals(string) || "green_stained_glass_pane".equals(string);
    }

    public static boolean sellContents(String string) {
        boolean bl;
        if (string != null) {
            switch (string) {
                case "air": 
                case "lime_stained_glass_pane": 
                case "green_stained_glass_pane": 
                case "red_stained_glass_pane": 
                case "black_stained_glass_pane": 
                case "gray_stained_glass_pane": {
                    bl = false;
                    break;
                }
                default: {
                    bl = true;
                    break;
                }
            }
        } else {
            bl = false;
        }
        return bl;
    }

    public static enum State {

        IDLE,
        SEND_COMMAND,
        WAIT_MENU_OPEN,
        FILLING_ITEMS,
        POST_FILL_WAIT,
        CLICK_SELL,
        POST_SELL_WAIT,
        CLOSE_MENU,
        COOLDOWN,
        REOPEN_MENU;

    }

    public static final class HomeReplacement {
        private long d;
        private int Y;

        public void begin(int n, long l) {
            if (n < 1 || n > 5) {
                throw new IllegalArgumentException("Home slot");
            }
            this.Y = n;
            this.d = l;
        }

        public int poll(long l) {
            if (this.Y == 0 || l - this.d < 1000000000L) {
                return 0;
            }
            int n = this.Y;
            this.cancel();
            return n;
        }

        public void cancel() {
            this.Y = 0;
            this.d = 0L;
        }

        public boolean pending() {
            return this.Y != 0;
        }
    }
}

