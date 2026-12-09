package com.blacklist.render;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/** Compact, bounded two-weight mesh converted from the user-supplied Cillops models. */
public final class CillopsMesh {
    public record Bone(String name, int parent, float x, float y, float z) {}

    public final Bone[] bones;
    public final float[] positions, uv, weights;
    public final int[] boneA, boneB, indices;
    public final float minY, height;

    private CillopsMesh(Bone[] bones, float[] positions, float[] uv, float[] weights,
                        int[] boneA, int[] boneB, int[] indices, float minY, float height) {
        this.bones = bones; this.positions = positions; this.uv = uv; this.weights = weights;
        this.boneA = boneA; this.boneB = boneB; this.indices = indices;
        this.minY = minY; this.height = height;
    }

    public static CillopsMesh read(InputStream input) throws IOException {
        if (input == null) throw new IOException("Missing character mesh");
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(input))) {
            if (in.readInt() != 0x42334431) throw new IOException("Invalid character mesh header");
            int boneCount = in.readInt(), count = in.readInt(), indexCount = in.readInt();
            if (boneCount < 1 || boneCount > 512 || count < 3 || count > 100000
                    || indexCount < 3 || indexCount > 600000 || indexCount % 3 != 0)
                throw new IOException("Invalid character mesh dimensions");
            Bone[] bones = new Bone[boneCount + 1];
            bones[0] = new Bone("root", 0, 0, 0, 0);
            for (int i = 1; i <= boneCount; i++) {
                String name = in.readUTF();
                int parent = in.readUnsignedShort();
                float x = finite(in.readFloat()), y = finite(in.readFloat()), z = finite(in.readFloat());
                if (name.length() > 1024 || parent >= i) throw new IOException("Invalid bone hierarchy");
                bones[i] = new Bone(name, parent, x, y, z);
            }
            float[] pos = new float[count * 3], uv = new float[count * 2], weights = new float[count];
            int[] boneA = new int[count], boneB = new int[count];
            float minY = Float.POSITIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
            for (int i = 0; i < count; i++) {
                for (int j = 0; j < 3; j++) pos[i * 3 + j] = finite(in.readFloat());
                minY = Math.min(minY, pos[i * 3 + 1]);
                maxY = Math.max(maxY, pos[i * 3 + 1]);
                uv[i * 2] = finite(in.readFloat()); uv[i * 2 + 1] = finite(in.readFloat());
                boneA[i] = in.readUnsignedShort(); boneB[i] = in.readUnsignedShort();
                weights[i] = finite(in.readFloat());
                if (boneA[i] > boneCount || boneB[i] > boneCount || weights[i] < 0 || weights[i] > 1)
                    throw new IOException("Invalid vertex weights");
            }
            int[] indices = new int[indexCount];
            for (int i = 0; i < indexCount; i++) {
                indices[i] = in.readInt();
                if (indices[i] < 0 || indices[i] >= count) throw new IOException("Invalid vertex index");
            }
            if (in.read() != -1 || maxY - minY < 0.001f) throw new IOException("Invalid character mesh extent");
            return new CillopsMesh(bones, pos, uv, weights, boneA, boneB, indices, minY, maxY - minY);
        }
    }

    private static float finite(float value) throws IOException {
        if (!Float.isFinite(value) || Math.abs(value) > 100000) throw new IOException("Invalid mesh value");
        return value;
    }
}
