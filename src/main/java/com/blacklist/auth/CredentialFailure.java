/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.LastErrorException
 */
package com.blacklist.auth;

import com.sun.jna.LastErrorException;
import java.io.IOException;
import java.nio.file.FileSystemException;

final class CredentialFailure
extends IOException {
    private final Kind m;
    private final String U;

    CredentialFailure(Kind kind, String string, String string2, Throwable throwable) {
        super(string, throwable);
        this.m = kind;
        this.U = string2 == null ? "" : string2;
    }

    CredentialFailure(Kind kind, String string) {
        this(kind, string, "", null);
    }

    static Kind kind(Throwable throwable) {
        int n = 0;
        for (Throwable throwable2 = throwable; throwable2 != null && n++ < 16; throwable2 = throwable2.getCause()) {
            if (throwable2 instanceof CredentialFailure) {
                CredentialFailure credentialFailure = (CredentialFailure)throwable2;
                return credentialFailure.m;
            }
            if (!(throwable2 instanceof FileSystemException)) continue;
            return Kind.FILE_ACCESS;
        }
        return Kind.UNKNOWN;
    }

    static String detail(Throwable throwable) {
        int n = 0;
        for (Throwable throwable2 = throwable; throwable2 != null && n++ < 16; throwable2 = throwable2.getCause()) {
            if (throwable2 instanceof CredentialFailure) {
                CredentialFailure credentialFailure = (CredentialFailure)throwable2;
                return credentialFailure.U;
            }
            if (!(throwable2 instanceof FileSystemException)) continue;
            FileSystemException fileSystemException = (FileSystemException)throwable2;
            String string = fileSystemException.getFile() == null ? "" : fileSystemException.getFile();
            String string2 = string.substring(Math.max(string.lastIndexOf(47), string.lastIndexOf(92)) + 1);
            return fileSystemException.getClass().getSimpleName() + (String)(string2.isEmpty() ? "" : " on " + string2);
        }
        return throwable == null ? "" : throwable.getClass().getSimpleName();
    }

    static String nativeDetail(Throwable throwable) {
        if (throwable instanceof RuntimeException && throwable instanceof LastErrorException) {
            LastErrorException lastErrorException = (LastErrorException)throwable;
            return "OS error " + lastErrorException.getErrorCode();
        }
        return throwable.getClass().getSimpleName();
    }

    static enum Kind {

        FILE_ACCESS,
        OTHER_ACCOUNT,
        STORE_UNAVAILABLE,
        DAMAGED,
        UNKNOWN;

    }
}

