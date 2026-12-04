/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.Platform
 *  com.sun.jna.Pointer
 *  com.sun.jna.platform.win32.GDI32
 *  com.sun.jna.platform.win32.Kernel32
 *  com.sun.jna.platform.win32.User32
 *  com.sun.jna.platform.win32.WinDef$HBITMAP
 *  com.sun.jna.platform.win32.WinDef$HDC
 *  com.sun.jna.platform.win32.WinDef$HINSTANCE
 *  com.sun.jna.platform.win32.WinDef$HMODULE
 *  com.sun.jna.platform.win32.WinDef$HWND
 *  com.sun.jna.platform.win32.WinDef$LRESULT
 *  com.sun.jna.platform.win32.WinDef$POINT
 *  com.sun.jna.platform.win32.WinGDI$BITMAPINFO
 *  com.sun.jna.platform.win32.WinNT$HANDLE
 *  com.sun.jna.platform.win32.WinUser$BLENDFUNCTION
 *  com.sun.jna.platform.win32.WinUser$SIZE
 *  com.sun.jna.platform.win32.WinUser$WNDCLASSEX
 *  com.sun.jna.platform.win32.WinUser$WindowProc
 *  com.sun.jna.ptr.IntByReference
 *  com.sun.jna.ptr.PointerByReference
 *  org.lwjgl.glfw.GLFWNativeWin32
 *  org.lwjgl.system.MemoryUtil
 */
package com.blacklist.render.streamproof;

import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.OverlayWindow;
import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.GDI32;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinGDI;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.lang.ref.Reference;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.system.MemoryUtil;

