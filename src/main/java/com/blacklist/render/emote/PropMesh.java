/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.emote;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public final class PropMesh {
    public static final int MAGIC = 1280331057;
    public static final int MAX_BYTES = 262144;
    public static final int MAX_VERTICES = 16384;
    public static final int MAX_TRIANGLES = 16384;
    private static final int l = 4;
    private static final int g = 8;
    private static final int r = 32;
    private static final float K = 8.0f;
    private static final float j = (float)Math.cos(Math.toRadians(40.0));
    private static final float[] d = PropMesh.J(0.35f, 0.85f, -0.4f);

    public static Data load(InputStream inputStream) throws IOException {
        int n;
        int n2;
        if (inputStream == null) {
            throw new IOException("Prop mesh missing");
        }
        byte[] byArray = inputStream.readNBytes(262145);
        if (byArray.length > 262144 || byArray.length < 8) {
            throw new IOException("Invalid prop mesh size");
        }
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(byArray, 0, 8));
        if (dataInputStream.readInt() != 1280331057) {
            throw new IOException("Invalid prop mesh header");
        }
        int n3 = dataInputStream.readInt();
        if (n3 < 1 || n3 > 0x100000) {
            throw new IOException("Invalid prop mesh data size");
        }
        byte[] byArray2 = new byte[n3];
        Inflater inflater = new Inflater();
        try {
            int n4;
            inflater.setInput(byArray, 8, byArray.length - 8);
            for (n4 = 0; !(n4 >= n3 || inflater.finished() || (n2 = inflater.inflate(byArray2, n4, n3 - n4)) == 0 && (inflater.needsInput() || inflater.needsDictionary())); n4 += n2) {
            }
            if (n4 != n3 || !inflater.finished() || inflater.getRemaining() != 0) {
                throw new IOException("Prop mesh data is truncated or has trailing data");
            }
        }
        catch (DataFormatException dataFormatException) {
            throw new IOException("Prop mesh data is corrupt", dataFormatException);
        }
        finally {
            inflater.end();
        }
        DataInputStream dataInputStream2 = new DataInputStream(new ByteArrayInputStream(byArray2));
        n2 = dataInputStream2.readUnsignedByte();
        if (n2 < 1 || n2 > 32) {
            throw new IOException("Invalid prop material count");
        }
        Material[] materialArray = new Material[n2];
        for (n = 0; n < n2; ++n) {
            int n5 = dataInputStream2.readUnsignedByte();
            if (n5 > 3 || dataInputStream2.readUnsignedByte() != 0) {
                throw new IOException("Invalid prop material");
            }
            materialArray[n] = new Material(n5, PropMesh.i(dataInputStream2.readFloat()), PropMesh.i(dataInputStream2.readFloat()), PropMesh.i(dataInputStream2.readFloat()), PropMesh.i(dataInputStream2.readFloat()));
        }
        n = dataInputStream2.readUnsignedByte();
        if (n < 1 || n > 4) {
            throw new IOException("Invalid prop part count");
        }
        ArrayList<Part> arrayList = new ArrayList<Part>();
        int n6 = 0;
        for (int i = 0; i < n; ++i) {
            Part part = PropMesh.k(dataInputStream2, materialArray);
            if ((n6 += part.triangles()) > 16384) {
                throw new IOException("Prop mesh exceeds its triangle budget");
            }
            arrayList.add(part);
        }
        if (dataInputStream2.read() != -1) {
            throw new IOException("Unexpected prop mesh trailer");
        }
        return new Data(List.copyOf(arrayList));
    }

    private static Part k(DataInputStream dataInputStream, Material[] materialArray) throws IOException {
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        int n6 = dataInputStream.readUnsignedByte();
        if (n6 > 1) {
            throw new IOException("Invalid prop part flags");
        }
        boolean bl = n6 == 1;
        float[] fArray = new float[3];
        float[] fArray2 = new float[3];
        for (n5 = 0; n5 < 3; ++n5) {
            fArray[n5] = PropMesh.s(dataInputStream.readFloat());
        }
        for (n5 = 0; n5 < 3; ++n5) {
            fArray2[n5] = PropMesh.s(dataInputStream.readFloat()) - fArray[n5];
            if (!(fArray2[n5] < 0.0f)) continue;
            throw new IOException("Invalid prop part bounds");
        }
        if (bl && fArray[0] != 0.0f) {
            throw new IOException("A mirrored prop part must start at x = 0");
        }
        n5 = dataInputStream.readUnsignedShort();
        if (n5 < 3 || n5 > 16384) {
            throw new IOException("Invalid prop vertex count");
        }
        int[][] nArray = new int[3][n5];
        for (int i = 0; i < 3; ++i) {
            n4 = 0;
            for (n3 = 0; n3 < n5; ++n3) {
                nArray[i][n3] = n4 = n4 + dataInputStream.readShort() & 0xFFFF;
            }
        }
        float[] fArray3 = new float[n5 * 3];
        for (n4 = 0; n4 < n5; ++n4) {
            for (n3 = 0; n3 < 3; ++n3) {
                fArray3[n4 * 3 + n3] = fArray[n3] + (float)nArray[n3][n4] / 65535.0f * fArray2[n3];
            }
        }
        n4 = dataInputStream.readUnsignedShort();
        if (n4 < 1 || n4 > 16384) {
            throw new IOException("Invalid prop triangle count");
        }
        int[] nArray2 = new int[n4 * 3];
        int n7 = 0;
        for (int i = 0; i < n4; ++i) {
            n2 = n7 + dataInputStream.readShort();
            int n8 = n2 + dataInputStream.readShort();
            n = n2 + dataInputStream.readShort();
            for (int n9 : new int[]{n2, n8, n}) {
                if (n9 >= 0 && n9 < n5) continue;
                throw new IOException("Prop triangle index out of range");
            }
            nArray2[i * 3] = n2;
            nArray2[i * 3 + 1] = n8;
            nArray2[i * 3 + 2] = n;
            n7 = n2;
        }
        int[] nArray3 = new int[n4];
        for (n2 = 0; n2 < n4; ++n2) {
            nArray3[n2] = dataInputStream.readUnsignedByte();
            if (nArray3[n2] < materialArray.length) continue;
            throw new IOException("Prop triangle material out of range");
        }
        n2 = dataInputStream.readUnsignedByte();
        if (n2 < 1 || n2 > 8) {
            throw new IOException("Invalid prop instance count");
        }
        float[][] fArray4 = new float[n2][4];
        for (n = 0; n < n2; ++n) {
            int n10;
            for (n10 = 0; n10 < 3; ++n10) {
                fArray4[n][n10] = PropMesh.s(dataInputStream.readFloat());
            }
            n10 = dataInputStream.readUnsignedByte();
            if (n10 > 1) {
                throw new IOException("Invalid prop instance flags");
            }
            fArray4[n][3] = n10;
        }
        return PropMesh.y(fArray3, nArray2, nArray3, materialArray, bl, fArray4);
    }

    private static Part y(float[] fArray, int[] nArray, int[] nArray2, Material[] materialArray, boolean bl, float[][] fArray2) throws IOException {
        int n = fArray.length / 3;
        int n2 = nArray2.length;
        int n3 = bl ? 2 : 1;
        int n4 = fArray2.length * n3 * n2 * 3;
        float[] fArray3 = new float[n4 * 5];
        int[] nArray3 = new int[n4];
        int n5 = 0;
        for (int i = 0; i < fArray2.length; ++i) {
            for (int j = 0; j < n3; ++j) {
                boolean bl2 = j == 1 != (fArray2[i][3] == 1.0f);
                float f = bl2 ? -1.0f : 1.0f;
                for (int k = 0; k < n2; ++k) {
                    Material material = materialArray[nArray2[k]];
                    for (int i2 = 0; i2 < 3; ++i2) {
                        int n6 = nArray[k * 3 + (bl2 ? (3 - i2) % 3 : i2)];
                        float f2 = fArray[n6 * 3];
                        float f3 = fArray[n6 * 3 + 1];
                        float f4 = fArray[n6 * 3 + 2];
                        int n7 = n5 * 5;
                        fArray3[n7] = f2 * f + fArray2[i][0];
                        fArray3[n7 + 1] = f3 + fArray2[i][1];
                        fArray3[n7 + 2] = f4 + fArray2[i][2];
                        float f5 = switch (material.kind) {
                            case 1 -> f4;
                            case 2 -> f4;
                            case 3 -> f2;
                            default -> 0.0f;
                        };
                        float f6 = switch (material.kind) {
                            case 1 -> f3;
                            case 2 -> f2;
                            case 3 -> f3;
                            default -> 0.0f;
                        };
                        float f7 = material.a * f5 + material.b;
                        float f8 = material.c * f6 + material.d;
                        if (!(f7 >= -1.0E-4f && f7 <= 1.0001f && f8 >= -1.0E-4f && f8 <= 1.0001f)) {
                            throw new IOException("Prop texture coordinate outside the atlas");
                        }
                        fArray3[n7 + 3] = Math.clamp(f7, 0.0f, 1.0f);
                        fArray3[n7 + 4] = Math.clamp(f8, 0.0f, 1.0f);
                        boolean bl3 = j == 1 && f2 == 0.0f;
                        nArray3[n5] = (i * n3 + (bl3 ? 0 : j)) * n + n6;
                        ++n5;
                    }
                }
            }
        }
        return new Part(fArray3, PropMesh.f(fArray3, nArray3));
    }

    private static int[] f(float[] fArray, int[] nArray) {
        float f;
        float f2;
        float f3;
        float f4;
        int n2;
        int n3;
        int n4 = nArray.length / 3;
        float[] fArray2 = new float[n4 * 3];
        HashMap<Integer, List> hashMap = new HashMap<Integer, List>();
        for (int i = 0; i < n4; ++i) {
            n3 = i * 15;
            int n5 = n3 + 5;
            n2 = n3 + 10;
            f4 = fArray[n5] - fArray[n3];
            f3 = fArray[n5 + 1] - fArray[n3 + 1];
            f2 = fArray[n5 + 2] - fArray[n3 + 2];
            float f5 = fArray[n2] - fArray[n3];
            f = fArray[n2 + 1] - fArray[n3 + 1];
            float f6 = fArray[n2 + 2] - fArray[n3 + 2];
            fArray2[i * 3] = f3 * f6 - f2 * f;
            fArray2[i * 3 + 1] = f2 * f5 - f4 * f6;
            fArray2[i * 3 + 2] = f4 * f - f3 * f5;
            for (int j = 0; j < 3; ++j) {
                hashMap.computeIfAbsent(nArray[i * 3 + j], n -> new ArrayList()).add(i);
            }
        }
        int[] nArray2 = new int[nArray.length];
        for (n3 = 0; n3 < n4; ++n3) {
            float[] fArray3 = PropMesh.J(fArray2[n3 * 3], fArray2[n3 * 3 + 1], fArray2[n3 * 3 + 2]);
            for (n2 = 0; n2 < 3; ++n2) {
                f4 = 0.0f;
                f3 = 0.0f;
                f2 = 0.0f;
                java.util.Iterator<Integer> object = ((List)hashMap.get(nArray[n3 * 3 + n2])).iterator();
                while (object.hasNext()) {
                    int n6 = object.next();
                    float[] fArray4 = PropMesh.J(fArray2[n6 * 3], fArray2[n6 * 3 + 1], fArray2[n6 * 3 + 2]);
                    if (fArray4[0] * fArray3[0] + fArray4[1] * fArray3[1] + fArray4[2] * fArray3[2] < j) continue;
                    f4 += fArray2[n6 * 3];
                    f3 += fArray2[n6 * 3 + 1];
                    f2 += fArray2[n6 * 3 + 2];
                }
                float[] normal = PropMesh.J(f4, f3, f2);
                f = 0.5f + 0.38f * Math.max(0.0f, (normal[0] * d[0] + normal[1] * d[1] + normal[2] * d[2])) + 0.12f * (0.5f + 0.5f * normal[1]);
                int n7 = Math.round(255.0f * Math.min(1.0f, f));
                nArray2[n3 * 3 + n2] = 0xFF000000 | n7 << 16 | n7 << 8 | n7;
            }
        }
        return nArray2;
    }

    private static float[] J(float f, float f2, float f3) {
        float[] fArray;
        float f4 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
        if (f4 < 1.0E-12f) {
            float[] fArray2 = new float[3];
            fArray2[0] = 0.0f;
            fArray2[1] = 1.0f;
            fArray = fArray2;
            fArray2[2] = 0.0f;
        } else {
            float[] fArray3 = new float[3];
            fArray3[0] = f / f4;
            fArray3[1] = f2 / f4;
            fArray = fArray3;
            fArray3[2] = f3 / f4;
        }
        return fArray;
    }

    private static float i(float f) throws IOException {
        if (!Float.isFinite(f)) {
            throw new IOException("Prop mesh value is not finite");
        }
        return f;
    }

    private static float s(float f) throws IOException {
        if (!Float.isFinite(f) || Math.abs(f) > 8.0f) {
            throw new IOException("Prop mesh coordinate out of range");
        }
        return f;
    }

    private PropMesh() {
    }

    private record Material(int kind, float a, float b, float c, float d) {
    }

    public record Part(float[] vertices, int[] colors) {
        public int triangles() {
            return this.colors.length / 3;
        }
    }

    public record Data(List<Part> parts) {
        public int triangles() {
            return this.parts.stream().mapToInt(Part::triangles).sum();
        }
    }
}

