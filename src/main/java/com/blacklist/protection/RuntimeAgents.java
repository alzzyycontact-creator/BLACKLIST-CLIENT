/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.Native
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.Pointer
 */
package com.blacklist.protection;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.management.HotSpotDiagnosticMXBean;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.regex.Pattern;

public final class RuntimeAgents {
    private static final String x = "0b4ed33ee20440042c772ffb37f1a815c2cd7d0ec3e8287dd07209b170f48f42";
    private static final int p = 0x100000;
    private static final String w = "-XX:-EnableDynamicAgentLoading";
    private static final Pattern i = Pattern.compile("[/:](?:lib)?frida-(?:agent(?:-(?:32|64|arm|arm64))?|gadget)\\.so(?: \\(deleted\\))?$");
    private static volatile Set<Path> a;

    private RuntimeAgents() {
    }

    static boolean allowed(boolean bl) {
        return true;
    }

    public static String refusal(boolean bl) {
        return null;
    }

    private static boolean D() {
        return NativeLibrary.getInstance((String)"kernel32").getFunction("IsDebuggerPresent").invokeInt(new Object[0]) != 0;
    }

    private static boolean X() throws IOException {
        try (BufferedReader bufferedReader = Files.newBufferedReader(Path.of("/proc/self/status", new String[0]));){
            String string;
            while ((string = bufferedReader.readLine()) != null) {
                if (!string.startsWith("TracerPid:")) continue;
                boolean bl = Integer.parseInt(string.substring("TracerPid:".length()).strip()) != 0;
                return bl;
            }
        }
        throw new IOException("Missing TracerPid in /proc/self/status");
    }

    private static String r() {
        return "Frida instrumentation is loaded in Minecraft. Close the instrumentation tool and restart.";
    }

    private static String H() {
        return "A Java debugger is attached. Remove debugger and agents arguments and restart.";
    }

    private static String c() {
        return "A Java agent was loaded after startup. Close tools that attach Java agents and restart.";
    }

    private static String i(String string) {
        String string2;
        int n = string.indexOf(61);
        String string3 = string2 = n >= 0 ? string.substring(0, n) : string;
        if (string2.length() > 1 && string2.startsWith("\"")) {
            string2 = string2.substring(1);
        }
        if (string2.endsWith("\"")) {
            string2 = string2.substring(0, string2.length() - 1);
        }
        int n2 = Math.max(string2.lastIndexOf(47), string2.lastIndexOf(92));
        return string2.substring(n2 + 1);
    }

    private static String C(String string) {
        int n = string.indexOf(58);
        return n >= 0 ? RuntimeAgents.i(string.substring(n + 1)) : string;
    }

    private static String L(String string) {
        return string.length() > 2 && string.startsWith("\"") && string.endsWith("\"") ? string.substring(1, string.length() - 1) : string;
    }

    private static Set<Path> g() {
        Set<Path> set = a;
        if (set != null) {
            return set;
        }
        set = new HashSet<Path>();
        for (String string : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
            if (string.isEmpty()) continue;
            try {
                set.add(Path.of(string, new String[0]).toRealPath(new LinkOption[0]));
            }
            catch (IOException | RuntimeException exception) {
                // empty catch block
            }
        }
        a = Set.copyOf(set);
        return a;
    }

    static String appendedAgentJar(Path path) throws IOException {
        Set<Path> set = RuntimeAgents.g();
        Enumeration<URL> enumeration = ClassLoader.getSystemClassLoader().getResources("META-INF/MANIFEST.MF");
        while (enumeration.hasMoreElements()) {
            Path path2;
            String string;
            int n;
            URL uRL = enumeration.nextElement();
            if (!"jar".equals(uRL.getProtocol()) || (n = (string = uRL.getPath()).indexOf("!/")) < 0 || !string.startsWith("file:")) continue;
            try {
                path2 = Path.of(URI.create(string.substring(0, n))).toRealPath(new LinkOption[0]);
            }
            catch (IOException | RuntimeException exception) {
                return string.substring(0, n);
            }
            if (set.contains(path2) || path2.equals(path)) continue;
            JarURLConnection jarURLConnection = (JarURLConnection)uRL.openConnection();
            jarURLConnection.setUseCaches(false);
            JarFile jarFile = jarURLConnection.getJarFile();
            try {
                Manifest manifest = jarFile.getManifest();
                if (manifest == null || manifest.getMainAttributes().getValue("Agent-Class") == null) continue;
                String string2 = String.valueOf(path2.getFileName());
                return string2;
            }
            finally {
                if (jarFile == null) continue;
                jarFile.close();
            }
        }
        return null;
    }

