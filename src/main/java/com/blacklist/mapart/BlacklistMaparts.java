/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.MapartFaceFactory
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.server.integrated.IntegratedServer
 *  net.minecraft.entity.decoration.ItemFrameEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.WorldSavePath
 *  net.minecraft.client.network.ServerInfo
 *  net.minecraft.component.type.MapIdComponent
 *  net.minecraft.component.DataComponentTypes
 *  org.lwjgl.PointerBuffer
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.util.tinyfd.TinyFileDialogs
 */
package com.blacklist.mapart;

import com.blacklist.loader.MapartFaces;
import com.blacklist.mapart.Mapart;
import com.blacklist.mapart.MapartDraft;
import com.blacklist.mapart.MapartImage;
import com.blacklist.mapart.MapartStore;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.WorldSavePath;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public final class BlacklistMaparts
extends Module {
    private static final boolean s = BlacklistMaparts.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<MapartFaces> F;
    private static Supplier<MapartFaces> i;
    private static BlacklistMaparts g;
    private static final ExecutorService G;
    private final ModeSetting d = this.addSetting(new ModeSetting("Style", "Full Color shows the picture as it is; Map Colors limits it to the colors a real map can show", "Full Color", "Full Color", "Map Colors"));
    private final BooleanSetting h = this.addSetting(new BooleanSetting("Dither", "Mix map colors in a fine pattern to suggest the shades between them", true));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Hide Markers", "Hide player, banner and frame markers on replaced maps", true));
    private MapartStore S;
    private final MapartDraft f = new MapartDraft();
    private final MapartFaces w = s ? null : null;
    private final View J = new View();
    private Object c;
    private String R;
    private volatile boolean A;

    public BlacklistMaparts() {
        super("Blacklist Maparts", "Put your own image on any map by its ID. It gets scaled to 128x128 and only you can see it", Category.VISUALS, -1);
        g = this;
        this.h.visibleWhen(() -> this.d.is("Map Colors"));
        this.d.onChange(string -> this.q("style changed"));
        this.h.onChange(bl -> this.q("dither changed"));
    }

    public static BlacklistMaparts getInstance() {
        return g;
    }

    public List<Setting<?>> displaySettings() {
        return List.of(this.d, this.h, this.x);
    }

    public static Identifier texture(int n) {
        BlacklistMaparts blacklistMaparts = g;
        if (blacklistMaparts == null || !blacklistMaparts.isRuntimeActive()) {
            return null;
        }
        MapartFaces mapartFaces = blacklistMaparts.W();
        return mapartFaces == null ? null : mapartFaces.texture(n);
    }

    public static boolean hidesMarkers(int n) {
        BlacklistMaparts blacklistMaparts = g;
        return blacklistMaparts != null && (Boolean)blacklistMaparts.x.getValue() != false && BlacklistMaparts.texture(n) != null;
    }

    @Override
    public String getStatus() {
        long l;
        if (!this.isInGame()) {
            return "Join a world to show maparts";
        }
        MapartFaces mapartFaces = this.x();
        long l2 = l = mapartFaces == null ? 0L : (long)mapartFaces.shownCount();
        return l == 0L ? "No maparts shown here" : l + (l == 1L ? " mapart shown" : " maparts shown");
    }

    @Override
    public void onEnable() {
        this.S();
        BlacklistLog.info("Maparts", "Blacklist Maparts enabled; style={}, dither={}, hideMarkers={}", this.d.getValue(), this.h.getValue(), this.x.getValue());
    }

    @Override
    public void onDisable() {
        this.N();
        BlacklistLog.debug("Maparts", "Released every mapart texture; maps show the server's own pictures", new Object[0]);
    }

    @Override
    public void onTick() {
        this.S();
    }

    private MapartStore i() {
        if (this.S == null) {
            this.S = new MapartStore(FabricLoader.getInstance().getConfigDir().resolve("blacklist-client").resolve("maparts.json"));
        }
        return this.S;
    }

    public String worldKey() {
        if (!this.isInGame()) {
            this.c = null;
            this.R = null;
            return null;
        }
        if (BlacklistMaparts.mc.world != this.c) {
            this.c = BlacklistMaparts.mc.world;
            IntegratedServer integratedServer = mc.getServer();
            if (integratedServer != null) {
                this.R = "world:" + String.valueOf(integratedServer.getSavePath(WorldSavePath.ROOT).normalize().getFileName());
            } else {
                ServerInfo serverInfo = mc.getCurrentServerEntry();
                String string = serverInfo == null || serverInfo.address == null || serverInfo.address.isBlank() ? "unknown" : serverInfo.address.strip();
                this.R = "server:" + string.toLowerCase(Locale.ROOT);
            }
        }
        return this.R;
    }

    public boolean multiplayer() {
        return this.isInGame() && mc.getServer() == null;
    }

    public List<Mapart> maparts() {
        String string = this.worldKey();
        return string == null ? List.of() : this.i().in(string);
    }

    public String saveFailure() {
        return this.i().failure();
    }

    public MapartDraft draft() {
        this.f.follow(this.worldKey());
        return this.f;
    }

    public String describe(Mapart mapart) {
        String string = mapart.fileName() + " \u00b7 " + mapart.fit();
        if (!mapart.visible()) {
            return string + " \u00b7 hidden";
        }
        if (!this.isEnabled()) {
            return string + " \u00b7 module off";
        }
        MapartFaces mapartFaces = this.x();
        if (mapartFaces == null) {
            return string;
        }
        String string2 = mapartFaces.problem(mapart.mapId());
        if (string2 != null) {
            return string + " \u00b7 " + string2;
        }
        if (mapartFaces.loading(mapart.mapId())) {
            return string + " \u00b7 loading";
        }
        return mapartFaces.shown(mapart.mapId()) ? string + " \u00b7 shown" : string;
    }

    public String put(String string, String string2, String string3, Integer n) {
        String string4 = this.worldKey();
        if (string4 == null) {
            return "Join a world first";
        }
        try {
            int n2 = Mapart.parseId(string);
            String string5 = BlacklistMaparts.E(string2);
            Optional<Mapart> optional = this.i().find(string4, n2);
            if (n == null && optional.isPresent()) {
                return "Map #" + n2 + " already has a mapart; open it in the list to change it";
            }
            if (n != null && n != n2 && optional.isPresent()) {
                return "Map #" + n2 + " already has a mapart";
            }
            boolean bl = optional.map(Mapart::visible).orElse(true);
            if (n != null && n != n2) {
                this.i().remove(string4, n);
            }
            this.i().put(string4, new Mapart(n2, string5, string3, bl));
            MapartFaces mapartFaces = this.x();
            if (mapartFaces != null) {
                mapartFaces.forget(n2);
            }
            BlacklistLog.info("Maparts", "Saved a mapart for map #{} ({})", n2, MapartImage.Fit.of((String)string3).label);
            this.S();
            return this.i().failure();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return illegalArgumentException.getMessage();
        }
    }

    public void setVisible(int n, boolean bl) {
        String string = this.worldKey();
        if (string == null) {
            return;
        }
        this.i().find(string, n).ifPresent(mapart -> this.i().put(string, mapart.withVisible(bl)));
        this.S();
    }

    public void delete(int n) {
        String string = this.worldKey();
        if (string == null || !this.i().remove(string, n)) {
            return;
        }
        MapartFaces mapartFaces = this.x();
        if (mapartFaces != null) {
            mapartFaces.remove(n);
        }
        BlacklistLog.info("Maparts", "Removed the mapart for map #{}", n);
    }

    private static String E(String string) {
        Path path;
        String string2;
        String string3 = string2 = string == null ? "" : string.strip();
        if (string2.length() >= 2 && string2.startsWith("\"") && string2.endsWith("\"")) {
            string2 = string2.substring(1, string2.length() - 1);
        }
        if (string2.isEmpty()) {
            throw new IllegalArgumentException("Choose an image file");
        }
        try {
            path = Path.of(string2, new String[0]).toAbsolutePath().normalize();
        }
        catch (InvalidPathException invalidPathException) {
            throw new IllegalArgumentException("That is not a file path");
        }
        if (!MapartImage.supported(path.toString())) {
            throw new IllegalArgumentException("Use a PNG, JPG, BMP, GIF or TGA image");
        }
        if (!Files.isRegularFile(path, new LinkOption[0])) {
            throw new IllegalArgumentException("No image at that path");
        }
        if (path.toString().length() > 1024) {
            throw new IllegalArgumentException("That path is too long");
        }
        return path.toString();
    }

    public String targetMapId() {
        Object object;
        ItemStack itemStack;
        if (!this.isInGame()) {
            return "";
        }
        EntityHitResult entityHitResult = List.of(this.getPlayer().getMainHandStack(), this.getPlayer().getOffHandStack()).iterator();
        while (entityHitResult.hasNext()) {
            itemStack = entityHitResult.next();
            object = BlacklistMaparts.c(itemStack);
            if (object == null) continue;
            return object;
        }
        object = BlacklistMaparts.mc.crosshairTarget;
        if (object instanceof EntityHitResult && (object = (entityHitResult = (EntityHitResult)object).getEntity()) instanceof ItemFrameEntity && (object = BlacklistMaparts.c((itemStack = (ItemFrameEntity)object).getHeldItemStack())) != null) {
            return object;
        }
        return "";
    }

    private static String c(ItemStack itemStack) {
        MapIdComponent mapIdComponent = itemStack == null || itemStack.isEmpty() ? null : (MapIdComponent)itemStack.get(DataComponentTypes.field_49646);
        return mapIdComponent == null ? null : Integer.toString(mapIdComponent.comp_2315());
    }

    public boolean browsing() {
        return this.A;
    }

    public void browse(String string, Consumer<String> consumer) {
        if (this.A) {
            return;
        }
        this.A = true;
        Object object = string == null || string.isBlank() ? System.getProperty("user.home") + File.separator : string.strip();
        Thread.ofPlatform().daemon().name("Blacklist-Maparts-Dialog").start(() -> this.q((String)object, consumer));
    }

    private void S() {
        MapartFaces mapartFaces = this.W();
        if (mapartFaces != null) {
            mapartFaces.sync(this.J);
        }
    }

    private void N() {
        MapartFaces mapartFaces = this.x();
        if (mapartFaces != null) {
            mapartFaces.releaseAll();
        }
    }

    private void q(String string) {
        MapartFaces mapartFaces = this.x();
        if (mapartFaces != null) {
            mapartFaces.reloadAll(this.J, string);
        }
    }

    private MapartFaces W() {
        return s ? (F == null ? null : F.get()) : this.w;
    }

    private MapartFaces x() {
        return s ? (i == null ? null : i.get()) : this.w;
    }

    public static void useStreamedFaces(Supplier<MapartFaces> supplier, Supplier<MapartFaces> supplier2) {
        if (!s) {
            throw new IllegalStateException("The streamed Blacklist Maparts host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        i = Objects.requireNonNull(supplier2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private /* synthetic */ void q(String string, Consumer consumer) {
        block13: {
            Object object;
            String string2 = null;
            try {
                object = MemoryStack.stackPush();
                try {
                    String[] stringArray = new String[]{"*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.tga"};
                    PointerBuffer pointerBuffer = object.mallocPointer(stringArray.length);
                    for (String string3 : stringArray) {
                        pointerBuffer.put(object.UTF8((CharSequence)string3));
                    }
                    pointerBuffer.flip();
                    string2 = TinyFileDialogs.tinyfd_openFileDialog((CharSequence)"Choose a mapart image", (CharSequence)string, (PointerBuffer)pointerBuffer, (CharSequence)"Images", (boolean)false);
                }
                finally {
                    if (object != null) {
                        object.close();
                    }
                }
                object = string2;
            }
            catch (LinkageError | RuntimeException throwable) {
                BlacklistLog.warn("Maparts", "File dialog unavailable ({}); type or paste the path instead", throwable.toString());
                break block13;
            }
            finally {
                String string4 = string2;
                mc.execute(() -> {
                    this.A = false;
                    if (string4 != null && !string4.isBlank()) {
                        consumer.accept(string4);
                    }
                });
            }
            mc.execute(() -> this.v((String)object, consumer));
        }
    }

    static {
        G = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "Blacklist-Maparts");
            thread.setDaemon(true);
            return thread;
        });
    }

    private final class View
    implements MapartFaces.Host {
        private View() {
        }

        @Override
        public boolean runtimeActive() {
            return BlacklistMaparts.this.isRuntimeActive();
        }

        @Override
        public String world() {
            return BlacklistMaparts.this.worldKey();
        }

        @Override
        public List<Mapart> stored(String string) {
            return BlacklistMaparts.this.i().in(string);
        }

        @Override
        public String style() {
            return (String)BlacklistMaparts.this.d.getValue();
        }

        @Override
        public boolean dither() {
            return (Boolean)BlacklistMaparts.this.h.getValue();
        }

        @Override
        public void background(Runnable runnable) {
            G.execute(runnable);
        }
    }
}

