/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.account.SystemAccountProtection;
import com.blacklist.account.TokenLogin;
import com.blacklist.proxy.ProxySettings;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.channels.spi.AbstractInterruptibleChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AccountVault
implements AutoCloseable {
    private static final byte[] k = "BLKLST02".getBytes(StandardCharsets.US_ASCII);
    private static final int F = 12;
    private static final int W = 4096;
    public static final int MAX_ACCOUNTS = 32;
    public static final int MAX_PROXIES = 32;
    public static final int MAX_BYTES = 0x200000;
    private final Path Z;
    private final Protection i;
    private byte[] L;
    private byte[] r;
    private byte[] b;
    private final LinkedHashMap<UUID, Entry> e = new LinkedHashMap();
    private final LinkedHashMap<UUID, ProxySettings> S = new LinkedHashMap();
    private UUID X;

    public AccountVault(Path path) {
        this(path, new SystemAccountProtection());
    }

    public AccountVault(Path path, Protection protection) {
        this.Z = path.toAbsolutePath().normalize().resolve("microsoft-accounts.v2.vault");
        this.i = Objects.requireNonNull(protection);
    }

    public boolean exists() {
        return Files.exists(this.Z, LinkOption.NOFOLLOW_LINKS);
    }

    public boolean legacyExists() {
        return Files.exists(this.Z.resolveSibling("microsoft-accounts.vault"), LinkOption.NOFOLLOW_LINKS);
    }

    public synchronized boolean unlocked() {
        return this.L != null;
    }

    public synchronized List<Entry> entries() {
        return List.copyOf(this.e.values());
    }

    public synchronized Entry entry(UUID uUID) {
        return this.e.get(uUID);
    }

    public synchronized List<ProxySettings> proxies() {
        return List.copyOf(this.S.values());
    }

    public synchronized ProxySettings activeProxy() {
        return this.X == null ? null : this.S.get(this.X);
    }

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public synchronized void open() throws IOException {
        byte[] byArray;
        block20: {
            this.close();
            byte[] byArray2 = null;
            byArray = null;
            try {
                this.o();
                if (!this.exists()) {
                    byArray2 = AccountVault.n(32);
                    this.r = this.i.protect(byArray2);
                    if (this.r.length < 2) throw new Failure("System account encryption returned an invalid key.");
                    if (this.r.length > 4096) {
                        throw new Failure("System account encryption returned an invalid key.");
                    }
                    this.y(byArray2, this.r, new LinkedHashMap<UUID, Entry>(), new LinkedHashMap<UUID, ProxySettings>(), null);
                } else {
                    Object object;
                    Record record;
                    JsonObject jsonObject;
                    byte[] byArray3 = this.V();
                    if (byArray3.length < k.length + 4 + 12 + 18) throw new Failure("Unrecognized account vault. Original file retained.");
                    if (!Arrays.equals(k, Arrays.copyOf(byArray3, k.length))) {
                        throw new Failure("Unrecognized account vault. Original file retained.");
                    }
                    int n = ByteBuffer.wrap(byArray3, k.length, 4).getInt();
                    int n2 = k.length + 4 + n + 12;
                    if (n < 2) throw new Failure("Damaged account vault. Original file retained.");
                    if (n > 4096) throw new Failure("Damaged account vault. Original file retained.");
                    if (n2 > byArray3.length - 16) {
                        throw new Failure("Damaged account vault. Original file retained.");
                    }
                    this.r = Arrays.copyOfRange(byArray3, k.length + 4, k.length + 4 + n);
                    byArray2 = this.i.unprotect(this.r);
                    if (byArray2.length != 32) {
                        throw new Failure("System account key is unavailable. Original file retained.");
                    }
                    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                    cipher.init(2, (Key)new SecretKeySpec(byArray2, "AES"), new GCMParameterSpec(128, byArray3, n2 - 12, 12));
                    cipher.updateAAD(byArray3, 0, n2);
                    byArray = cipher.doFinal(byArray3, n2, byArray3.length - n2);
                    JsonObject jsonObject2 = JsonParser.parseString((String)new String(byArray, StandardCharsets.UTF_8)).getAsJsonObject();
                    if (jsonObject2.get("schema").getAsInt() != 1) {
                        throw new Failure("Unsupported account vault. Original file retained.");
                    }
                    JsonArray jsonArray = jsonObject2.getAsJsonArray("accounts");
                    if (jsonArray.size() > 32) {
                        throw new Failure("Too many saved accounts.");
                    }
                    for (JsonElement object2 : jsonArray) {
                        jsonObject = object2.getAsJsonObject();
                        record = new Entry(UUID.fromString(jsonObject.get("id").getAsString()), jsonObject.get("name").getAsString(), jsonObject.getAsJsonObject("authentication"));
                        if (this.e.putIfAbsent(((Entry)record).id(), (Entry)record) == null) continue;
                        throw new Failure("Duplicate saved account. Original file retained.");
                    }
                    if (jsonObject2.has("proxies")) {
                        java.util.Iterator<JsonElement> object2;
                        object = jsonObject2.getAsJsonArray("proxies");
                        if (object.size() > 32) {
                            throw new Failure("Too many saved proxies.");
                        }
                        object2 = object.iterator();
                        while (object2.hasNext()) {
                            jsonObject = (JsonElement)object2.next();
                            record = ProxySettings.fromJson(jsonObject.getAsJsonObject());
                            if (this.S.putIfAbsent(((ProxySettings)record).id(), (ProxySettings)record) == null) continue;
                            throw new Failure("Duplicate saved proxy. Original file retained.");
                        }
                    }
                    if (jsonObject2.has("activeProxy")) {
                        object = UUID.fromString(jsonObject2.get("activeProxy").getAsString());
                        this.X = this.S.containsKey(object) ? object : null;
                    }
                    this.b = AccountVault.C(byArray3);
                }
                this.L = byArray2;
                byArray2 = null;
                if (byArray2 == null) break block20;
            }
            catch (AEADBadTagException aEADBadTagException) {
                try {
                    this.close();
                    throw new Failure("Saved accounts could not be verified. Original file retained.");
                }
                catch (RuntimeException | GeneralSecurityException exception) {
                        this.close();
                        throw new Failure("Could not open the account vault. Original file retained.");
                    }
                    catch (IOException iOException) {
                        this.close();
                        throw iOException;
                    }
                catch (Throwable throwable) {
                    if (byArray2 != null) {
                        Arrays.fill(byArray2, (byte)0);
                    }
                    if (byArray == null) throw throwable;
                    Arrays.fill(byArray, (byte)0);
                    throw throwable;
                }
            }
            Arrays.fill(byArray2, (byte)0);
        }
        if (byArray == null) return;
        Arrays.fill(byArray, (byte)0);
    }

    public synchronized void put(Entry entry) throws IOException {
        this.Q();
        LinkedHashMap<UUID, Entry> linkedHashMap = new LinkedHashMap<UUID, Entry>(this.e);
        linkedHashMap.put(entry.id(), entry);
        if (linkedHashMap.size() > 32) {
            throw new Failure("The account list is full (32 accounts).");
        }
        this.y(this.L, this.r, linkedHashMap, this.S, this.X);
        this.e.clear();
        this.e.putAll(linkedHashMap);
    }

    public synchronized void remove(UUID uUID) throws IOException {
        this.Q();
        LinkedHashMap<UUID, Entry> linkedHashMap = new LinkedHashMap<UUID, Entry>(this.e);
        linkedHashMap.remove(uUID);
        this.y(this.L, this.r, linkedHashMap, this.S, this.X);
        this.e.clear();
        this.e.putAll(linkedHashMap);
    }

    public synchronized void putProxy(ProxySettings proxySettings, boolean bl) throws IOException {
        this.Q();
        LinkedHashMap<UUID, ProxySettings> linkedHashMap = new LinkedHashMap<UUID, ProxySettings>(this.S);
        linkedHashMap.put(proxySettings.id(), proxySettings);
        if (linkedHashMap.size() > 32) {
            throw new Failure("The proxy list is full (32 proxies).");
        }
        UUID uUID = bl ? proxySettings.id() : this.X;
        this.y(this.L, this.r, this.e, linkedHashMap, uUID);
        this.S.clear();
        this.S.putAll(linkedHashMap);
        this.X = uUID;
    }

    public synchronized void removeProxy(UUID uUID) throws IOException {
        this.Q();
        LinkedHashMap<UUID, ProxySettings> linkedHashMap = new LinkedHashMap<UUID, ProxySettings>(this.S);
        linkedHashMap.remove(uUID);
        UUID uUID2 = uUID.equals(this.X) ? null : this.X;
        this.y(this.L, this.r, this.e, linkedHashMap, uUID2);
        this.S.clear();
        this.S.putAll(linkedHashMap);
        this.X = uUID2;
    }

    public synchronized void selectProxy(UUID uUID) throws IOException {
        this.Q();
        if (uUID != null && !this.S.containsKey(uUID)) {
            throw new Failure("That proxy is no longer saved. Reopen the list.");
        }
        this.y(this.L, this.r, this.e, this.S, uUID);
        this.X = uUID;
    }

    public synchronized void archive() throws IOException {
        this.o();
        if (!Files.isRegularFile(this.Z, LinkOption.NOFOLLOW_LINKS)) {
            throw new Failure("No regular account vault is available to archive.");
        }
        Path path = this.Z.resolveSibling(String.valueOf(this.Z.getFileName()) + ".lock");
        try (FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
             FileLock fileLock = fileChannel.tryLock();){
            if (fileLock == null) {
                throw new Failure("Another Minecraft instance is saving accounts. Retry later.");
            }
            AccountVault.V(path, false);
            Path path2 = this.Z.resolveSibling("microsoft-accounts.recovery-" + String.valueOf(UUID.randomUUID()) + ".vault");
            Files.move(this.Z, path2, StandardCopyOption.ATOMIC_MOVE);
            this.close();
        }
        catch (OverlappingFileLockException overlappingFileLockException) {
            throw new Failure("Another account save is active. Retry later.");
        }
    }

    private void Q() throws IOException {
        if (this.L == null) {
            throw new Failure("Saved accounts are unavailable. Choose Retry.");
        }
    }

    private void o() throws IOException {
        for (Path path = this.Z.getParent(); path != null; path = path.getParent()) {
            if (!Files.isSymbolicLink(path)) continue;
            throw new Failure("Account storage cannot use symbolic links.");
        }
        Files.createDirectories(this.Z.getParent(), new FileAttribute[0]);
        AccountVault.V(this.Z.getParent(), true);
    }

    private byte[] V() throws IOException {
        if (!Files.isRegularFile(this.Z, LinkOption.NOFOLLOW_LINKS) || Files.size(this.Z) > 0x200000L) {
            throw new Failure("Account vault is not a bounded regular file. Original file retained.");
        }
        try (InputStream inputStream = Files.newInputStream(this.Z, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS);){
            byte[] byArray = inputStream.readNBytes(0x200001);
            if (byArray.length > 0x200000) {
                throw new Failure("Account vault is too large.");
            }
            byte[] byArray2 = byArray;
            return byArray2;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void y(byte[] byArray, byte[] byArray2, Map<UUID, Entry> map, Map<UUID, ProxySettings> map2, UUID uUID) throws IOException {
        byte[] byArray3;
        Object object;
        Object object2;
        Object object3;
        this.o();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("schema", (Number)1);
        JsonArray jsonArray = new JsonArray();
        for (Entry object52 : map.values()) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("id", object52.id().toString());
            jsonObject2.addProperty("name", object52.name());
            jsonObject2.add("authentication", (JsonElement)object52.authentication());
            jsonArray.add((JsonElement)jsonObject2);
        }
        jsonObject.add("accounts", (JsonElement)jsonArray);
        if (!map2.isEmpty()) {
            object3 = new JsonArray();
            for (ProxySettings proxySettings : map2.values()) {
                object3.add((JsonElement)proxySettings.json());
            }
            jsonObject.add("proxies", (JsonElement)object3);
        }
        if (uUID != null) {
            jsonObject.addProperty("activeProxy", uUID.toString());
        }
        object3 = jsonObject.toString().getBytes(StandardCharsets.UTF_8);
        try {
            byte[] byArray4 = ByteBuffer.allocate(k.length + 4 + byArray2.length + 12).put(k).putInt(byArray2.length).put(byArray2).put(AccountVault.n(12)).array();
            object2 = Cipher.getInstance("AES/GCM/NoPadding");
            ((Cipher)object2).init(1, (Key)new SecretKeySpec(byArray, "AES"), new GCMParameterSpec(128, byArray4, byArray4.length - 12, 12));
            ((Cipher)object2).updateAAD(byArray4);
            object = ((Cipher)object2).doFinal((byte[])object3);
            byArray3 = ByteBuffer.allocate(byArray4.length + ((byte[])object).length).put(byArray4).put((byte[])object).array();
            if (byArray3.length > 0x200000) {
                throw new Failure("Account vault is too large.");
            }
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new Failure("Account encryption failed.");
        }
        finally {
            Arrays.fill((byte[])object3, (byte)0);
        }
        Path path = this.Z.resolveSibling(String.valueOf(this.Z.getFileName()) + ".lock");
        if (Files.isSymbolicLink(path)) {
            throw new Failure("Unsafe account lock file.");
        }
        try {
            object2 = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
            try {
                object = ((FileChannel)object2).tryLock();
                try {
                    if (object == null) {
                        throw new Failure("Another Minecraft instance is saving accounts. Retry later.");
                    }
                    AccountVault.V(path, false);
                    if (this.b == null ? this.exists() : !this.exists() || !MessageDigest.isEqual(this.b, AccountVault.C(this.V()))) {
                        throw new Failure("Saved accounts changed in another instance. Close this list and retry.");
                    }
                    Path path2 = Files.createTempFile(this.Z.getParent(), "accounts-", ".tmp", new FileAttribute[0]);
                    try {
                        AccountVault.V(path2, false);
                        try (FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);){
                            ByteBuffer byteBuffer = ByteBuffer.wrap(byArray3);
                            while (byteBuffer.hasRemaining()) {
                                fileChannel.write(byteBuffer);
                            }
                            fileChannel.force(true);
                        }
                        if (this.b == null) {
                            Files.createLink(this.Z, path2);
                        } else {
                            Files.move(path2, this.Z, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                        }
                        this.b = AccountVault.C(byArray3);
                    }
                    finally {
                        Files.deleteIfExists(path2);
                    }
                }
                finally {
                    if (object != null) {
                        ((FileLock)object).close();
                    }
                }
            }
            finally {
                if (object2 != null) {
                    ((AbstractInterruptibleChannel)object2).close();
                }
            }
        }
        catch (OverlappingFileLockException overlappingFileLockException) {
            throw new Failure("Another account save is active. Retry later.");
        }
    }

    private static byte[] n(int n) {
        byte[] byArray = new byte[n];
        new SecureRandom().nextBytes(byArray);
        return byArray;
    }

    private static byte[] C(byte[] byArray) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(byArray);
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException(noSuchAlgorithmException);
        }
    }

    private static void V(Path path, boolean bl) throws IOException {
        try {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString(bl ? "rwx------" : "rw-------"));
        }
        catch (UnsupportedOperationException unsupportedOperationException) {
            // empty catch block
        }
    }

    @Override
    public synchronized void close() {
        if (this.L != null) {
            Arrays.fill(this.L, (byte)0);
        }
        this.b = null;
        this.r = null;
        this.L = null;
        this.e.clear();
        this.S.clear();
        this.X = null;
    }

    public static interface Protection {
        public byte[] protect(byte[] var1) throws IOException;

        public byte[] unprotect(byte[] var1) throws IOException;
    }

    public record Entry(UUID id, String name, JsonObject authentication) {
        public Entry {
            Objects.requireNonNull(id);
            if (name == null || !name.matches("[A-Za-z0-9_]{1,16}")) {
                throw new IllegalArgumentException("Invalid Minecraft name");
            }
            if ((authentication = Objects.requireNonNull(authentication).deepCopy()).toString().length() > 65536) {
                throw new IllegalArgumentException("Account state too large");
            }
        }

        public JsonObject authentication() {
            return this.authentication.deepCopy();
        }

        public boolean token() {
            return TokenLogin.saved(this.authentication);
        }

        public Instant tokenExpiry() {
            return TokenLogin.expiresAt(this.authentication);
        }

        @Override
        public String toString() {
            return "Saved Minecraft account";
        }
    }

    public static final class Failure
    extends IOException {
        public Failure(String string) {
            super(string);
        }
    }
}

