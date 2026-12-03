/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.platform;

import com.blacklist.auth.DeviceIdentity;
import com.blacklist.platform.PlatformException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;

public final class PlatformAuth {
    private final String e;
    private final String X;
    private final String o;

    public PlatformAuth(String string, String string2, String string3) {
        if (!(string != null && string.matches("[a-fA-F0-9]{64}") && string2 != null && string2.matches("[A-Za-z0-9_-]{8,128}") && string3 != null && string3.matches("[A-Za-z0-9_]{3,16}"))) {
            throw new PlatformException(401, "UNAUTHENTICATED");
        }
        this.e = string;
        this.X = string2;
        this.o = string3;
    }

    void apply(HttpRequest.Builder builder) {
        builder.header("Authorization", "Bearer " + this.e).header("x-blacklist-hwid", this.X).header("x-minecraft-username", this.o);
    }

    void apply(HttpRequest.Builder builder, String string, URI uRI, byte[] byArray) {
        this.apply(builder);
        try {
            String string2 = Long.toString(System.currentTimeMillis() / 1000L);
            String string3 = DeviceIdentity.nonce();
            String string4 = String.join((CharSequence)"\n", "blacklist-api-v1", string.toUpperCase(Locale.ROOT), uRI.getRawPath() + (String)(uRI.getRawQuery() == null ? "" : "?" + uRI.getRawQuery()), DeviceIdentity.hash(this.e), this.X, this.o.toLowerCase(Locale.ROOT), HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byArray)), string2, string3);
            builder.header("x-blacklist-timestamp", string2).header("x-blacklist-nonce", string3).header("x-blacklist-signature", DeviceIdentity.shared().sign(string4));
        }
        catch (IOException | GeneralSecurityException exception) {
            throw new PlatformException(401, "UNAUTHENTICATED");
        }
    }

    public String toString() {
        return "PlatformAuth[redacted]";
    }
}

