/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SkinChangerFactory
 *  net.minecraft.util.Util
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.SkinSwap;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import net.minecraft.util.Util;
import net.minecraft.entity.player.SkinTextures;

public final class SkinChanger
extends Module {
    public static final String IDLE_STATUS = "Select a skin or enter a username";
    private static final boolean v = SkinChanger.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SkinSwap> j;
    private static Supplier<SkinSwap> f;
    private static SkinChanger P;
    private static final ExecutorService n;
    private final ModeSetting h = this.addSetting(new ModeSetting(this, "Skin", "Choose a PNG from the skins folder", "None", new String[]{"None", "Default"}){

        @Override
        public boolean isSearchable() {
            return true;
        }

        @Override
        public boolean acceptsValue(String string) {
            return super.acceptsValue(string) || SkinChanger.validSkinFile(string);
        }

        @Override
        public void setValue(String string) {
            if (!this.getModes().contains(string) && SkinChanger.validSkinFile(string)) {
                ArrayList<String> arrayList = new ArrayList<String>(this.getModes());
                arrayList.add(string);
                this.replaceModes(arrayList);
            }
            super.setValue(string);
        }
    });
    private final ModeSetting i = this.addSetting(new ModeSetting("Model", "Auto uses the copied player's arm type", "Auto", "Auto", "Wide", "Slim"));
    private final StringSetting N = this.addSetting(new StringSetting("Copy Player", "Minecraft username; leave empty to use the selected skin", ""));
    private final SkinSwap K = v ? null : new com.blacklist.loader.features.render.r7();
    private final SkinSwap.Choice l = new Live();
    private boolean Q;

    public SkinChanger() {
        super("Skin Changer", "Use a custom skin or copy someone's. Only you can see it", Category.VISUALS, -1);
        P = this;
        this.h.visibleWhen(() -> ((String)this.N.getValue()).isBlank());
        this.i.visibleWhen(() -> !this.h.is("None") || !((String)this.N.getValue()).isBlank());
        this.h.onChange(string -> {
            SkinSwap skinSwap = this.g();
            if (skinSwap != null) {
                skinSwap.chosen();
            }
            if (this.w()) {
                this.applySelection();
            }
        });
        this.N.onChange(string -> {
            SkinSwap skinSwap = this.g();
            if (skinSwap != null) {
                skinSwap.edited((String)string);
            }
        });
    }

    public static SkinChanger getInstance() {
        return P;
    }

    private Path B() {
        return SkinChanger.mc.runDirectory.toPath().resolve("config/blacklist-client/skins");
    }

    @Override
    public String getStatus() {
        SkinSwap skinSwap = this.g();
        return skinSwap == null ? IDLE_STATUS : skinSwap.status();
    }

    public void openFolder() {
        Path path = this.B();
        n.execute(() -> {
            try {
                Files.createDirectories(path, new FileAttribute[0]);
                mc.execute(() -> Util.getOperatingSystem().open(path));
            }
            catch (Exception exception) {
                this.S("Could not open skins folder");
                BlacklistLog.error("SkinChanger", "Folder stage failed", exception);
            }
        });
    }

    public void refreshLibrary() {
        Path path = this.B();
        n.execute(() -> {
            try {
                List<String> list;
                Files.createDirectories(path, new FileAttribute[0]);
                try (java.util.stream.Stream<Path> object = Files.list(path);){
                    list = object.filter(path2d -> Files.isRegularFile(path2d, new LinkOption[0]) && path2d.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")).map(path2d -> path2d.getFileName().toString()).filter(string -> string.length() <= 128).sorted(String.CASE_INSENSITIVE_ORDER).limit(256L).toList();
                }
                ArrayList<String> object = new ArrayList<String>(List.of("None", "Default"));
                ((ArrayList)object).addAll(list);
                mc.execute(() -> this.k((ArrayList)object));
            }
            catch (Exception exception) {
                this.S("Could not read skins folder");
                BlacklistLog.error("SkinChanger", "Library stage failed", exception);
            }
        });
    }

    private void S(String string) {
        mc.execute(() -> {
            SkinSwap skinSwap = this.g();
            if (skinSwap != null) {
                skinSwap.report(string);
            }
        });
    }

    @Override
    public void onEnable() {
        SkinSwap skinSwap = this.g();
        if (skinSwap != null) {
            skinSwap.forget(false);
        }
        this.refreshLibrary();
        this.applySelection();
    }

    @Override
    public void onDisable() {
        SkinSwap skinSwap = this.g();
        if (skinSwap != null) {
            skinSwap.restore();
        }
        BlacklistLog.info("SkinChanger", "Disabled; local texture released", new Object[0]);
    }

    @Override
    public void onTick() {
        SkinSwap skinSwap = this.d();
        if (skinSwap != null) {
            skinSwap.tick(this.l);
        }
    }

    public void applySelection() {
        if (!this.w()) {
            return;
        }
        SkinSwap skinSwap = this.d();
        if (skinSwap != null) {
            skinSwap.applySelection(this.l);
        }
    }

    public static boolean validSkinFile(String string) {
        return string != null && string.length() <= 128 && string.length() > 4 && !string.contains("/") && !string.contains("\\") && string.codePoints().noneMatch(Character::isISOControl) && string.toLowerCase(Locale.ROOT).endsWith(".png");
    }

    public static boolean validUsername(String string) {
        return string != null && string.matches("[A-Za-z0-9_]{1,16}");
    }

    public static void validatePng(byte[] byArray) {
        if (byArray.length < 33 || byArray.length > 131072) {
            throw new IllegalArgumentException("Skin must be a PNG of at most 128 KiB");
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
        if (byteBuffer.getLong() != -8552249625308161526L || byteBuffer.getInt() != 13 || byteBuffer.getInt() != 1229472850) {
            throw new IllegalArgumentException("Expected PNG");
        }
        int n = byteBuffer.getInt();
        int n2 = byteBuffer.getInt();
        if (n != 64 || n2 != 32 && n2 != 64) {
            throw new IllegalArgumentException("Skin must be 64x64 or legacy 64x32");
        }
    }

    private boolean w() {
        return this.isRuntimeActive() || this.Q && this.isOperational();
    }

    public SkinTextures preview(SkinTextures skinTextures) {
        SkinSwap skinSwap = this.g();
        if (skinTextures == null || this.isRuntimeActive()) {
            return skinSwap == null ? skinTextures : skinSwap.replace(skinTextures, this.l);
        }
        if (!this.isOperational()) {
            if (this.Q || skinSwap != null && skinSwap.holdsTexture()) {
                this.Q = false;
                if (skinSwap != null) {
                    skinSwap.release();
                }
                BlacklistLog.debug("SkinChanger", "Menu preview ended; local texture released", new Object[0]);
            }
            return skinTextures;
        }
        if (!this.Q) {
            this.Q = true;
            if (skinSwap != null) {
                skinSwap.forget(true);
            }
            BlacklistLog.debug("SkinChanger", "Menu preview loading the saved selection without a world", new Object[0]);
        }
        if (skinSwap == null) {
            skinSwap = this.d();
        }
        if (skinSwap == null) {
            return skinTextures;
        }
        skinSwap.tick(this.l);
        return skinSwap.replace(skinTextures, this.l);
    }

    public SkinTextures apply(UUID uUID, SkinTextures skinTextures) {
        if (!this.isRuntimeActive() || skinTextures == null || SkinChanger.mc.player == null || !uUID.equals(SkinChanger.mc.player.getUuid())) {
            return skinTextures;
        }
        SkinSwap skinSwap = this.g();
        return skinSwap == null ? skinTextures : skinSwap.replace(skinTextures, this.l);
    }

    private SkinSwap d() {
        return v ? (j == null ? null : j.get()) : this.K;
    }

    private SkinSwap g() {
        return v ? (f == null ? null : f.get()) : this.K;
    }

    public static void useStreamedSwap(Supplier<SkinSwap> supplier, Supplier<SkinSwap> supplier2) {
        if (!v) {
            throw new IllegalStateException("The streamed Skin Changer host requires its bootstrap marker");
        }
        j = Objects.requireNonNull(supplier);
        f = Objects.requireNonNull(supplier2);
    }

    private /* synthetic */ void k(ArrayList arrayList) {
        this.h.replaceModes(arrayList);
    }

    static {
        n = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "Blacklist-SkinChanger");
            thread.setDaemon(true);
            return thread;
        });
    }

    private final class Live
    implements SkinSwap.Choice {
        private Live() {
        }

        @Override
        public String skin() {
            return (String)SkinChanger.this.h.getValue();
        }

        @Override
        public String model() {
            return (String)SkinChanger.this.i.getValue();
        }

        @Override
        public String copyPlayer() {
            return (String)SkinChanger.this.N.getValue();
        }

        @Override
        public boolean loading() {
            return SkinChanger.this.w();
        }

        @Override
        public Path folder() {
            return SkinChanger.this.B();
        }

        @Override
        public Executor worker() {
            return n;
        }
    }
}