final class CaptureExcludedWindow
implements OverlayWindow {
    static final int WDA_EXCLUDEFROMCAPTURE = 17;
    static final int FIRST_EXCLUDE_BUILD = 19041;
    private static final String B = "BlacklistStreamProofOverlay";
    private static final int s = Integer.MIN_VALUE;
    private static final int L = 524288;
    private static final int j = 32;
    private static final int N = 128;
    private static final int M = 0x8000000;
    private static final int a = 4;
    private static final int F = 16;
    private static final int G = 512;
    private static final int n = 0;
    private static final int g = 4;
    private static final int r = 132;
    private static final int w = 33;
    private static final int D = -1;
    private static final int R = 3;
    private static final int v = 2;
    private final WinDef.HWND J;
    private final WinDef.HWND H;
    private final WinDef.HINSTANCE U;
    private final WinUser.WindowProc o;
    private final boolean E;
    private final Thread A;
    private final AtomicReference<Frame> y = new AtomicReference();
    private final AtomicReference<ByteBuffer> q = new AtomicReference();
    private volatile boolean f = true;
    private volatile long k = -1L;
    private volatile int Y;
    private volatile int K;
    private volatile String Q;
    private int I = Integer.MIN_VALUE;
    private int b;
    private int m;
    private int V;
    private boolean u;

    private CaptureExcludedWindow(WinDef.HWND hWND, WinDef.HWND hWND2, WinDef.HINSTANCE hINSTANCE, WinUser.WindowProc windowProc, boolean bl) {
        this.J = hWND;
        this.H = hWND2;
        this.U = hINSTANCE;
        this.o = windowProc;
        this.E = bl;
        this.A = new Thread(this::K, "Blacklist Stream Proof overlay");
        this.A.setDaemon(true);
        this.A.start();
    }

    static CaptureExcludedWindow create(long l) {
        WinDef.HWND hWND2;
        if (!Platform.isWindows()) {
            throw new IllegalStateException("Stream Proof needs Windows");
        }
        long l2 = GLFWNativeWin32.glfwGetWin32Window((long)l);
        if (l2 == 0L) {
            throw new IllegalStateException("glfwGetWin32Window returned no HWND for the game window");
        }
        WinDef.HWND hWND3 = new WinDef.HWND(new Pointer(l2));
        BlacklistLog.info("StreamProof", "Game window HWND=0x{}", Long.toHexString(l2));
        WinDef.HMODULE hMODULE = Kernel32.INSTANCE.GetModuleHandle(null);
        WinUser.WindowProc windowProc = (hWND, n, wPARAM, lPARAM) -> {
            if (n == 132) {
                return new WinDef.LRESULT(-1L);
            }
            if (n == 33) {
                return new WinDef.LRESULT(3L);
            }
            return User32.INSTANCE.DefWindowProc(hWND, n, wPARAM, lPARAM);
        };
        WinUser.WNDCLASSEX wNDCLASSEX = new WinUser.WNDCLASSEX();
        wNDCLASSEX.hInstance = hMODULE;
        wNDCLASSEX.lpfnWndProc = windowProc;
        wNDCLASSEX.lpszClassName = B;
        if (User32.INSTANCE.RegisterClassEx(wNDCLASSEX) == null) {
            int n2 = Kernel32.INSTANCE.GetLastError();
            if (n2 != 1410) {
                throw new IllegalStateException("RegisterClassEx failed, error " + n2);
            }
            User32.INSTANCE.UnregisterClass(B, (WinDef.HINSTANCE)hMODULE);
            if (User32.INSTANCE.RegisterClassEx(wNDCLASSEX) == null) {
                throw new IllegalStateException("RegisterClassEx retry failed, error " + Kernel32.INSTANCE.GetLastError());
            }
        }
        if ((hWND2 = User32.INSTANCE.CreateWindowEx(0x80800A0, B, "", Integer.MIN_VALUE, 0, 0, 1, 1, hWND3, null, (WinDef.HINSTANCE)hMODULE, null)) == null) {
            int n3 = Kernel32.INSTANCE.GetLastError();
            User32.INSTANCE.UnregisterClass(B, (WinDef.HINSTANCE)hMODULE);
            throw new IllegalStateException("CreateWindowEx failed, error " + n3);
        }
        boolean bl = false;
        int n4 = CaptureExcludedWindow.windowsBuild();
        if (n4 >= 19041) {
            int n5 = CaptureExcludedWindow.d("SetWindowDisplayAffinity").invokeInt(new Object[]{hWND2, 17});
            IntByReference intByReference = new IntByReference();
            int n6 = CaptureExcludedWindow.d("GetWindowDisplayAffinity").invokeInt(new Object[]{hWND2, intByReference});
            boolean bl2 = bl = n5 != 0 && n6 != 0 && intByReference.getValue() == 17;
            if (!bl) {
                BlacklistLog.warn("StreamProof", "Display capture exclusion was refused (set={}, affinity={}, error={}); display capture will show the overlay", n5, intByReference.getValue(), Kernel32.INSTANCE.GetLastError());
            }
        } else {
            BlacklistLog.warn("StreamProof", "Windows build {} predates display capture exclusion (needs {}); game and window capture stay clean, display capture will show the overlay", n4, 19041);
        }
        BlacklistLog.info("StreamProof", "Overlay window created; display capture exclusion={}", bl);
        return new CaptureExcludedWindow(hWND3, hWND2, (WinDef.HINSTANCE)hMODULE, windowProc, bl);
    }

    @Override
    public boolean excludedFromDisplayCapture() {
        return this.E;
    }

    @Override
    public String describe() {
        return "Windows build " + CaptureExcludedWindow.windowsBuild();
    }

    @Override
    public String limitedNotice() {
        return "Game and window capture are hidden; this Windows build cannot hide display capture.";
    }

    @Override
    public String failure() {
        return this.Q;
    }

    @Override
    public long presentedSequence() {
        return this.k;
    }

    @Override
    public void place(boolean bl, long l, int n, int n2) {
        if (bl && !this.q()) {
            WinDef.POINT pOINT = new WinDef.POINT(0, 0);
            CaptureExcludedWindow.d("ClientToScreen").invokeInt(new Object[]{this.J, pOINT});
            pOINT.read();
            if (pOINT.x != this.I || pOINT.y != this.b || n != this.m || n2 != this.V) {
                this.I = pOINT.x;
                this.b = pOINT.y;
                this.m = n;
                this.V = n2;
                User32.INSTANCE.SetWindowPos(this.H, null, this.I, this.b, this.m, this.V, 532);
                this.Y = this.m;
                this.K = this.V;
            }
            if (!this.u && this.k >= l) {
                User32.INSTANCE.ShowWindow(this.H, 4);
                this.u = true;
                BlacklistLog.info("StreamProof", "Overlay shown at {},{} size {}x{}; hidden content now draws here", this.I, this.b, this.m, this.V);
            }
        } else if (this.u) {
            User32.INSTANCE.ShowWindow(this.H, 0);
            this.u = false;
        }
    }

    @Override
    public void submit(long l, int n, int n2, ByteBuffer byteBuffer) {
        int n3 = n * n2 * 4;
        ByteBuffer byteBuffer2 = this.q.getAndSet(null);
        if (byteBuffer2 == null || byteBuffer2.capacity() != n3) {
            byteBuffer2 = ByteBuffer.allocateDirect(n3).order(ByteOrder.nativeOrder());
        }
        MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)byteBuffer), (long)MemoryUtil.memAddress((ByteBuffer)byteBuffer2), (long)n3);
        Frame frame = this.y.getAndSet(new Frame(l, n, n2, byteBuffer2));
        if (frame != null) {
            this.q.compareAndSet(null, frame.pixels());
        }
        LockSupport.unpark(this.A);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void K() {
        WinDef.HDC hDC = null;
        WinDef.HBITMAP hBITMAP = null;
        WinNT.HANDLE hANDLE = null;
        boolean bl = false;
        Pointer pointer = null;
        int n = 0;
        int n2 = 0;
        WinUser.BLENDFUNCTION bLENDFUNCTION = new WinUser.BLENDFUNCTION();
        bLENDFUNCTION.BlendOp = 0;
        bLENDFUNCTION.SourceConstantAlpha = (byte)-1;
        bLENDFUNCTION.AlphaFormat = 1;
        WinDef.POINT pOINT = new WinDef.POINT(0, 0);
        try {
            hDC = GDI32.INSTANCE.CreateCompatibleDC(null);
            if (hDC == null) {
                throw new IllegalStateException("CreateCompatibleDC failed");
            }
            while (this.f) {
                Frame frame = this.y.getAndSet(null);
                if (frame == null) {
                    LockSupport.parkNanos(50000000L);
                    continue;
                }
                try {
                    if (frame.width() != this.Y || frame.height() != this.K) continue;
                    if (hBITMAP == null || n != frame.width() || n2 != frame.height()) {
                        if (hBITMAP != null) {
                            GDI32.INSTANCE.SelectObject(hDC, hANDLE);
                            GDI32.INSTANCE.DeleteObject(hBITMAP);
                            hBITMAP = null;
                        }
                        WinGDI.BITMAPINFO bITMAPINFO = new WinGDI.BITMAPINFO();
                        bITMAPINFO.bmiHeader.biWidth = frame.width();
                        bITMAPINFO.bmiHeader.biHeight = -frame.height();
                        bITMAPINFO.bmiHeader.biPlanes = 1;
                        bITMAPINFO.bmiHeader.biBitCount = (short)32;
                        bITMAPINFO.bmiHeader.biCompression = 0;
                        PointerByReference pointerByReference = new PointerByReference();
                        hBITMAP = GDI32.INSTANCE.CreateDIBSection(hDC, bITMAPINFO, 0, pointerByReference, null, 0);
                        if (hBITMAP == null) {
                            throw new IllegalStateException("CreateDIBSection failed for " + frame.width() + "x" + frame.height());
                        }
                        pointer = pointerByReference.getValue();
                        hANDLE = GDI32.INSTANCE.SelectObject(hDC, (WinNT.HANDLE)hBITMAP);
                        n = frame.width();
                        n2 = frame.height();
                    }
                    long l = (long)frame.width() * (long)frame.height() * 4L;
                    MemoryUtil.memCopy((long)MemoryUtil.memAddress((ByteBuffer)frame.pixels()), (long)Pointer.nativeValue(pointer), (long)l);
                    WinUser.SIZE sIZE = new WinUser.SIZE(frame.width(), frame.height());
                    if (User32.INSTANCE.UpdateLayeredWindow(this.H, null, null, sIZE, hDC, pOINT, 0, bLENDFUNCTION, 2)) {
                        this.k = frame.sequence();
                        continue;
                    }
                    if (bl) continue;
                    bl = true;
                    BlacklistLog.warn("StreamProof", "UpdateLayeredWindow failed, error {}; the overlay keeps its previous frame", Kernel32.INSTANCE.GetLastError());
                }
                finally {
                    this.q.compareAndSet(null, frame.pixels());
                }
            }
        }
        catch (Throwable throwable) {
            this.Q = throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            BlacklistLog.error("StreamProof", "Overlay presentation stopped; Stream Proof will fall back to normal drawing", throwable);
        }
        finally {
            if (hBITMAP != null) {
                if (hANDLE != null) {
                    GDI32.INSTANCE.SelectObject(hDC, hANDLE);
                }
                GDI32.INSTANCE.DeleteObject(hBITMAP);
            }
            if (hDC != null) {
                GDI32.INSTANCE.DeleteDC(hDC);
            }
        }
    }

    @Override
    public void close() {
        this.f = false;
        LockSupport.unpark(this.A);
        try {
            this.A.join(500L);
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
        if (this.A.isAlive()) {
            BlacklistLog.warn("StreamProof", "Overlay worker did not stop within 500 ms; destroying the window anyway", new Object[0]);
        }
        User32.INSTANCE.ShowWindow(this.H, 0);
        User32.INSTANCE.DestroyWindow(this.H);
        User32.INSTANCE.UnregisterClass(B, this.U);
        BlacklistLog.info("StreamProof", "Overlay window destroyed", new Object[0]);
        Reference.reachabilityFence(this.o);
    }

    private boolean q() {
        return CaptureExcludedWindow.d("IsIconic").invokeInt(new Object[]{this.J}) != 0;
    }

    private static Function d(String string) {
        return Function.getFunction((String)"user32", (String)string, (int)63);
    }

    static int windowsBuild() {
        try {
            Memory memory = new Memory(284L);
            memory.clear();
            memory.setInt(0L, 284);
            int n = Function.getFunction((String)"ntdll", (String)"RtlGetVersion", (int)63).invokeInt(new Object[]{memory});
            return n == 0 ? memory.getInt(12L) : 0;
        }
        catch (RuntimeException | UnsatisfiedLinkError throwable) {
            BlacklistLog.warn("StreamProof", "Windows build lookup failed: {}", throwable.toString());
            return 0;
        }
    }

    private record Frame(long sequence, int width, int height, ByteBuffer pixels) {
    }
}

