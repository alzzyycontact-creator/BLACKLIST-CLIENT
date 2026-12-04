/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.shaders.ShaderType
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  org.lwjgl.opengl.GL31C
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.material.TerrainVertexTags;
import com.blacklist.render.BlacklistLog;
import com.mojang.blaze3d.shaders.ShaderType;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL31C;

public final class SodiumTerrain {
    static final Identifier VERTEX = Identifier.of((String)"blacklist-client", (String)"shaders/blacklist_material/sodium_terrain.vsh");
    static final Identifier FRAGMENT = Identifier.of((String)"blacklist-client", (String)"shaders/blacklist_material/sodium_terrain.fsh");
    static final String PROGRAM = "blocks/block_layer_opaque";
    static final int MATERIAL_BINDING = 30;
    private static final Pattern V = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)");
    private static final Pattern y = Pattern.compile("fragColor\\s*=\\s*_linearFog\\(\\s*color\\s*,");
    private static final Pattern F = Pattern.compile("(?m)^\\s*#moj_import\\s*<blacklist-client:([^>]+)>\\s*$");
    private static final List<String> L = List.of("_vert_position", "u_RegionOffset", "_get_draw_translation", "_draw_id", "_vert_tex_light_coord", "_vert_color", "u_LightTex", "v_Color", "u_ProjectionMatrix", "u_ModelViewMatrix");
    private static final List<String> r = List.of("v_Color", "u_FogColor", "u_RenderFog", "fragColor");
    private static final int R = 600;
    private static final IdentityHashMap<Object, Map<Object, Object>> f = new IdentityHashMap();
    private static final Object w = new Object();
    private static Method s;
    private static Method x;
    private static String b;
    private static String I;
    private static boolean Y;
    private static boolean D;
    private static boolean H;
    private static int A;
    private static int n;
    private static volatile boolean E;
    private static volatile boolean S;

    static boolean supported() {
        return !FabricLoader.getInstance().isModLoaded("iris") && SodiumTerrain.version().startsWith("0.8.");
    }

    static String version() {
        return FabricLoader.getInstance().getModContainer("sodium").map(modContainer -> modContainer.getMetadata().getVersion().getFriendlyString()).orElse("");
    }

    static void observe() {
        D = true;
    }

    static boolean unhooked() {
        return !D && A >= 600;
    }

    static boolean failed() {
        return H;
    }

    static boolean meshFailed() {
        return S;
    }

    static boolean meshUnhooked() {
        return !E && n >= 600;
    }

    static void frame(boolean bl) {
        if (!D && ++A == 600) {
            BlacklistLog.warn("TerrainMaterials", "Sodium {} drew no terrain through the terrain material hook in {} frames; keeping Sodium output", SodiumTerrain.version(), 600);
        }
        if (bl && !E && ++n == 600) {
            BlacklistLog.warn("TerrainMaterials", "Sodium {} built no chunk mesh through the Snow Ground hook in {} frames; Snow Ground keeps Sodium output", SodiumTerrain.version(), 600);
        }
    }

    public static Object program(Object object2, Object object3) {
        SodiumTerrain.observe();
        if (H || !TerrainMaterials.sodiumActive()) {
            return null;
        }
        try {
            Map map = f.computeIfAbsent(object2, object -> new HashMap());
            Object object4 = map.get(object3);
            if (object4 == w) {
                return null;
            }
            if (object4 == null) {
                if (SodiumTerrain.l(object3)) {
                    map.put(object3, w);
                    return null;
                }
                object4 = SodiumTerrain.h(object2, object3);
                map.put(object3, object4);
                BlacklistLog.info("TerrainMaterials", "Wet Ground and Snow Ground draw Sodium {} pass {} through their variant program", SodiumTerrain.version(), object3);
            }
            GL31C.glBindBufferBase((int)35345, (int)30, (int)TerrainMaterials.parameterHandle());
            return object4;
        }
        catch (IOException | ReflectiveOperationException | RuntimeException exception) {
            H = true;
            BlacklistLog.error("TerrainMaterials", "stage=sodium-variant; Wet Ground and Snow Ground keep Sodium output until resource reload", exception);
            TerrainMaterials.refreshTags();
            return null;
        }
    }

    public static void tagQuad(Object object) {
        SodiumTerrain.tagQuad(object, null);
    }

    public static void tagQuad(Object object, Object object2) {
        if (S || !TerrainVertexTags.snowQuad()) {
            return;
        }
        try {
            for (Object object3 : (Object[])MeshVertex.QUAD.get(object)) {
                MeshVertex.COLOR.setInt(object3, TerrainVertexTags.foliageColor(MeshVertex.COLOR.getInt(object3), MeshVertex.X.getFloat(object3), MeshVertex.Y.getFloat(object3), MeshVertex.Z.getFloat(object3)));
            }
            if (!E) {
                SodiumTerrain.q();
            }
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException throwable) {
            SodiumTerrain.L(throwable);
        }
    }

    private static synchronized void q() {
        if (E) {
            return;
        }
        E = true;
        BlacklistLog.info("TerrainMaterials", "Snow Ground tags Sodium {} chunk meshes; relief follows block corners without subdivision", SodiumTerrain.version());
    }

    private static synchronized void L(Throwable throwable) {
        if (S) {
            return;
        }
        S = true;
        BlacklistLog.error("TerrainMaterials", "stage=sodium-snow-mesh; Snow Ground keeps Sodium output until resource reload", throwable);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null) {
            minecraftClient.execute(TerrainMaterials::refreshTags);
        }
    }

    public static String source(Identifier identifier, String string) {
        if (!Y || string == null || !identifier.getNamespace().equals("sodium")) {
            return string;
        }
        if (identifier.getPath().equals("blocks/block_layer_opaque.vsh")) {
            return SodiumTerrain.patch(string, b, ShaderType.VERTEX);
        }
        if (identifier.getPath().equals("blocks/block_layer_opaque.fsh")) {
            return SodiumTerrain.patch(string, I, ShaderType.FRAGMENT);
        }
        return string;
    }

    public static void deleted(Object object) {
        Map<Object, Object> map = f.remove(object);
        if (map != null) {
            SodiumTerrain.o(map);
        }
    }

    static void clear() {
        for (Map<Object, Object> map : f.values()) {
            SodiumTerrain.o(map);
        }
        f.clear();
        I = null;
        b = null;
        S = false;
        H = false;
    }

    public static String patch(String string, String string2, ShaderType shaderType) {
        return SodiumTerrain.patch(string, string2, shaderType, "blacklist_terrain");
    }

    public static String patch(String string, String string2, ShaderType shaderType, String string3) {
        for (String string4 : shaderType == ShaderType.VERTEX ? L : r) {
            if (string.contains(string4)) continue;
            throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader no longer provides " + string4);
        }
        Matcher matcher = V.matcher(string);
        if (!matcher.find()) {
            throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader has no main()");
        }
        int n = matcher.start();
        int n2 = matcher.end();
        if (matcher.find()) {
            throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader has more than one main()");
        }
        String string5 = string.substring(0, n) + string2 + "\nvoid blacklist_sodium_main()" + string.substring(n2);
        if (shaderType == ShaderType.VERTEX) {
            return string5;
        }
        Matcher matcher2 = y.matcher(string5);
        if (!matcher2.find()) {
            throw new IllegalStateException("Sodium fragment chunk shader no longer fogs color through _linearFog");
        }
        n = matcher2.start();
        n2 = matcher2.end();
        if (matcher2.find()) {
            throw new IllegalStateException("Sodium fragment chunk shader fogs color more than once");
        }
        return string5.substring(0, n) + "fragColor = _linearFog(" + string3 + "(color)," + string5.substring(n2);
    }

    public static String resolveImports(String string, Function<String, String> function) {
        Matcher matcher = F.matcher(string);
        StringBuilder stringBuilder = new StringBuilder();
        while (matcher.find()) {
            String string2 = function.apply(matcher.group(1));
            if (string2 == null) {
                throw new IllegalStateException("Missing Blacklist shader include " + matcher.group(1));
            }
            if (F.matcher(string2).find()) {
                throw new IllegalStateException("Nested Blacklist shader include in " + matcher.group(1));
            }
            matcher.appendReplacement(stringBuilder, Matcher.quoteReplacement(string2));
        }
        matcher.appendTail(stringBuilder);
        return stringBuilder.toString();
    }

    private static Object h(Object object, Object object2) throws ReflectiveOperationException, IOException {
        Object object3;
        if (b == null || I == null) {
            b = SodiumTerrain.resolveImports(SodiumTerrain.r(VERTEX), SodiumTerrain::t);
            I = SodiumTerrain.resolveImports(SodiumTerrain.r(FRAGMENT), SodiumTerrain::t);
        }
        Method method = SodiumTerrain.e(object.getClass(), "createShader", 2);
        Y = true;
        try {
            object3 = method.invoke(object, PROGRAM, object2);
        }
        catch (InvocationTargetException invocationTargetException) {
            RuntimeException runtimeException;
            Throwable throwable = invocationTargetException.getCause();
            if (throwable instanceof RuntimeException) {
                RuntimeException runtimeException2 = (RuntimeException)throwable;
                runtimeException = runtimeException2;
            } else {
                runtimeException = new IllegalStateException(invocationTargetException.getCause());
            }
            throw runtimeException;
        }
        finally {
            Y = false;
        }
        Object object4 = object3.getClass().getMethod("bindUniformBlockOptional", String.class, Integer.TYPE).invoke(object3, "BlacklistMaterial", 30);
        if (object4 == null) {
            SodiumTerrain.g(object3);
            throw new IllegalStateException("Sodium terrain material variant lost its BlacklistMaterial block");
        }
        return object3;
    }

    private static boolean l(Object object) throws ReflectiveOperationException {
        if (s == null) {
            s = object.getClass().getMethod("pass", new Class[0]);
        }
        Object object2 = s.invoke(object, new Object[0]);
        if (x == null) {
            x = object2.getClass().getMethod("isTranslucent", new Class[0]);
        }
        return (Boolean)x.invoke(object2, new Object[0]);
    }

    private static void o(Map<Object, Object> map) {
        for (Object object : map.values()) {
            if (object == w) continue;
            try {
                SodiumTerrain.g(object);
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                BlacklistLog.warn("TerrainMaterials", "Sodium terrain material variant release failed: {}", exception.toString());
            }
        }
        map.clear();
    }

    private static void g(Object object) throws ReflectiveOperationException {
        object.getClass().getMethod("delete", new Class[0]).invoke(object, new Object[0]);
    }

    private static Method e(Class<?> clazz, String string, int n) throws NoSuchMethodException {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            for (Method method : clazz2.getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static String t(String string) {
        try {
            return SodiumTerrain.r(Identifier.of((String)"blacklist-client", (String)("shaders/include/" + string)));
        }
        catch (IOException iOException) {
            return null;
        }
    }

    private static String r(Identifier identifier) throws IOException {
        try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().open(identifier);){
            String string = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return string;
        }
    }

    private SodiumTerrain() {
    }

    private static final class MeshVertex {
        static final String RENDERER = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer";
        static final String VERTEX = "net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder$Vertex";
        static final Field QUAD;
        static final Field X;
        static final Field Y;
        static final Field Z;
        static final Field COLOR;

        private MeshVertex() {
        }

        private static Field h(Class<?> clazz, String string, Class<?> clazz2) throws NoSuchFieldException {
            Field field = clazz.getField(string);
            if (field.getType() != clazz2) {
                throw new NoSuchFieldException(clazz.getName() + "." + string + " is no longer " + String.valueOf(clazz2));
            }
            return field;
        }

        static {
            try {
                ClassLoader classLoader = SodiumTerrain.class.getClassLoader();
                Class<?> clazz = Class.forName(RENDERER, false, classLoader);
                Class<?> clazz2 = Class.forName(VERTEX, false, classLoader);
                QUAD = clazz.getDeclaredField("vertices");
                if (QUAD.getType() != clazz2.arrayType()) {
                    throw new NoSuchFieldException("net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer.vertices is no longer a vertex array");
                }
                QUAD.setAccessible(true);
                X = MeshVertex.h(clazz2, "x", Float.TYPE);
                Y = MeshVertex.h(clazz2, "y", Float.TYPE);
                Z = MeshVertex.h(clazz2, "z", Float.TYPE);
                COLOR = MeshVertex.h(clazz2, "color", Integer.TYPE);
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                throw new ExceptionInInitializerError(reflectiveOperationException);
            }
        }
    }
}

