/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.auth;

import com.blacklist.auth.CredentialFailure;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpConnectTimeoutException;
import java.nio.file.FileSystemException;
import java.util.Locale;
import javax.net.ssl.SSLException;

public final class AuthFailurePolicy {
    private AuthFailurePolicy() {
    }

    public static String transportMessage(Exception exception) {
        if (exception instanceof FileSystemException) {
            return "Cannot access local license files; check .config/blacklist-client permissions and retry";
        }
        if (exception instanceof UnknownHostException) {
            return "Auth server address not found (DNS)";
        }
        if (exception instanceof HttpConnectTimeoutException) {
            return "Cannot connect to auth server; check VPN, firewall or network";
        }
        if (exception instanceof SocketTimeoutException) {
            return "Auth server timed out; retry shortly";
        }
        if (exception instanceof SSLException) {
            return "Secure auth connection failed (TLS)";
        }
        return "Cannot reach auth server; check connection";
    }

    public static String identityMessage(Throwable throwable) {
        return AuthFailurePolicy.identityMessage(throwable, System.getProperty("os.name", ""));
    }

    static String identityMessage(Throwable throwable, String string) {
        CredentialFailure.Kind kind = CredentialFailure.kind(throwable);
        if (kind == CredentialFailure.Kind.FILE_ACCESS) {
            return "Cannot open the license files in .config/blacklist-client. Allow access for your OS account and security software, then retry.";
        }
        if (kind == CredentialFailure.Kind.OTHER_ACCOUNT) {
            return "This OS account cannot unlock the saved device key. Rename identity.json in .config/blacklist-client, then activate again.";
        }
        if (kind == CredentialFailure.Kind.DAMAGED) {
            return "The saved device key file is damaged. Rename identity.json in .config/blacklist-client, then activate again.";
        }
        if (kind == CredentialFailure.Kind.STORE_UNAVAILABLE) {
            String string2 = string.toLowerCase(Locale.ROOT);
            if (string2.startsWith("windows")) {
                return "Windows could not protect or unlock the device key. Restart Windows and retry. If it continues, send logs/latest.log.";
            }
            if (string2.contains("mac")) {
                return "macOS Keychain did not open the Blacklist key. Unlock the login keychain and allow Java access, then retry.";
            }
            return "Your desktop keyring did not open the Blacklist key. Unlock it or start a Secret Service keyring, then retry.";
        }
        return "Cannot read the local device identity. Check OS credential storage and file access.";
    }

    public static String httpMessage(int n) {
        return switch (n) {
            case 401, 403 -> "Auth server rejected client credentials";
            case 404 -> "Auth endpoint not found; check server setup";
            case 429 -> "Too many auth requests; retry shortly";
            default -> n >= 500 ? "Auth service unavailable (HTTP " + n + ")" : "Auth request rejected (HTTP " + n + ")";
        };
    }
}

