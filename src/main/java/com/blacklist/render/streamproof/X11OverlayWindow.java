/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Callback
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.Pointer
 *  org.lwjgl.glfw.GLFW
 *  org.lwjgl.glfw.GLFWNativeX11
 *  org.lwjgl.system.MemoryUtil
 */
package com.blacklist.render.streamproof;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.KWinCaptureExclusion;
import com.blacklist.render.streamproof.OverlayWindow;
import com.sun.jna.Callback;
import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeX11;
import org.lwjgl.system.MemoryUtil;

final class X11OverlayWindow
implements OverlayWindow {
    private static final String I = "BlacklistStreamProofOverlay " + ProcessHandle.current().pid();
    private static final int B = 4;
    private static final int k = 1;
    private static final int f = 0;
    private static final int P = 2;
    private static final long D = 2L;
    private static final long L = 8L;
    private static final long y = 512L;
    private static final long r = 8192L;
    private static final int O = 2;
    private static final int u = 0;
    private static final int Q = 0;
    private static final int K = 0;
    private static final int h = 6;
    private static final int A = 2;
    private static final int F = 1;
    private static final long c = 500000000L;
    private static final long d = 1000000000L;
    private final long W;
    private final long Z;
    private final Thread m;
    private final AtomicReference<Frame> w = new AtomicReference();
    private final AtomicReference<ByteBuffer> C = new AtomicReference();
    private final CountDownLatch o = new CountDownLatch(1);
    private volatile Placement N = new Placement(false, 0, 0, false);
    private volatile boolean e = true;
    private volatile long z = -1L;
    private volatile long v = Long.MAX_VALUE;
    private volatile String t;
    private volatile String b;
    private volatile boolean g;
    private volatile boolean j;
    private volatile String n = "X11";

    private X11OverlayWindow(long l, long l2) {
        this.W = l;
        this.Z = l2;
        this.m = new Thread(this::P, "Blacklist Stream Proof overlay (X11)");
        this.m.setDaemon(true);
    }

    static X11OverlayWindow create(long l) {
        int n = GLFW.glfwGetPlatform();
        if (n != 393220) {
            throw new OverlayWindow.UnsupportedPlatformException(n == 393219 ? "Stream Proof needs XWayland; Minecraft is running as a native Wayland window" : "Stream Proof needs an X11 or XWayland session on Linux");
        }
        long l2 = GLFWNativeX11.glfwGetX11Window((long)l);
        if (l2 == 0L) {
            throw new IllegalStateException("glfwGetX11Window returned no window for the game");
        }
        X11OverlayWindow x11OverlayWindow = new X11OverlayWindow(l, l2);
        x11OverlayWindow.m.start();
        try {
            if (!x11OverlayWindow.o.await(3L, TimeUnit.SECONDS)) {
                x11OverlayWindow.close();
                throw new IllegalStateException("X11 overlay setup timed out");
            }
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            x11OverlayWindow.close();
            throw new IllegalStateException("Interrupted while creating the X11 overlay");
        }
        if (x11OverlayWindow.b != null) {
            String string = x11OverlayWindow.b;
            x11OverlayWindow.close();
            if (x11OverlayWindow.g) {
                throw new OverlayWindow.UnsupportedPlatformException(string);
            }
            throw new IllegalStateException(string);
        }
        return x11OverlayWindow;
    }

    @Override
    public boolean excludedFromDisplayCapture() {
        return false;
    }

    @Override
    public String limitedNotice() {
        return this.j ? "Game and window capture are hidden. KDE was asked to hide full screen capture too; check it in a test recording." : "Game and window capture are hidden; this desktop cannot hide full screen capture.";
    }

    @Override
    public String failure() {
        return this.t;
    }

    @Override
    public long presentedSequence() {
        return this.z;
    }

    @Override
    public String describe() {
        return "Linux " + this.n + (this.j ? ", KWin screencast exclusion requested" : "");
    }

    @Override
    public void place(boolean bl, long l, int n, int n2) {
        boolean bl2;
        this.v = l;
        boolean bl3 = GLFW.glfwGetWindowAttrib((long)this.W, (int)131073) != 0;
        boolean bl4 = GLFW.glfwGetWindowAttrib((long)this.W, (int)131074) != 0;
        Placement placement = new Placement(bl && bl3 && !bl4, n, n2, bl2 = GLFW.glfwGetWindowMonitor((long)this.W) != 0L);
        if (!placement.equals(this.N)) {
            this.N = placement;
            LockSupport.unpark(this.m);
        }
    }

    @Override
    public void submit(long l, int n, int n2, ByteBuffer byteBuffer) {
        int n3 = n * n2 * 4;
        ByteBuffer byteBuffer2 = this.C.getAndSet(null);
        if (byteBuffer2 == null || byteBuffer2.capacity() != n3) {
            byteBuffer2 = ByteBuffer.allocateDirect(n3).order(ByteOrder.nativeOrder());
        }
        MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)byteBuffer), (long)MemoryUtil.memAddress((ByteBuffer)byteBuffer2), (long)n3);
        Frame frame = this.w.getAndSet(new Frame(l, n, n2, byteBuffer2));
        if (frame != null) {
            this.C.compareAndSet(null, frame.pixels());
        }
        LockSupport.unpark(this.m);
    }

    @Override
    public void close() {
        this.e = false;
        LockSupport.unpark(this.m);
        if (this.m.isAlive() && Thread.currentThread() != this.m) {
            try {
                this.m.join(1000L);
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            if (this.m.isAlive()) {
                BlacklistLog.warn("StreamProof", "X11 overlay worker did not stop within 1 s", new Object[0]);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    private void P() {
        block33: {
            Xlib xlib = new Xlib();
            try {
                try {
                    xlib.open(this.Z);
                    this.n = xlib.wayland ? "XWayland" : "X11";
                    xlib.stage = "KWin screencast exclusion";
                    this.j = KWinCaptureExclusion.request(I);
                    BlacklistLog.info("StreamProof", "X11 overlay created on {} (window 0x{}); full screen capture exclusion {}", this.n, Long.toHexString(xlib.overlay), this.j ? "requested from KWin" : "unavailable on this desktop");
                }
                catch (OverlayWindow.UnsupportedPlatformException unsupportedPlatformException) {
                    this.g = true;
                    this.b = unsupportedPlatformException.getMessage();
                    try {
                        if (this.j) {
                            KWinCaptureExclusion.release();
                        }
                    }
                    finally {
                        xlib.close();
                    }
                    return;
                }
                catch (Throwable throwable) {
                    this.b = "X11 overlay setup failed: " + throwable.getMessage();
                    BlacklistLog.error("StreamProof", "X11 overlay setup failed at stage " + xlib.stage, throwable);
                    this.o.countDown();
                    try {
                        if (this.j) {
                            KWinCaptureExclusion.release();
                        }
                    }
                    finally {
                        xlib.close();
                    }
                    return;
                }
                finally {
                    this.o.countDown();
                }
                this.p(xlib);
                break block33;
            }
            catch (Throwable throwable) {
                this.t = throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
                BlacklistLog.error("StreamProof", "X11 overlay presentation stopped at stage " + xlib.stage + "; Stream Proof will fall back to normal drawing", throwable);
                break block33;
            }
            finally {
                try {
                    if (this.j) {
                        KWinCaptureExclusion.release();
                    }
                }
                finally {
                    xlib.close();
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void p(Xlib xlib) {
        boolean bl = false;
        long l = 0L;
        long l2 = System.nanoTime();
        Placement placement = null;
        boolean bl2 = false;
        while (this.e) {
            Placement placement2 = this.N;
            long l3 = System.nanoTime();
            if (l3 - l2 >= 1000000000L) {
                l2 = l3;
                xlib.stage = "compositor check";
                if (!xlib.compositing()) {
                    throw new IllegalStateException("the desktop compositor stopped; the overlay would hide the game");
                }
            }
            if (!placement2.equals(placement)) {
                xlib.stage = "placement";
                if (placement2.fullscreen() != (placement != null && placement.fullscreen())) {
                    xlib.keepComposited(placement2.fullscreen());
                }
                if (placement2.visible() && placement2.width() > 0 && placement2.height() > 0) {
                    xlib.follow(placement2.width(), placement2.height());
                    if (!bl) {
                        xlib.map();
                        bl = true;
                        l = l3;
                    }
                } else if (bl) {
                    xlib.unmap();
                    bl = false;
                }
                placement = placement2;
            } else if (bl) {
                xlib.stage = "follow";
                xlib.follow(placement2.width(), placement2.height());
                if (l3 - l >= 500000000L) {
                    xlib.raise();
                    l = l3;
                }
            }
            Frame frame = this.w.getAndSet(null);
            if (frame == null) {
                xlib.drain();
                LockSupport.parkNanos(bl ? 8000000L : 50000000L);
                continue;
            }
            try {
                if (!bl && !placement2.visible()) {
                    this.z = frame.sequence();
                    continue;
                }
                if (!bl || frame.width() != placement2.width() || frame.height() != placement2.height()) continue;
                xlib.stage = "present";
                if (xlib.put(frame.pixels(), frame.width(), frame.height())) {
                    this.z = frame.sequence();
                    continue;
                }
                if (bl2) continue;
                bl2 = true;
                BlacklistLog.warn("StreamProof", "XPutImage was refused (X error {}); the overlay keeps its previous frame", XlibErrors.last);
            }
            finally {
                this.C.compareAndSet(null, frame.pixels());
            }
        }
    }

    private record Placement(boolean visible, int width, int height, boolean fullscreen) {
    }

    private record Frame(long sequence, int width, int height, ByteBuffer pixels) {
    }

    private static final class Xlib {
        private static final NativeLibrary u = NativeLibrary.getInstance((String)"X11");
        private static ErrorHandler Q;
        private static Pointer P;
        private static volatile Pointer j;
        String stage = "open display";
        Pointer display;
        long root;
        long overlay;
        long colormap;
        long atomBypass;
        long atomCompositor;
        Pointer visual;
        Pointer gc;
        Pointer image;
        Memory pixels;
        int imageWidth;
        int imageHeight;
        int x = Integer.MIN_VALUE;
        int y;
        int width;
        int height;
        boolean wayland;
        private Integer W;
        private long J;

        private Xlib() {
        }

        void open(long l) {
            this.I();
            // Use the JVM's explicit display, rather than libc's cached environment
            // (launchers can update Java's environment independently).
            String displayName = System.getenv("DISPLAY");
            this.display = Xlib.P("XOpenDisplay").invokePointer(new Object[]{displayName});
            if (this.display == null) {
                throw new OverlayWindow.UnsupportedPlatformException("Stream Proof could not reach the X server (is DISPLAY set?)");
            }
            j = this.display;
            int n = Xlib.P("XDefaultScreen").invokeInt(new Object[]{this.display});
            this.root = Xlib.P("XRootWindow").invokeLong(new Object[]{this.display, n});
            this.wayland = System.getenv("WAYLAND_DISPLAY") != null;
            this.stage = "compositor";
            this.atomCompositor = this.y("_NET_WM_CM_S" + n);
            this.atomBypass = this.y("_NET_WM_BYPASS_COMPOSITOR");
            BlacklistLog.info("StreamProof", "X11 display={}, screen={}, root=0x{}, compositor atom={}, owner=0x{}",
                    displayName, n, Long.toHexString(this.root), this.atomCompositor,
                    Long.toHexString(Xlib.P("XGetSelectionOwner").invokeLong(new Object[]{this.display, this.atomCompositor})));
            if (!this.compositing()) {
                throw new OverlayWindow.UnsupportedPlatformException("Stream Proof needs a compositing desktop on Linux; turn on compositing");
            }
            this.stage = "shape extension";
            this.C();
            this.stage = "ARGB visual";
            Memory memory = new Memory(64L);
            memory.clear();
            if (Xlib.P("XMatchVisualInfo").invokeInt(new Object[]{this.display, n, 32, 4, memory}) == 0) {
                throw new OverlayWindow.UnsupportedPlatformException("Stream Proof needs a 32-bit ARGB visual from the X server");
            }
            this.visual = memory.getPointer(0L);
            if (memory.getLong(32L) != 0xFF0000L || memory.getLong(40L) != 65280L || memory.getLong(48L) != 255L) {
                throw new OverlayWindow.UnsupportedPlatformException("The X server's ARGB visual has an unexpected channel order");
            }
            this.stage = "create window";
            this.colormap = Xlib.P("XCreateColormap").invokeLong(new Object[]{this.display, this.root, this.visual, 0});
            Memory memory2 = new Memory(112L);
            memory2.clear();
            memory2.setLong(8L, 0L);
            memory2.setLong(24L, 0L);
            memory2.setInt(88L, 1);
            memory2.setLong(96L, this.colormap);
            this.overlay = Xlib.P("XCreateWindow").invokeLong(new Object[]{this.display, this.root, 0, 0, 1, 1, 0, 32, 1, this.visual, 8714L, memory2});
            if (this.overlay == 0L) {
                throw new IllegalStateException("XCreateWindow returned no window");
            }
            Xlib.P("XStoreName").invokeInt(new Object[]{this.display, this.overlay, I});
            this.stage = "input passthrough";
            XlibErrors.last = 0;
            Function.getFunction((String)"Xext", (String)"XShapeCombineRectangles").invokeVoid(new Object[]{this.display, this.overlay, 2, 0, 0, null, 0, 0, 0});
            this.sync();
            if (XlibErrors.last != 0) {
                throw new IllegalStateException("Clearing the overlay's input shape failed (X error " + XlibErrors.last + ")");
            }
            this.gc = Xlib.P("XCreateGC").invokePointer(new Object[]{this.display, this.overlay, 0L, null});
            if (this.gc == null) {
                throw new IllegalStateException("XCreateGC failed");
            }
            this.J = l;
            this.sync();
        }

        private void C() {
            Memory memory = new Memory(4L);
            Memory memory2 = new Memory(4L);
            if (Function.getFunction((String)"Xext", (String)"XShapeQueryExtension").invokeInt(new Object[]{this.display, memory, memory2}) == 0) {
                throw new OverlayWindow.UnsupportedPlatformException("Stream Proof needs the X Shape extension so clicks pass through");
            }
            Memory memory3 = new Memory(4L);
            Memory memory4 = new Memory(4L);
            Function.getFunction((String)"Xext", (String)"XShapeQueryVersion").invokeInt(new Object[]{this.display, memory3, memory4});
            if (memory3.getInt(0L) < 1 || memory3.getInt(0L) == 1 && memory4.getInt(0L) < 1) {
                throw new OverlayWindow.UnsupportedPlatformException("Stream Proof needs X Shape 1.1 or newer so clicks pass through");
            }
        }

        boolean compositing() {
            return Xlib.P("XGetSelectionOwner").invokeLong(new Object[]{this.display, this.atomCompositor}) != 0L;
        }

        void keepComposited(boolean bl) {
            if (bl) {
                if (this.W == null) {
                    this.W = 1;
                }
                this.t(2);
                BlacklistLog.info("StreamProof", "Fullscreen game asked to stay composited so the overlay stays transparent", new Object[0]);
            } else {
                this.W = null;
            }
        }

        private void t(int n) {
            Memory memory = new Memory(8L);
            memory.setLong(0L, (long)n);
            Xlib.P("XChangeProperty").invokeInt(new Object[]{this.display, this.J, this.atomBypass, 6L, 32, 0, memory, 1});
            Xlib.P("XFlush").invokeInt(new Object[]{this.display});
        }

        void follow(int n, int n2) {
            Memory memory = new Memory(4L);
            Memory memory2 = new Memory(4L);
            Memory memory3 = new Memory(8L);
            XlibErrors.last = 0;
            int n3 = Xlib.P("XTranslateCoordinates").invokeInt(new Object[]{this.display, this.J, this.root, 0, 0, memory, memory2, memory3});
            if (n3 == 0 || XlibErrors.last != 0) {
                return;
            }
            int n4 = memory.getInt(0L);
            int n5 = memory2.getInt(0L);
            if (n4 == this.x && n5 == this.y && n == this.width && n2 == this.height) {
                return;
            }
            this.x = n4;
            this.y = n5;
            this.width = n;
            this.height = n2;
            Xlib.P("XMoveResizeWindow").invokeInt(new Object[]{this.display, this.overlay, this.x, this.y, this.width, this.height});
            Xlib.P("XFlush").invokeInt(new Object[]{this.display});
        }

        void map() {
            Xlib.P("XMapRaised").invokeInt(new Object[]{this.display, this.overlay});
            Xlib.P("XFlush").invokeInt(new Object[]{this.display});
            BlacklistLog.info("StreamProof", "Overlay shown at {},{} size {}x{}; hidden content now draws here", this.x, this.y, this.width, this.height);
        }

        void unmap() {
            Xlib.P("XUnmapWindow").invokeInt(new Object[]{this.display, this.overlay});
            Xlib.P("XFlush").invokeInt(new Object[]{this.display});
        }

        void raise() {
            Xlib.P("XRaiseWindow").invokeInt(new Object[]{this.display, this.overlay});
            Xlib.P("XFlush").invokeInt(new Object[]{this.display});
        }

        boolean put(ByteBuffer byteBuffer, int n, int n2) {
            if (this.image == null || this.imageWidth != n || this.imageHeight != n2) {
                this.B();
                this.pixels = new Memory((long)n * (long)n2 * 4L);
                this.image = Xlib.P("XCreateImage").invokePointer(new Object[]{this.display, this.visual, 32, 2, 0, this.pixels, n, n2, 32, n * 4});
                if (this.image == null) {
                    throw new IllegalStateException("XCreateImage failed for " + n + "x" + n2);
                }
                if (this.image.getInt(24L) != 0 || this.image.getInt(48L) != 32) {
                    throw new IllegalStateException("X server image layout is not 32-bit little-endian");
                }
                this.imageWidth = n;
                this.imageHeight = n2;
            }
            MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)byteBuffer), (long)Pointer.nativeValue((Pointer)this.pixels), (long)((long)n * (long)n2 * 4L));
            XlibErrors.last = 0;
            Xlib.P("XPutImage").invokeInt(new Object[]{this.display, this.overlay, this.gc, this.image, 0, 0, 0, 0, n, n2});
            this.sync();
            return XlibErrors.last == 0;
        }

        void drain() {
            Memory memory = new Memory(192L);
            for (int i = 0; i < 64 && Xlib.P("XPending").invokeInt(new Object[]{this.display}) > 0; ++i) {
                Xlib.P("XNextEvent").invokeInt(new Object[]{this.display, memory});
            }
        }

        void sync() {
            Xlib.P("XSync").invokeInt(new Object[]{this.display, 0});
        }

        private void B() {
            if (this.image != null) {
                Function.getFunction((String)"c", (String)"free").invokeVoid(new Object[]{this.image});
                this.image = null;
            }
            if (this.pixels != null) {
                this.pixels.close();
                this.pixels = null;
            }
        }

        void close() {
            if (this.display == null) {
                return;
            }
            try {
                if (this.W != null) {
                    this.t(this.W);
                }
                this.B();
                if (this.gc != null) {
                    Xlib.P("XFreeGC").invokeInt(new Object[]{this.display, this.gc});
                }
                if (this.overlay != 0L) {
                    Xlib.P("XUnmapWindow").invokeInt(new Object[]{this.display, this.overlay});
                    Xlib.P("XDestroyWindow").invokeInt(new Object[]{this.display, this.overlay});
                }
                if (this.colormap != 0L) {
                    Xlib.P("XFreeColormap").invokeInt(new Object[]{this.display, this.colormap});
                }
                this.sync();
            }
            catch (LinkageError | RuntimeException throwable) {
                try {
                    BlacklistLog.warn("StreamProof", "X11 overlay cleanup reported {}", throwable.toString());
                }
                catch (Throwable throwable2) {
                    Xlib.P("XCloseDisplay").invokeInt(new Object[]{this.display});
                    j = null;
                    this.display = null;
                    BlacklistLog.info("StreamProof", "Overlay window destroyed", new Object[0]);
                    throw throwable2;
                }
                Xlib.P("XCloseDisplay").invokeInt(new Object[]{this.display});
                j = null;
                this.display = null;
                BlacklistLog.info("StreamProof", "Overlay window destroyed", new Object[0]);
            }
            Xlib.P("XCloseDisplay").invokeInt(new Object[]{this.display});
            j = null;
            this.display = null;
            BlacklistLog.info("StreamProof", "Overlay window destroyed", new Object[0]);
        }

        private long y(String string) {
            return Xlib.P("XInternAtom").invokeLong(new Object[]{this.display, string, 0});
        }

        private static Function P(String string) {
            return u.getFunction(string);
        }

        private synchronized void I() {
            if (Q != null) {
                return;
            }
            Q = (pointer, pointer2) -> {
                Pointer pointer3 = j;
                if (pointer3 != null && pointer3.equals((Object)pointer)) {
                    XlibErrors.last = pointer2.getByte(32L) & 0xFF;
                    return 0;
                }
                Pointer pointer4 = P;
                return pointer4 == null ? 0 : Function.getFunction((Pointer)pointer4).invokeInt(new Object[]{pointer, pointer2});
            };
            P = Xlib.P("XSetErrorHandler").invokePointer(new Object[]{Q});
        }

        public static interface ErrorHandler
        extends Callback {
            public int invoke(Pointer var1, Pointer var2);
        }
    }

    private static final class XlibErrors {
        static volatile int last;

        private XlibErrors() {
        }
    }
}

