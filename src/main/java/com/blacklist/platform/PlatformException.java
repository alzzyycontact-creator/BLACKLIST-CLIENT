/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.platform;

public final class PlatformException
extends RuntimeException {
    private final int o;
    private final String m;

    public PlatformException(int n, String string) {
        super(PlatformException.X(n, string));
        this.o = n;
        this.m = string;
    }

    public int status() {
        return this.o;
    }

    public String code() {
        return this.m;
    }

    private static String X(int n, String string) {
        if (string.equals("TIMEOUT")) {
            return "Blacklist took too long to respond. Try again shortly.";
        }
        if (string.equals("NETWORK")) {
            return "Could not reach Blacklist. Check your connection and try again.";
        }
        if (string.equals("INVALID_RESPONSE")) {
            return "Blacklist returned an invalid response. No changes were applied.";
        }
        return switch (n) {
            case 400 -> "This data is not supported by the platform. Its module manifest or profile schema may need updating.";
            case 401 -> "Your Blacklist session is no longer valid. Re-authenticate from the Blacklist login screen.";
            case 403 -> "You do not have access to this feature.";
            case 404 -> "No item was found. The share code may be invalid or revoked.";
            case 409 -> {
                if (string.equals("REVISION_CONFLICT")) {
                    yield "This cloud item changed. It has been refreshed; review it before trying again.";
                }
                if (string.equals("DISCORD_LIMIT")) {
                    yield "You already have the most configs posted in Discord. Turn one off first, or use Share to just copy the code.";
                }
                yield "The operation conflicts with a server limit or the item's current state.";
            }
            case 413 -> "The config or report is too large.";
            case 429 -> "Too many requests. Try again shortly.";
            case 503 -> "Blacklist authentication is temporarily unavailable.";
            case 507 -> "Blacklist's storage is full. Try again later.";
            default -> "Blacklist's service could not complete the request.";
        };
    }

    public static PlatformException invalid() {
        return new PlatformException(0, "INVALID_RESPONSE");
    }
}

