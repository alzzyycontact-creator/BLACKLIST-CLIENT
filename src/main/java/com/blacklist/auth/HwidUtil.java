/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.NativeLong
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 */
package com.blacklist.auth;

import com.blacklist.auth.DeviceIdentity;
import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public final class HwidUtil {
    static final String CONFIG_DIRECTORY = HwidUtil.class.getResource("/blacklist-loader-test-accounts.marker") == null ? "blacklist-client" : "blacklist-loader-staging";
    static final Path SHARED_DIR = Path.of(System.getProperty("user.home"), ".config", CONFIG_DIRECTORY);
    private static String I;

    private HwidUtil() {
    }

    public static synchronized String getHwid() {
        block6: {
            if (I == null) {
                try {
                    if (Platform.isWindows()) {
                        I = HwidUtil.P("smbios", HwidUtil.Q());
                        break block6;
                    }
                    if (Platform.isLinux()) {
                        I = HwidUtil.linuxHwid(Path.of("/etc/machine-id", new String[0]), Path.of("/sys/class/net", new String[0]), HwidUtil::v);
                        break block6;
                    }
                    if (Platform.isMac()) {
                        I = HwidUtil.P("macos-platform-uuid", HwidUtil.macPlatformUuid(HwidUtil.w()));
                        break block6;
                    }
                    throw new IOException("Unsupported hardware identity platform");
                }
                catch (IOException | LinkageError | RuntimeException throwable) {
                    throw new IllegalStateException("Cannot read machine hardware identity; check system access and retry", throwable);
                }
            }
        }
        return I;
    }

    private static String P(String string, String string2) {
        return "hw2_" + DeviceIdentity.hash("blacklist-hardware-v2\n" + string + "\n" + string2);
    }

    private static String Q() throws IOException {
        Function function = NativeLibrary.getInstance((String)"kernel32").getFunction("GetSystemFirmwareTable", 63);
        int n = function.invokeInt(new Object[]{1381190978, 0, null, 0});
        if (n < 8 || n > 0x100000) {
            throw new IOException("Invalid SMBIOS table size");
        }
        try (Memory memory = new Memory((long)n);){
            int n2 = function.invokeInt(new Object[]{1381190978, 0, memory, n});
            if (n2 != n) {
                throw new IOException("SMBIOS table read failed");
            }
            String string = HwidUtil.smbiosUuid(memory.getByteArray(0L, n2));
            return string;
        }
    }

    static String smbiosUuid(byte[] byArray) throws IOException {
        if (byArray.length < 8) {
            throw new IOException("Missing SMBIOS header");
        }
        int n = ByteBuffer.wrap(byArray, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
        if (n < 4 || n != byArray.length - 8) {
            throw new IOException("Invalid SMBIOS data length");
        }
        int n2 = byArray.length;
        int n3 = 8;
        while (n3 + 4 <= n2) {
            int n4 = Byte.toUnsignedInt(byArray[n3]);
            int n5 = Byte.toUnsignedInt(byArray[n3 + 1]);
            if (n5 < 4 || n5 > n2 - n3) {
                throw new IOException("Invalid SMBIOS structure");
            }
            if (n4 == 1) {
                if (n5 < 24) {
                    throw new IOException("Missing SMBIOS system UUID");
                }
                String string = HexFormat.of().formatHex(byArray, n3 + 8, n3 + 24);
                if (string.equals("0".repeat(32)) || string.equals("f".repeat(32))) {
                    throw new IOException("Unavailable SMBIOS system UUID");
                }
                return string;
            }
            if (n4 == 127) break;
            int n6 = n3 + n5;
            while (n6 + 1 < n2 && (byArray[n6] != 0 || byArray[n6 + 1] != 0)) {
                ++n6;
            }
            if (n6 + 1 >= n2) {
                throw new IOException("Unterminated SMBIOS structure");
            }
            n3 = n6 + 2;
        }
        throw new IOException("Missing SMBIOS system UUID");
    }

    /*
     * Loose catch block
     */
    private static String w() throws IOException {
        String string;
        Memory memory = null;
        Pointer pointer = null;
        Pointer pointer2 = null;
        int n = 0;
        NativeLibrary nativeLibrary = null;
        NativeLibrary nativeLibrary2 = null;
        try {
        block16: {
            nativeLibrary2 = NativeLibrary.getInstance((String)"/System/Library/Frameworks/IOKit.framework/IOKit");
            nativeLibrary = NativeLibrary.getInstance((String)"/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation");
            Pointer pointer3 = nativeLibrary2.getFunction("IOServiceMatching").invokePointer(new Object[]{"IOPlatformExpertDevice"});
            if (pointer3 == null) {
                throw new IOException("IOKit platform matching failed");
            }
            n = nativeLibrary2.getFunction("IOServiceGetMatchingService").invokeInt(new Object[]{0, pointer3});
            if (n == 0) {
                throw new IOException("IOKit platform device is unavailable");
            }
            pointer2 = null;
            pointer = null;
            pointer2 = nativeLibrary.getFunction("CFStringCreateWithCString").invokePointer(new Object[]{null, "IOPlatformUUID", 0x8000100});
            if (pointer2 == null) {
                throw new IOException("Platform UUID key allocation failed");
            }
            pointer = nativeLibrary2.getFunction("IORegistryEntryCreateCFProperty").invokePointer(new Object[]{n, pointer2, null, 0});
            if (pointer == null) {
                throw new IOException("IOPlatformUUID is unavailable");
            }
            Object object = nativeLibrary.getFunction("CFGetTypeID").invoke(NativeLong.class, new Object[]{pointer});
            if (!object.equals(nativeLibrary.getFunction("CFStringGetTypeID").invoke(NativeLong.class, new Object[0]))) {
                throw new IOException("IOPlatformUUID is not a string");
            }
            memory = new Memory(64L);
            memory.clear();
            int n2 = nativeLibrary.getFunction("CFStringGetCString").invokeInt(new Object[]{pointer, memory, new NativeLong(64L), 0x8000100});
            if ((n2 & 0xFF) == 0) {
                throw new IOException("IOPlatformUUID read failed");
            }
            string = memory.getString(0L, "US-ASCII");
            memory.close();
            if (pointer == null) break block16;
            nativeLibrary.getFunction("CFRelease").invokeVoid(new Object[]{pointer});
        }
        if (pointer2 != null) {
            nativeLibrary.getFunction("CFRelease").invokeVoid(new Object[]{pointer2});
        }
        nativeLibrary2.getFunction("IOObjectRelease").invokeInt(new Object[]{n});
        return string;
        } catch (Throwable throwable) {
                try {
                    try {
                        memory.close();
                    }
                    catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                    throw throwable;
                }
                catch (Throwable throwable3) {
                    if (pointer != null) {
                        nativeLibrary.getFunction("CFRelease").invokeVoid(new Object[]{pointer});
                    }
                    if (pointer2 != null) {
                        nativeLibrary.getFunction("CFRelease").invokeVoid(new Object[]{pointer2});
                    }
                    nativeLibrary2.getFunction("IOObjectRelease").invokeInt(new Object[]{n});
                    throw throwable3;
                }
            }
    }

    static String macPlatformUuid(String string) throws IOException {
        String string2 = string.trim().toLowerCase(Locale.ROOT);
        if (!string2.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}")) {
            throw new IOException("Invalid macOS platform UUID");
        }
        String string3 = string2.replace("-", "");
        if (string3.equals("0".repeat(32)) || string3.equals("f".repeat(32))) {
            throw new IOException("Unavailable macOS platform UUID");
        }
        return string3;
    }

    static String linuxHwid(Path path, Path path2, UnaryOperator<String> unaryOperator) throws IOException {
        String string = HwidUtil.k(path).toLowerCase(Locale.ROOT);
        if (!string.matches("[a-f0-9]{32}") || string.equals("0".repeat(32))) {
            throw new IOException("Invalid Linux machine ID");
        }
        TreeSet<String> treeSet = new TreeSet<String>();
        TreeSet<String> treeSet2 = new TreeSet<String>();
        int n = 0;
        int n2 = 0;
        Throwable throwable = null;
        try (Stream<Path> stream = Files.list(path2);){
            for (Path path3 : stream.toList()) {
                String string2;
                if (!Files.isDirectory(path3.resolve("device"), new LinkOption[0])) continue;
                ++n;
                if (HwidUtil.k(path3.resolve("addr_assign_type")).equals("0")) {
                    string2 = HwidUtil.k(path3.resolve("address")).toLowerCase(Locale.ROOT);
                    if (!HwidUtil.L(string2)) continue;
                    treeSet.add(string2);
                    continue;
                }
                ++n2;
                try {
                    string2 = Objects.requireNonNullElse((String)unaryOperator.apply(path3.getFileName().toString()), "").toLowerCase(Locale.ROOT);
                    if (!HwidUtil.L(string2)) continue;
                    treeSet2.add(string2);
                }
                catch (LinkageError | RuntimeException throwable2) {
                    if (throwable != null) continue;
                    throwable = throwable2;
                }
            }
        }
        if (treeSet.isEmpty()) {
            treeSet = treeSet2;
        }
        if (treeSet.isEmpty()) {
            throw new IOException("No permanent physical network identity available (physical adapters " + n + ", changed or random " + n2 + ")", throwable);
        }
        return HwidUtil.P("linux-machine-nic", string + "\n" + String.join((CharSequence)"\n", treeSet));
    }

    private static boolean L(String string) {
        if (!string.matches("[a-f0-9]{2}(:[a-f0-9]{2}){5}") || string.equals("00:00:00:00:00:00")) {
            return false;
        }
        return (Integer.parseInt(string.substring(0, 2), 16) & 3) == 0;
    }

    /*
     * Exception decompiling
     */
    private static String v(String var0) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Started 2 blocks at once
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.getStartingBlocks(Op04StructuredStatement.java:412)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:487)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static String k(Path path) throws IOException {
        try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
            byte[] byArray = inputStream.readNBytes(257);
            if (byArray.length > 256) {
                throw new IOException("Oversize machine identifier");
            }
            String string = new String(byArray, StandardCharsets.US_ASCII).trim();
            return string;
        }
    }
}

