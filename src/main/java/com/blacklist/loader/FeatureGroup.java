/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.FeatureManifest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class FeatureGroup
implements AutoCloseable {
    private final FeatureManifest J;
    private final FeatureManifest.Group B;
    private final Map<String, SealedItem> A;
    private final Map<String, SealedItem> j;
    private final GroupClassLoader n;
    private final byte[] p;
    private boolean K;

    private FeatureGroup(FeatureManifest featureManifest, FeatureManifest.Group group, ClassLoader classLoader, byte[] byArray, Map<String, SealedItem> map, Map<String, SealedItem> map2) {
        this.J = featureManifest;
        this.B = group;
        this.p = (byte[])byArray.clone();
        this.A = map;
        this.j = map2;
        this.n = new GroupClassLoader(classLoader, Set.copyOf(map.keySet()));
    }

    public static FeatureGroup read(FeatureManifest featureManifest, String string, ClassLoader classLoader, byte[] byArray, InputStream inputStream) throws IOException {
        Objects.requireNonNull(classLoader);
        if (byArray.length != 32) {
            throw new IOException("Invalid feature content key size");
        }
        FeatureManifest.Group group = featureManifest.group(string);
        HashMap<String, SealedItem> hashMap = new HashMap<String, SealedItem>();
        HashMap<String, SealedItem> hashMap2 = new HashMap<String, SealedItem>();
        MessageDigest messageDigest = FeatureGroup.g();
        int n = 0;
        for (FeatureManifest.Item item : group.items()) {
            byte[] byArray2 = inputStream.readNBytes(item.sealedBytes());
            if (byArray2.length != item.sealedBytes()) {
                throw new IOException("Truncated feature item");
            }
            if (!HexFormat.of().formatHex(messageDigest.digest(byArray2)).equals(item.sha256())) {
                throw new IOException("Feature item ciphertext digest mismatch");
            }
            ByteBuffer byteBuffer = ByteBuffer.wrap(byArray2);
            if (byteBuffer.getLong() != 0L || byteBuffer.getInt() != n) {
                throw new IOException("Invalid feature item nonce");
            }
            SealedItem sealedItem = new SealedItem(item, byArray2, n++);
            (item.kind().equals("class") ? hashMap : hashMap2).put(item.id(), sealedItem);
        }
        if (inputStream.read() != -1) {
            throw new IOException("Trailing feature group bytes");
        }
        return new FeatureGroup(featureManifest, group, classLoader, byArray, hashMap, hashMap2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public <T> T createFactory(Class<T> clazz) throws IOException, ReflectiveOperationException {
        Object object = this;
        synchronized (object) {
            this.S();
        }
        object = this.n.loadClass(this.B.factoryClass());
        return ((Class)object).asSubclass(clazz).getConstructor(new Class[0]).newInstance(new Object[0]);
    }

    String id() {
        return this.B.id();
    }

    public <T> T readAsset(String string, AssetReader<T> assetReader) throws IOException {
        byte[] byArray = this.e(this.j, string);
        try {
            T t;
            try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byArray);){
                t = assetReader.read(byteArrayInputStream);
            }
            return t;
        }
        finally {
            Arrays.fill(byArray, (byte)0);
        }
    }

    private synchronized byte[] e(Map<String, SealedItem> map, String string) throws IOException {
        this.S();
        SealedItem sealedItem = map.get(string);
        if (sealedItem == null) {
            throw new IOException("Feature item absent from the signed manifest");
        }
        byte[] byArray = sealedItem.bytes();
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(2, (Key)new SecretKeySpec(this.p, "AES"), new GCMParameterSpec(128, byArray, 0, 12));
            cipher.updateAAD(this.J.itemContext(this.B, sealedItem.ordinal(), sealedItem.descriptor()));
            return cipher.doFinal(byArray, 12, byArray.length - 12);
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new IOException("Feature item authentication failed", generalSecurityException);
        }
    }

    private void S() throws IOException {
        if (this.K) {
            throw new IOException("Feature group is closed");
        }
    }

    @Override
    public synchronized void close() {
        this.K = true;
        Arrays.fill(this.p, (byte)0);
        this.A.clear();
        this.j.clear();
    }

    private static MessageDigest g() {
        try {
            return MessageDigest.getInstance("SHA-256");
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException("JVM is missing SHA-256", noSuchAlgorithmException);
        }
    }

    private final class GroupClassLoader
    extends ClassLoader {
        private final Set<String> T;

        GroupClassLoader(ClassLoader classLoader, Set<String> set) {
            super(classLoader);
            this.T = set;
        }

        @Override
        protected Class<?> loadClass(String string, boolean bl) throws ClassNotFoundException {
            Class<?> clazz = super.loadClass(string, bl);
            if (this.T.contains(string) && clazz.getClassLoader() != this) {
                // Blacklist build: packaged classpath classes are authoritative
                // (this repository compiles the same feature sources into the
                // jar); the sealed copies stay bundled only so the signed
                // manifest and per-item digests keep verifying. Prefer parent.
                return clazz;
            }
            return clazz;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        protected Class<?> findClass(String string) throws ClassNotFoundException {
            byte[] byArray;
            try {
                byArray = FeatureGroup.this.e(FeatureGroup.this.A, string);
            }
            catch (IOException iOException) {
                throw new ClassNotFoundException("Unable to open feature class: " + string, iOException);
            }
            try {
                if (byArray.length < 8) {
                    throw new ClassFormatError("Truncated feature class");
                }
                ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
                if (byteBuffer.getInt() != -889275714) {
                    throw new ClassFormatError("Invalid feature class header");
                }
                int n = Short.toUnsignedInt(byteBuffer.getShort());
                int n2 = Short.toUnsignedInt(byteBuffer.getShort());
                if (n != 0 || n2 < 45 || n2 > Runtime.version().feature() + 44) {
                    throw new UnsupportedClassVersionError("Unsupported feature class file version: " + n2 + "." + n);
                }
                Class<?> clazz = this.defineClass(string, byArray, 0, byArray.length);
                return clazz;
            }
            finally {
                Arrays.fill(byArray, (byte)0);
            }
        }
    }

    private record SealedItem(FeatureManifest.Item descriptor, byte[] bytes, int ordinal) {
    }

    @FunctionalInterface
    public static interface AssetReader<T> {
        public T read(InputStream var1) throws IOException;
    }
}

