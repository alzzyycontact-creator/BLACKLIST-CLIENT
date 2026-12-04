package com.blacklist.auth;

import com.blacklist.platform.PlatformAuth;
import com.blacklist.platform.PlatformException;

/** Local-only client: no license, credential store or remote account login. */
public final class AuthManager {
    private AuthManager() {}
    public static boolean isAuthenticated() { return true; }
    public static PlatformAuth platformAuth() { throw new PlatformException(401, "UNAUTHENTICATED"); }
}
