package com.blacklist.platform;

import java.net.URI;
import java.net.http.HttpRequest;

/** Remote Blacklist authentication is unavailable in the offline-only client. */
public final class PlatformAuth {
    public PlatformAuth(String token, String hwid, String username) {
        throw new PlatformException(401, "UNAUTHENTICATED");
    }
    void apply(HttpRequest.Builder builder) { throw new PlatformException(401, "UNAUTHENTICATED"); }
    void apply(HttpRequest.Builder builder, String method, URI uri, byte[] body) { throw new PlatformException(401, "UNAUTHENTICATED"); }
    @Override public String toString() { return "PlatformAuth[unavailable]"; }
}