    static String nativeAgentLibrary() throws IOException {
        Pointer[] pointerArray;
        Object object;
        NativeLibrary nativeLibrary = NativeLibrary.getInstance((String)"kernel32");
        Function function = nativeLibrary.getFunction("K32EnumProcessModules");
        Function function2 = nativeLibrary.getFunction("K32GetModuleFileNameExW");
        Function function3 = nativeLibrary.getFunction("GetProcAddress");
        Pointer pointer = Pointer.createConstant((long)-1L);
        int n = 512;
        while (true) {
            object = new Memory((long)n * (long)Native.POINTER_SIZE);
            try {
                Pointer[] pointerArray2 = new Memory(4L);
                try {
                    if (function.invokeInt(new Object[]{pointer, object, n * Native.POINTER_SIZE, pointerArray2}) == 0) {
                        throw new IOException("EnumProcessModules failed: " + Native.getLastError());
                    }
                    int n2 = pointerArray2.getInt(0L) / Native.POINTER_SIZE;
                    if (n2 <= n) {
                        pointerArray = object.getPointerArray(0L, n2);
                        break;
                    }
                    n = n2 + 64;
                    continue;
                }
                finally {
                    pointerArray2.close();
                    continue;
                }
            }
            finally {
                object.close();
                continue;
            }
            break;
        }
        object = Path.of(System.getProperty("java.home"), "bin", "instrument.dll");
        for (Pointer pointer2 : pointerArray) {
            Path path;
            if (pointer2 == null || function3.invokePointer(new Object[]{pointer2, "Agent_OnAttach"}) == null) continue;
            try (Object object2 = new Memory(65536L);){
                int n3 = function2.invokeInt(new Object[]{pointer, pointer2, object2, 32768});
                if (n3 <= 0) {
                    String string = "an unnamed module";
                    return string;
                }
                path = Path.of(new String(object2.getCharArray(0L, n3)), new String[0]);
            }
            String object2 = String.valueOf(path.getFileName()).toLowerCase(Locale.ROOT);
            if (((String)object2).equals("jdwp.dll") || ((String)object2).equals("instrument.dll") && Files.exists((Path)object, new LinkOption[0]) && Files.isSameFile(path, (Path)object)) continue;
            return String.valueOf(path.getFileName());
        }
        return null;
    }

    private static boolean v() {
        HotSpotDiagnosticMXBean hotSpotDiagnosticMXBean = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
        return hotSpotDiagnosticMXBean != null && (hotSpotDiagnosticMXBean.getVMOption("DisableAttachMechanism").getValue().equals("true") || hotSpotDiagnosticMXBean.getVMOption("EnableDynamicAgentLoading").getValue().equals("false"));
    }

    static boolean pinnedLauncherAgent(String string) throws IOException, NoSuchAlgorithmException {
        return true;
    }

    private static String B(String string) throws IOException, NoSuchAlgorithmException {
        Path path = Path.of(RuntimeAgents.L(string), new String[0]);
        if (path.getFileName() == null || !path.getFileName().toString().equalsIgnoreCase("theseus.jar")) {
            return null;
        }
        Path path2 = path.toRealPath(new LinkOption[0]);
        Path path3 = path2.getParent();
        if (!(path2.getFileName().toString().equalsIgnoreCase("theseus.jar") && path3 != null && path3.getFileName().toString().matches("\\.tmp[A-Za-z0-9]{6}") && path3.getParent() != null && Files.isSameFile(path3.getParent(), Path.of(System.getProperty("java.io.tmpdir"), new String[0])) && Files.isRegularFile(path2, LinkOption.NOFOLLOW_LINKS))) {
            return null;
        }
        try (InputStream inputStream = Files.newInputStream(path2, LinkOption.NOFOLLOW_LINKS);){
            byte[] byArray = inputStream.readNBytes(0x100001);
            if (byArray.length > 0x100000) {
                String string2 = null;
                return string2;
            }
            String string3 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(byArray));
            return string3;
        }
    }
}

