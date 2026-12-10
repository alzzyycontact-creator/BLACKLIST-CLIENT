/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.streamproof;

import com.blacklist.music.SessionBus;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import java.util.Locale;

final class KWinCaptureExclusion {
    private static final String W = "blacklist_streamproof_" + ProcessHandle.current().pid();
    private static final long P = 1500000000L;
    private static Path O;
    private static boolean loaded;

    private KWinCaptureExclusion() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static synchronized boolean request(String string) {
        if (!KWinCaptureExclusion.D()) {
            return false;
        }
        long l = System.nanoTime() + 1500000000L;
        try (SessionBus sessionBus = SessionBus.open(l);){
            boolean bl;
            Long l2;
            Object object;
            sessionBus.call("org.kde.KWin", "/Scripting", "org.kde.kwin.Scripting", "unloadScript", l, W);
            O = Files.createTempFile("blacklist-streamproof-", ".js", new FileAttribute[0]);
            Files.writeString(O, (CharSequence)KWinCaptureExclusion.source(string), StandardCharsets.UTF_8, new OpenOption[0]);
            List<Object> list = sessionBus.call("org.kde.KWin", "/Scripting", "org.kde.kwin.Scripting", "loadScript", l, O.toString(), W);
            if (list == null || list.size() != 1 || !((object = list.getFirst()) instanceof Long) || (l2 = (Long)object) < 0L) {
                BlacklistLog.info("StreamProof", "KWin did not load the screencast exclusion script; full screen capture stays visible", new Object[0]);
                KWinCaptureExclusion.v();
                boolean bl2 = false;
                return bl2;
            }
            boolean bl3 = bl = sessionBus.call("org.kde.KWin", "/Scripting/Script" + l2, "org.kde.kwin.Script", "run", l, new String[0]) != null || sessionBus.call("org.kde.KWin", "/" + l2, "org.kde.kwin.Script", "run", l, new String[0]) != null;
            if (!bl) {
                BlacklistLog.info("StreamProof", "KWin loaded but did not run the screencast exclusion script", new Object[0]);
                KWinCaptureExclusion.z(sessionBus, l);
                boolean bl4 = false;
                return bl4;
            }
            loaded = true;
            BlacklistLog.info("StreamProof", "KWin screencast exclusion script running ({}); needs Plasma 6.6 or newer to take effect", W);
            boolean bl5 = true;
            return bl5;
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.info("StreamProof", "KWin screencast exclusion unavailable: {}", exception.getMessage());
            KWinCaptureExclusion.v();
            return false;
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            KWinCaptureExclusion.v();
            return false;
        }
    }

    static synchronized void release() {
        long l = System.nanoTime() + 1500000000L;
        try (SessionBus sessionBus = SessionBus.open(l);){
            boolean wasLoaded = loaded;
            KWinCaptureExclusion.z(sessionBus, l);
            if (wasLoaded) BlacklistLog.info("StreamProof", "KWin screencast exclusion script unloaded", new Object[0]);
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.warn("StreamProof", "Could not unload the KWin screencast exclusion script: {}", exception.getMessage());
            KWinCaptureExclusion.v();
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            KWinCaptureExclusion.v();
        }
    }

    private static void z(SessionBus sessionBus, long l) throws IOException, InterruptedException {
        try {
            sessionBus.call("org.kde.KWin", "/Scripting", "org.kde.kwin.Scripting", "unloadScript", l, W);
        }
        finally {
            KWinCaptureExclusion.v();
        }
    }

    private static void v() {
        loaded = false;
        if (O == null) {
            return;
        }
        try {
            Files.deleteIfExists(O);
        }
        catch (IOException iOException) {
            // empty catch block
        }
        O = null;
    }

    private static boolean D() {
        String string = String.valueOf(System.getenv("XDG_CURRENT_DESKTOP")) + ":" + System.getenv("KDE_SESSION_VERSION");
        return string.toUpperCase(Locale.ROOT).contains("KDE") || System.getenv("KDE_FULL_SESSION") != null;
    }

    static String source(String string) {
        String string2 = "\"" + string.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        return "function blacklistHide(w) { if (w && w.caption === " + string2 + ") w.excludeFromCapture = true; }\n(workspace.windowList ? workspace.windowList() : workspace.stackingOrder).forEach(blacklistHide);\nworkspace.windowAdded.connect(blacklistHide);\n";
    }
}

