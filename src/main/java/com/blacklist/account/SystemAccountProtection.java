/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.NativeLong
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 *  com.sun.jna.platform.win32.Crypt32Util
 *  com.sun.jna.ptr.PointerByReference
 */
package com.blacklist.account;

import com.blacklist.account.AccountVault;
import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Crypt32Util;
import com.sun.jna.ptr.PointerByReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class SystemAccountProtection
implements AccountVault.Protection {
    private static final byte[] B = "BlacklistClient Microsoft accounts v2".getBytes(StandardCharsets.UTF_8);
    private static final String b = "com.blacklist.microsoft-accounts";

    @Override
    public byte[] protect(byte[] byArray) throws AccountVault.Failure {
        try {
            if (Platform.isWindows()) {
                return SystemAccountProtection.p(1, Crypt32Util.cryptProtectData((byte[])byArray, (byte[])B, (int)1, (String)"Blacklist Minecraft accounts", null));
            }
            String string = UUID.randomUUID().toString();
            if (Platform.isMac()) {
                SystemAccountProtection.T(string, byArray);
            } else if (Platform.isLinux()) {
                SystemAccountProtection.G(string, byArray);
            } else {
                throw new AccountVault.Failure("Automatic account encryption is unavailable on this system.");
            }
            return SystemAccountProtection.p(Platform.isMac() ? 2 : 3, string.getBytes(StandardCharsets.US_ASCII));
        }
        catch (AccountVault.Failure failure) {
            throw failure;
        }
        catch (LinkageError | RuntimeException throwable) {
            throw SystemAccountProtection.r();
        }
    }

    @Override
    public byte[] unprotect(byte[] byArray) throws AccountVault.Failure {
        try {
            if (byArray.length < 2) {
                throw SystemAccountProtection.r();
            }
            byte[] byArray2 = Arrays.copyOfRange(byArray, 1, byArray.length);
            if (byArray[0] == 1 && Platform.isWindows()) {
                return Crypt32Util.cryptUnprotectData((byte[])byArray2, (byte[])B, (int)1, null);
            }
            String string = new String(byArray2, StandardCharsets.US_ASCII);
            if (!UUID.fromString(string).toString().equals(string)) {
                throw SystemAccountProtection.r();
            }
            if (byArray[0] == 2 && Platform.isMac()) {
                return SystemAccountProtection.T(string, null);
            }
            if (byArray[0] == 3 && Platform.isLinux()) {
                return SystemAccountProtection.G(string, null);
            }
            throw new AccountVault.Failure("These saved accounts belong to another system. Add them again on this computer.");
        }
        catch (AccountVault.Failure failure) {
            throw failure;
        }
        catch (LinkageError | RuntimeException throwable) {
            throw SystemAccountProtection.r();
        }
    }

    private static byte[] p(int n, byte[] byArray) {
        byte[] byArray2 = new byte[byArray.length + 1];
        byArray2[0] = (byte)n;
        System.arraycopy(byArray, 0, byArray2, 1, byArray.length);
        return byArray2;
    }

    private static AccountVault.Failure r() {
        return new AccountVault.Failure("System account storage is unavailable or locked. Unlock your system keychain, then retry.");
    }

    private static Pointer n(NativeLibrary nativeLibrary, String string) {
        return nativeLibrary.getGlobalVariableAddress(string).getPointer(0L);
    }

    private static void l(NativeLibrary nativeLibrary, Pointer pointer) {
        if (pointer != null) {
            nativeLibrary.getFunction("CFRelease").invokeVoid(new Object[]{pointer});
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] T(String string2, byte[] byArray) throws AccountVault.Failure {
        byte[] byArray2;
        BiConsumer<String, Pointer> biConsumer;
        Pointer pointer;
        ArrayList<Pointer> arrayList;
        Pointer pointer3;
        NativeLibrary nativeLibrary;
        NativeLibrary nativeLibrary2;
        block9: {
            nativeLibrary2 = NativeLibrary.getInstance((String)"/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation");
            nativeLibrary = NativeLibrary.getInstance((String)"/System/Library/Frameworks/Security.framework/Security");
            pointer3 = nativeLibrary2.getFunction("CFDictionaryCreateMutable").invokePointer(new Object[]{null, new NativeLong(0L), nativeLibrary2.getGlobalVariableAddress("kCFTypeDictionaryKeyCallBacks"), nativeLibrary2.getGlobalVariableAddress("kCFTypeDictionaryValueCallBacks")});
            arrayList = new ArrayList<Pointer>();
            pointer = null;
            biConsumer = (string, pointer2) -> nativeLibrary2.getFunction("CFDictionarySetValue").invokeVoid(new Object[]{pointer3, SystemAccountProtection.n(nativeLibrary, string), pointer2});
            Function<String, Pointer> function = string -> {
                Pointer pointer2d = nativeLibrary2.getFunction("CFStringCreateWithCString").invokePointer(new Object[]{null, string, 0x8000100});
                arrayList.add(pointer2d);
                return pointer2d;
            };
            biConsumer.accept("kSecClass", SystemAccountProtection.n(nativeLibrary, "kSecClassGenericPassword"));
            biConsumer.accept("kSecAttrService", function.apply(b));
            biConsumer.accept("kSecAttrAccount", function.apply(string2));
            biConsumer.accept("kSecUseAuthenticationUI", SystemAccountProtection.n(nativeLibrary, "kSecUseAuthenticationUIFail"));
            if (byArray == null) break block9;
            Pointer pointer4 = nativeLibrary2.getFunction("CFDataCreate").invokePointer(new Object[]{null, byArray, new NativeLong((long)byArray.length)});
            arrayList.add(pointer4);
            biConsumer.accept("kSecValueData", pointer4);
            biConsumer.accept("kSecAttrLabel", function.apply("Blacklist Minecraft accounts"));
            int n = nativeLibrary.getFunction("SecItemAdd").invokeInt(new Object[]{pointer3, null});
            if (n != 0) {
                throw SystemAccountProtection.r();
            }
            byte[] byArray3 = null;
            SystemAccountProtection.l(nativeLibrary2, pointer2d);
            SystemAccountProtection.l(nativeLibrary2, pointer3);
            for (Pointer pointer5 : arrayList) {
                SystemAccountProtection.l(nativeLibrary2, pointer5);
            }
            return byArray3;
        }
        try {
            biConsumer.accept("kSecReturnData", SystemAccountProtection.n(nativeLibrary2, "kCFBooleanTrue"));
            biConsumer.accept("kSecMatchLimit", SystemAccountProtection.n(nativeLibrary, "kSecMatchLimitOne"));
            PointerByReference pointerByReference = new PointerByReference();
            int n = nativeLibrary.getFunction("SecItemCopyMatching").invokeInt(new Object[]{pointer3, pointerByReference});
            pointer2d = pointerByReference.getValue();
            if (n != 0 || pointer2d == null) {
                throw SystemAccountProtection.r();
            }
            long l = ((NativeLong)nativeLibrary2.getFunction("CFDataGetLength").invoke(NativeLong.class, new Object[]{pointer2d})).longValue();
            if (l != 32L) {
                throw SystemAccountProtection.r();
            }
            byArray2 = nativeLibrary2.getFunction("CFDataGetBytePtr").invokePointer(new Object[]{pointer2d}).getByteArray(0L, 32);
        }
        catch (Throwable throwable) {
            SystemAccountProtection.l(nativeLibrary2, pointer2d);
            SystemAccountProtection.l(nativeLibrary2, pointer3);
            for (Pointer pointer6 : arrayList) {
                SystemAccountProtection.l(nativeLibrary2, pointer6);
            }
            throw throwable;
        }
        SystemAccountProtection.l(nativeLibrary2, pointer2d);
        SystemAccountProtection.l(nativeLibrary2, pointer3);
        for (Pointer pointer7 : arrayList) {
            SystemAccountProtection.l(nativeLibrary2, pointer7);
        }
        return byArray2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] G(String string, byte[] byArray) throws AccountVault.Failure {
        byte[] byArray2;
        Object object;
        PointerByReference pointerByReference;
        Pointer pointer;
        Pointer pointer2;
        NativeLibrary nativeLibrary;
        NativeLibrary nativeLibrary2;
        NativeLibrary nativeLibrary3;
        block27: {
            Pointer pointer3;
            block24: {
                byte[] byArray3;
                block25: {
                    nativeLibrary3 = NativeLibrary.getInstance((String)"secret-1");
                    NativeLibrary nativeLibrary4 = NativeLibrary.getInstance((String)"gio-2.0");
                    nativeLibrary2 = NativeLibrary.getInstance((String)"gobject-2.0");
                    nativeLibrary = NativeLibrary.getInstance((String)"glib-2.0");
                    pointer2 = nativeLibrary3.getFunction("secret_schema_new").invokePointer(new Object[]{b, 0, "vault", 0, null});
                    pointer = nativeLibrary4.getFunction("g_cancellable_new").invokePointer(new Object[0]);
                    pointerByReference = new PointerByReference();
                    object = new Object();
                    Pointer[] pointerArray = new Pointer[]{pointer};
                    CompletableFuture.delayedExecutor(30L, TimeUnit.SECONDS).execute(() -> {
                        Object object2 = object;
                        synchronized (object2) {
                            if (pointerArray[0] != null) {
                                nativeLibrary4.getFunction("g_cancellable_cancel").invokeVoid(new Object[]{pointerArray[0]});
                            }
                        }
                    });
                    pointer3 = null;
                    if (byArray == null) break block24;
                    int n = nativeLibrary3.getFunction("secret_password_store_sync").invokeInt(new Object[]{pointer2, "default", "Blacklist Minecraft accounts", Base64.getEncoder().encodeToString(byArray), pointer, pointerByReference, "vault", string, null});
                    if (n == 0 || pointerByReference.getValue() != null) {
                        throw SystemAccountProtection.r();
                    }
                    byArray3 = null;
                    if (pointer3 == null) break block25;
                    nativeLibrary3.getFunction("secret_password_free").invokeVoid(new Object[]{pointer3});
                }
                if (pointerByReference.getValue() != null) {
                    nativeLibrary.getFunction("g_error_free").invokeVoid(new Object[]{pointerByReference.getValue()});
                }
                nativeLibrary3.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer2});
                Object object2 = object;
                synchronized (object2) {
                    Pointer[] pointerArray = new Pointer[]{pointer};
                    pointerArray[0] = null;
                    nativeLibrary2.getFunction("g_object_unref").invokeVoid(new Object[]{pointer});
                }
                return byArray3;
            }
            try {
                byte[] byArray4;
                pointer3 = nativeLibrary3.getFunction("secret_password_lookup_sync").invokePointer(new Object[]{pointer2, pointer, pointerByReference, "vault", string, null});
                if (pointer3 == null || pointerByReference.getValue() != null) {
                    throw SystemAccountProtection.r();
                }
                byte[] byArray5 = new byte[44];
                try {
                    for (int i = 0; i < 44; ++i) {
                        byArray5[i] = pointer3.getByte((long)i);
                        if (byArray5[i] != 0) continue;
                        throw SystemAccountProtection.r();
                    }
                    if (pointer3.getByte(44L) != 0) {
                        throw SystemAccountProtection.r();
                    }
                    byArray4 = Base64.getDecoder().decode(byArray5);
                }
                finally {
                    Arrays.fill(byArray5, (byte)0);
                }
                if (byArray4.length != 32) {
                    Arrays.fill(byArray4, (byte)0);
                    throw SystemAccountProtection.r();
                }
                byArray2 = byArray4;
                if (pointer3 == null) break block27;
            }
            catch (Throwable throwable) {
                if (pointer3 != null) {
                    nativeLibrary3.getFunction("secret_password_free").invokeVoid(new Object[]{pointer3});
                }
                if (pointerByReference.getValue() != null) {
                    nativeLibrary.getFunction("g_error_free").invokeVoid(new Object[]{pointerByReference.getValue()});
                }
                nativeLibrary3.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer2});
                Object object3 = object;
                synchronized (object3) {
                    Pointer[] pointerArray = new Pointer[]{pointer};
                    pointerArray[0] = null;
                    nativeLibrary2.getFunction("g_object_unref").invokeVoid(new Object[]{pointer});
                }
                throw throwable;
            }
            nativeLibrary3.getFunction("secret_password_free").invokeVoid(new Object[]{pointer3});
        }
        if (pointerByReference.getValue() != null) {
            nativeLibrary.getFunction("g_error_free").invokeVoid(new Object[]{pointerByReference.getValue()});
        }
        nativeLibrary3.getFunction("secret_schema_unref").invokeVoid(new Object[]{pointer2});
        Object object4 = object;
        synchronized (object4) {
            Pointer[] pointerArray = new Pointer[]{pointer};
            pointerArray[0] = null;
            nativeLibrary2.getFunction("g_object_unref").invokeVoid(new Object[]{pointer});
        }
        return byArray2;
    }
}

