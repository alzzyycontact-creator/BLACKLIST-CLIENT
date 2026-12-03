/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonParser
 *  com.blacklist.render.Poses
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.blacklist.render.Poses;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.IntBinaryOperator;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class i {
    private final List<l> q;
    private final float w;
    private final e h;
    private final e Z;
    private final e U;
    private static final int E = 1263422769;
    private static final int g = 0x100000;

    public i(List<l> list, float f2, e e2, e e3, e e4) {
        this.q = list;
        this.w = f2;
        this.h = e2;
        this.Z = e3;
        this.U = e4;
    }

    public static int p(int n2, int n3) {
        return n2 < 0 && n3 != 0 ? 4 - n3 : n3;
    }

    private static void d(MatrixStack matrixStack, float[][] fArray, float[] fArray2, int n2, float f2, int n3) {
        float f3;
        float f4 = Math.clamp(f2, 0.0f, 1.0f) * (float)(fArray.length - 1);
        int n4 = Math.min((int)f4, Math.max(0, fArray.length - 2));
        float f5 = f4 - (float)n4;
        float[] fArray3 = fArray[n4];
        float[] fArray4 = fArray[Math.min(n4 + 1, fArray.length - 1)];
        Quaternionf quaternionf = new Quaternionf(fArray3[3], fArray3[4], fArray3[5], fArray3[6]).slerp((Quaternionfc)new Quaternionf(fArray4[3], fArray4[4], fArray4[5], fArray4[6]), f5);
        if (n2 == 2) {
            float f6 = Math.min(f4, (float)(fArray.length - 1) - f4);
            if (f6 < 1.0f) {
                float f7 = Math.clamp(f6, 0.0f, 1.0f);
                float[] fArray5 = f4 < 1.0f ? fArray[0] : fArray[fArray.length - 1];
                float f8 = 1.0f - f7 * f7 * (3.0f - 2.0f * f7);
                Quaternionf quaternionf2 = new Quaternionf(fArray5[3], fArray5[4], fArray5[5], fArray5[6]).invert().mul((Quaternionfc)new Quaternionf(fArray2[3], fArray2[4], fArray2[5], fArray2[6]));
                quaternionf.mul((Quaternionfc)new Quaternionf().slerp((Quaternionfc)quaternionf2, f8));
                matrixStack.translate((float)n3 * (fArray3[0] + (fArray4[0] - fArray3[0]) * f5 + (fArray2[0] - fArray5[0]) * f8), fArray3[1] + (fArray4[1] - fArray3[1]) * f5 + (fArray2[1] - fArray5[1]) * f8, fArray3[2] + (fArray4[2] - fArray3[2]) * f5 + (fArray2[2] - fArray5[2]) * f8);
            } else {
                matrixStack.translate((float)n3 * (fArray3[0] + (fArray4[0] - fArray3[0]) * f5), fArray3[1] + (fArray4[1] - fArray3[1]) * f5, fArray3[2] + (fArray4[2] - fArray3[2]) * f5);
            }
            Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)new Quaternionf(quaternionf.x, (float)n3 * quaternionf.y, (float)n3 * quaternionf.z, quaternionf.w));
            return;
        }
        float f9 = f3 = n2 == 0 ? 1.0f : Math.clamp((1.0f - f2) / 0.08f, 0.0f, 1.0f);
        if (n2 == 2 || n2 == 3) {
            f3 *= Math.clamp(f2 / 0.06f, 0.0f, 1.0f);
        }
        f3 = f3 * f3 * (3.0f - 2.0f * f3);
        Quaternionf quaternionf3 = new Quaternionf(fArray2[3], fArray2[4], fArray2[5], fArray2[6]).slerp((Quaternionfc)quaternionf, f3);
        matrixStack.translate((float)n3 * (fArray2[0] + (fArray3[0] + (fArray4[0] - fArray3[0]) * f5 - fArray2[0]) * f3), fArray2[1] + (fArray3[1] + (fArray4[1] - fArray3[1]) * f5 - fArray2[1]) * f3, fArray2[2] + (fArray3[2] + (fArray4[2] - fArray3[2]) * f5 - fArray2[2]) * f3);
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)new Quaternionf(quaternionf3.x, (float)n3 * quaternionf3.y, (float)n3 * quaternionf3.z, quaternionf3.w));
    }

    private static e x(JsonObject jsonObject) throws IOException {
        return new e(i.R(jsonObject, "idle"), i.R(jsonObject, "equip"), i.R(jsonObject, "inspect"), i.R(jsonObject, "attack"));
    }

    public i k(int n2, int n3, IntBinaryOperator intBinaryOperator) {
        ArrayList<l> arrayList = new ArrayList<l>(this.q.size());
        for (l l5 : this.q) {
            if (!l5.r()) {
                arrayList.add(l5);
                continue;
            }
            float[] fArray = l5.T();
            float[] fArray2 = new float[fArray.length / 8];
            for (int i2 = 0; i2 < fArray2.length; ++i2) {
                int n4 = i2 * 8;
                int n5 = intBinaryOperator.applyAsInt(Math.clamp((long)((int)(fArray[n4 + 3] * (float)n2)), 0, n2 - 1), Math.clamp((long)((int)(fArray[n4 + 4] * (float)n3)), 0, n3 - 1));
                fArray2[i2] = 0.2126f * (float)(n5 >>> 16 & 0xFF) + 0.7152f * (float)(n5 >>> 8 & 0xFF) + 0.0722f * (float)(n5 & 0xFF);
            }
            float[] fArray3 = (float[])fArray2.clone();
            Arrays.sort(fArray3);
            float f2 = Math.max(1.0f, fArray3[(int)((double)(fArray3.length - 1) * 0.95)]);
            int[] nArray = new int[fArray2.length];
            for (int i3 = 0; i3 < nArray.length; ++i3) {
                float f3 = Math.abs(fArray[i3 * 8 + 7]);
                float f4 = (0.58f + 0.42f * f3 * f3 * f3) * (0.84f + 0.16f * Math.clamp(fArray2[i3] / f2, 0.0f, 1.0f));
                int n6 = Math.clamp((long)Math.round(255.0f * f4), 0, 255);
                nArray[i3] = 0xFF000000 | n6 << 16 | n6 << 8 | n6;
            }
            arrayList.add(new l(l5.k(), l5.e(), l5.L(), l5.K(), fArray, l5.N(), l5.Q(), nArray, true, l5.f(), l5.O(), l5.U()));
        }
        return new i(List.copyOf(arrayList), this.w, this.h, this.Z, this.U);
    }

    private static float[] E(float[] fArray) {
        float f2 = Float.POSITIVE_INFINITY;
        float f3 = Float.NEGATIVE_INFINITY;
        float f4 = Float.POSITIVE_INFINITY;
        float f5 = Float.NEGATIVE_INFINITY;
        for (int i2 = 0; i2 < fArray.length; i2 += 8) {
            f2 = Math.min(f2, fArray[i2]);
            f3 = Math.max(f3, fArray[i2]);
            f4 = Math.min(f4, fArray[i2 + 1]);
            f5 = Math.max(f5, fArray[i2 + 1]);
        }
        float f6 = Math.max(1.0E-4f, Math.max(f3 - f2, f5 - f4));
        float[] fArray2 = new float[fArray.length / 4];
        for (int i3 = 0; i3 < fArray.length; i3 += 8) {
            fArray2[i3 / 4] = (fArray[i3] - f2) / f6;
            fArray2[i3 / 4 + 1] = (fArray[i3 + 1] - f4) / f6;
        }
        return fArray2;
    }

    private static float[] z(float[] fArray) {
        float[] fArray2 = new float[fArray.length * 2];
        for (int i2 = 0; i2 < fArray.length; i2 += 2) {
            float f2 = fArray[i2];
            float f3 = fArray[i2 + 1];
            float f4 = f3 * 7.0f;
            float f5 = f3 * 23.0f + f2 * 11.0f;
            fArray2[i2 * 2] = (float)Math.sin(f4);
            fArray2[i2 * 2 + 1] = (float)Math.cos(f4);
            fArray2[i2 * 2 + 2] = (float)Math.sin(f5);
            fArray2[i2 * 2 + 3] = (float)Math.cos(f5);
        }
        return fArray2;
    }

    private static float[][] R(JsonObject jsonObject, String string) throws IOException {
        JsonArray jsonArray = jsonObject.getAsJsonArray(string);
        if (jsonArray.size() < (string.equals("idle") ? 1 : 2) || jsonArray.size() > 600) {
            throw new IOException("Invalid track length");
        }
        float[][] fArray = new float[jsonArray.size()][7];
        for (int i2 = 0; i2 < fArray.length; ++i2) {
            JsonArray jsonArray2 = jsonArray.get(i2).getAsJsonArray();
            if (jsonArray2.size() != 7) {
                throw new IOException("Invalid transform");
            }
            for (int i3 = 0; i3 < 7; ++i3) {
                fArray[i2][i3] = jsonArray2.get(i3).getAsFloat();
                if (Float.isFinite(fArray[i2][i3]) && !(Math.abs(fArray[i2][i3]) > 4.0f)) continue;
                throw new IOException("Invalid transform value");
            }
            float[] fArray2 = fArray[i2];
            if (!((double)Math.abs(fArray2[3] * fArray2[3] + fArray2[4] * fArray2[4] + fArray2[5] * fArray2[5] + fArray2[6] * fArray2[6] - 1.0f) > 0.001)) continue;
            throw new IOException("Invalid rotation");
        }
        return fArray;
    }

    public static i G(InputStream inputStream) throws IOException {
        Object object;
        if (inputStream == null) {
            throw new IOException("Missing knife mesh");
        }
        DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(inputStream));
        try {
            if (dataInputStream.readInt() != 1263422769) {
                throw new IOException("Invalid knife mesh header");
            }
            int n2 = dataInputStream.readInt();
            if (n2 < 2 || n2 > 0x100000) {
                throw new IOException("Invalid knife metadata length");
            }
            byte[] byArray = dataInputStream.readNBytes(n2);
            if (byArray.length != n2) {
                throw new EOFException("Truncated knife metadata");
            }
            JsonObject jsonObject = JsonParser.parseString((String)new String(byArray, StandardCharsets.UTF_8)).getAsJsonObject();
            int n3 = jsonObject.get("version").getAsInt();
            if (n3 != 3 && n3 != 4) {
                throw new IOException("Unsupported mesh version");
            }
            ArrayList<l> arrayList = new ArrayList<l>();
            HashSet<String> hashSet = new HashSet<String>();
            Iterator iterator = jsonObject.getAsJsonArray("parts").iterator();
            while (iterator.hasNext()) {
                float f2;
                float f3;
                JsonObject jsonObject2;
                String string;
                if (!(n3 == 4 ? Set.of("body", "case", "swivel") : Set.of("body", "safe", "blade", "bite", "latch")).contains(string = (jsonObject2 = ((JsonElement)(object = iterator.next())).getAsJsonObject()).get("name").getAsString()) || !hashSet.add(string)) {
                    throw new IOException("Invalid or duplicate knife part: " + string);
                }
                JsonArray jsonArray = jsonObject2.getAsJsonArray("pivot");
                if (jsonArray.size() != 3) {
                    throw new IOException("Invalid pivot");
                }
                int n4 = jsonObject2.get("vertices").getAsInt();
                if (n4 <= 0 || n4 % 32 != 0 || n4 > 2000000) {
                    throw new IOException("Invalid quad count");
                }
                float[] fArray = new float[n4];
                for (int i2 = 0; i2 < fArray.length; ++i2) {
                    fArray[i2] = dataInputStream.readFloat();
                    if (Float.isFinite(fArray[i2]) && !(Math.abs(fArray[i2]) > 4.0f)) continue;
                    throw new IOException("Invalid vertex");
                }
                float f4 = jsonArray.get(0).getAsFloat();
                if (!Float.isFinite(f4 + (f3 = jsonArray.get(1).getAsFloat()) + (f2 = jsonArray.get(2).getAsFloat())) || Math.max(Math.abs(f4), Math.max(Math.abs(f3), Math.abs(f2))) > 2.0f) {
                    throw new IOException("Invalid pivot coordinate");
                }
                float[] fArray2 = i.E(fArray);
                arrayList.add(new l(string, f4, f3, f2, fArray, fArray2, i.z(fArray2), i.b(fArray.length / 8), jsonObject2.get("tint").getAsBoolean(), i.R(jsonObject2, "equip"), i.R(jsonObject2, "inspect"), i.R(jsonObject2, "attack")));
            }
            if (dataInputStream.read() != -1) {
                throw new IOException("Unexpected knife mesh trailer");
            }
            if (!(n3 != 4 ? hashSet.equals(Set.of("body", "blade")) || hashSet.equals(Set.of("safe", "blade", "bite", "latch")) : hashSet.equals(Set.of("body", "case")) || hashSet.equals(Set.of("body", "swivel")) || hashSet.equals(Set.of("body")))) {
                throw new IOException("Incomplete knife assembly");
            }
            float f5 = jsonObject.get("scale").getAsFloat();
            if (!Float.isFinite(f5) || f5 < 0.1f || f5 > 2.0f) {
                throw new IOException("Invalid source scale");
            }
            object = new i(List.copyOf(arrayList), f5, i.x(jsonObject.getAsJsonObject("root")), i.x(jsonObject.getAsJsonObject("arm")), jsonObject.has("arm_fit") ? i.P(jsonObject.getAsJsonObject("arm_fit")) : null);
        }
        catch (Throwable throwable) {
            try {
                try {
                    dataInputStream.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (JsonParseException | IllegalArgumentException | IllegalStateException | NullPointerException | UnsupportedOperationException throwable3) {
                throw new IOException("Malformed knife mesh", throwable3);
            }
        }
        dataInputStream.close();
        return (i)object;
    }

    public i v(i i2, String string) throws IOException {
        if (i2 == null) {
            throw new IOException("Missing owner of shared knife part " + string);
        }
        l l9 = i2.Z().stream().filter(l5 -> l5.k().equals(string)).findFirst().orElseThrow(() -> new IOException("Missing shared knife part " + string));
        if (this.q.stream().anyMatch(l5 -> l5.k().equals(string))) {
            throw new IOException("Duplicate shared knife part " + string);
        }
        ArrayList<l> arrayList = new ArrayList<l>(this.q);
        arrayList.add(l9);
        return new i(List.copyOf(arrayList), this.w, this.h, this.Z, this.U);
    }

    private static int[] b(int n2) {
        int[] nArray = new int[n2];
        Arrays.fill(nArray, -1);
        return nArray;
    }

    private static e P(JsonObject jsonObject) throws IOException {
        e e2 = i.x(jsonObject);
        float[][][] fArrayArray = new float[][][]{e2.idle(), e2.b(), e2.L(), e2.E()};
        int n2 = fArrayArray.length;
        for (int i2 = 0; i2 < n2; ++i2) {
            float[][] fArray;
            for (float[] fArray2 : fArray = fArrayArray[i2]) {
                if (!(fArray2[0] * fArray2[0] + fArray2[1] * fArray2[1] + fArray2[2] * fArray2[2] > 0.0484f) && fArray2[3] == 0.0f && fArray2[4] == 0.0f && fArray2[5] == 0.0f && fArray2[6] == 1.0f) continue;
                throw new IOException("Invalid native arm clearance offset");
            }
        }
        return e2;
    }




    public List<l> Z() {
        return this.q;
    }

    public float E() {
        return this.w;
    }

    public e A() {
        return this.h;
    }

    public e j() {
        return this.Z;
    }

    public e q() {
        return this.U;
    }

    public static final class e {
        private final float[][] N;
        private final float[][] D;
        private final float[][] u;
        private final float[][] Z;

        public e(float[][] fArray, float[][] fArray2, float[][] fArray3, float[][] fArray4) {
            this.N = fArray;
            this.D = fArray2;
            this.u = fArray3;
            this.Z = fArray4;
        }

        public void R(MatrixStack matrixStack, int n2, float f2, int n3) {
            float[][] fArray = switch (n2) {
                case 1 -> this.D;
                case 2 -> this.u;
                case 3 -> this.Z;
                default -> this.N;
            };
            i.d(matrixStack, fArray, this.N[0], n2, f2, n3);
        }

        public void X(MatrixStack matrixStack, int n2, float f2, int n3) {
            float[][] fArray = switch (n2) {
                case 1 -> this.D;
                case 2 -> this.u;
                case 3 -> this.Z;
                default -> this.N;
            };
            float f3 = Math.clamp(f2, 0.0f, 1.0f) * (float)(fArray.length - 1);
            int n4 = (int)f3;
            float f4 = f3 - (float)n4;
            float[] fArray2 = fArray[n4];
            float[] fArray3 = fArray[Math.min(n4 + 1, fArray.length - 1)];
            matrixStack.translate((float)n3 * (fArray2[0] + (fArray3[0] - fArray2[0]) * f4), fArray2[1] + (fArray3[1] - fArray2[1]) * f4, fArray2[2] + (fArray3[2] - fArray2[2]) * f4);
        }




        public float[][] idle() {
            return this.N;
        }

        public float[][] b() {
            return this.D;
        }

        public float[][] L() {
            return this.u;
        }

        public float[][] E() {
            return this.Z;
        }
    }

    public static final class l {
        private final String Z;
        private final float j;
        private final float a;
        private final float c;
        private final float[] o;
        private final float[] A;
        private final float[] C;
        private final int[] k;
        private final boolean u;
        private final float[][] r;
        private final float[][] T;
        private final float[][] K;

        public l(String string, float f2, float f3, float f4, float[] fArray, float[] fArray2, float[] fArray3, int[] nArray, boolean bl, float[][] fArray4, float[][] fArray5, float[][] fArray6) {
            this.Z = string;
            this.j = f2;
            this.a = f3;
            this.c = f4;
            this.o = fArray;
            this.A = fArray2;
            this.C = fArray3;
            this.k = nArray;
            this.u = bl;
            this.r = fArray4;
            this.T = fArray5;
            this.K = fArray6;
        }

        public void L(MatrixStack matrixStack, int n2, float f2, int n3) {
            if (n2 == 0) {
                return;
            }
            float[][] fArray = switch (n2) {
                case 1 -> this.r;
                case 2 -> this.T;
                default -> this.K;
            };
            i.d(matrixStack, fArray, new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f}, n2, f2, n3);
        }




        public String k() {
            return this.Z;
        }

        public float e() {
            return this.j;
        }

        public float L() {
            return this.a;
        }

        public float K() {
            return this.c;
        }

        public float[] T() {
            return this.o;
        }

        public float[] N() {
            return this.A;
        }

        public float[] Q() {
            return this.C;
        }

        public int[] X() {
            return this.k;
        }

        public boolean r() {
            return this.u;
        }

        public float[][] f() {
            return this.r;
        }

        public float[][] O() {
            return this.T;
        }

        public float[][] U() {
            return this.K;
        }
    }
}

