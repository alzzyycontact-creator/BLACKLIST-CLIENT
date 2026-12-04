/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ServerInfo
 */
package com.blacklist.discord;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.discord.DiscordAccount;
import com.blacklist.discord.DiscordIpc;
import com.blacklist.discord.DiscordLink;
import com.blacklist.platform.ClientVersion;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.nio.channels.ByteChannel;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public final class DiscordPresence
implements AutoCloseable {
    public static final String APPLICATION_ID = "1491537245591572480";
    static final String NAME = "Blacklist Client";
    static final String WEBSITE = "https://blacklistclient.invalid";
    static final String LOGO = "https://blacklistclient.invalid/logo.png";
    static final String MENUS = "In the menus";
    static final String SINGLEPLAYER = "Singleplayer";
    static final String REALMS = "Realms";
    static final String LAN = "LAN world";
    static final String MULTIPLAYER = "Multiplayer";
    private static final int u = 64;
    private static final long d = TimeUnit.SECONDS.toNanos(10L);
    private final Object V = new Object();
    private final List<String> p;
    private final Connector I;
    private final Consumer<String> O;
    private final long l;
    private final long Q;
    private final long s = System.currentTimeMillis() / 1000L;
    private final ScheduledExecutorService T = Executors.newSingleThreadScheduledExecutor(runnable -> Thread.ofPlatform().daemon().name("Blacklist-Discord-Guard").unstarted(runnable));
    private volatile boolean e;
    private volatile boolean z;
    private volatile long X;
    private volatile String h = "In the menus";
    private volatile Session L;
    private Thread Z;
    private int c = -1;
    private ServerInfo U;
    private String v;

    public DiscordPresence(boolean bl) {
        this(DiscordIpc.endpoints(System.getProperty("os.name", ""), System.getenv()), DiscordIpc::open, string -> BlacklistLog.info("Discord", string, new Object[0]), 15000L, 5000L);
        this.setEnabled(bl);
    }

    DiscordPresence(List<String> list, Connector connector, Consumer<String> consumer, long l, long l2) {
        this.p = List.copyOf(list);
        this.I = connector;
        this.O = consumer;
        this.l = l;
        this.Q = TimeUnit.MILLISECONDS.toNanos(l2);
    }

    public void setLocation(String string) {
        if (string != null && !string.isEmpty()) {
            this.h = string;
        }
    }

    public void follow(MinecraftClient minecraftClient) {
        ServerInfo serverInfo = minecraftClient.getCurrentServerEntry();
        boolean bl = minecraftClient.world != null;
        boolean bl2 = minecraftClient.isIntegratedServerRunning();
        String string = serverInfo == null ? null : serverInfo.address;
        int n = (bl ? 1 : 0) | (bl2 ? 2 : 0);
        if (n == this.c && serverInfo == this.U && Objects.equals(string, this.v)) {
            return;
        }
        this.c = n;
        this.U = serverInfo;
        this.v = string;
        this.setLocation(DiscordPresence.location(bl, bl2, serverInfo != null && serverInfo.isRealm(), serverInfo != null && serverInfo.isLocal(), string));
    }

    public static String location(boolean bl, boolean bl2, boolean bl3, boolean bl4, String string) {
        if (!bl) {
            return MENUS;
        }
        if (bl2) {
            return SINGLEPLAYER;
        }
        if (bl3) {
            return REALMS;
        }
        if (bl4) {
            return LAN;
        }
        return DiscordPresence.host(string);
    }

    static String host(String string) {
        if (string == null) {
            return MULTIPLAYER;
        }
        String string2 = string.strip().toLowerCase(Locale.ROOT);
        if (string2.startsWith("[") || string2.indexOf(58) != string2.lastIndexOf(58)) {
            return MULTIPLAYER;
        }
        int n = string2.indexOf(58);
        if (n >= 0) {
            string2 = string2.substring(0, n);
        }
        while (string2.endsWith(".")) {
            string2 = string2.substring(0, string2.length() - 1);
        }
        if (string2.isEmpty() || string2.length() > 64 || !string2.matches("[a-z0-9_-]+(\\.[a-z0-9_-]+)*") || string2.matches("[0-9.]+") || string2.equals("localhost")) {
            return MULTIPLAYER;
        }
        return string2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void setEnabled(boolean bl) {
        Object object = this.V;
        synchronized (object) {
            if (this.z || this.e == bl) {
                return;
            }
            this.e = bl;
            ++this.X;
            DiscordLink.publish(bl ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
            if (this.Z == null && bl) {
                this.T.scheduleWithFixedDelay(this::W, 0L, 100L, TimeUnit.MILLISECONDS);
                this.Z = Thread.ofPlatform().daemon().name("Blacklist-Discord-RPC").start(this::R);
            }
            this.V.notifyAll();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void close() {
        Object object = this.V;
        synchronized (object) {
            this.z = true;
            this.e = false;
            ++this.X;
            DiscordLink.publish(DiscordLink.State.OFF, null);
            this.V.notifyAll();
            if (this.Z == null) {
                this.T.shutdown();
            }
        }
    }

    private boolean V(Session session) {
        return !this.z && this.e && session.generation == this.X;
    }

    private void W() {
        Session session = this.L;
        if (session == null) {
            return;
        }
        if (!this.V(session) || System.nanoTime() > session.deadline) {
            session.close();
            return;
        }
        String string = this.h;
        if (!session.live || string.equals(session.sent) || System.nanoTime() - session.sentAt < this.Q) {
            return;
        }
        try {
            this.C(session, string);
            this.O.accept("Rich Presence updated: " + string);
        }
        catch (IOException | RuntimeException exception) {
            session.close();
        }
    }

    private void C(Session session, String string) throws IOException {
        session.sent = string;
        session.sentAt = System.nanoTime();
        DiscordPresence.A(session, 1, DiscordPresence.activity(this.s, UUID.randomUUID().toString(), string));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private void R() {
        boolean var1_1 = false;
        try {
            while (this.z == false) {
                Session var61 = null;
                block30: {
                    Object var2_2a = this.V;
                    synchronized (var2_2a) {
                        while (!this.e && !this.z) {
                            this.V.wait();
                        }
                        if (this.z) {
                            return;
                        }
                    }
                    Session var2_2 = new Session(this.X);
                    var61 = var2_2;
                    this.L = var2_2;
                    String var3_5 = "desktop discovery";
                    DiscordLink.State v0 = DiscordLink.State.OFF;
                    try {
                        for (String var5_8 : this.p) {
                            if (!this.V(var2_2)) break;
                            try {
                                var2_2.channel = this.I.open(var5_8);
                                break;
                            }
                            catch (IOException var6_10) {
                            }
                        }
                        if (var2_2.channel == null) {
                            throw new IOException("Discord desktop unavailable");
                        }
                        if (this.V(var2_2)) {
                            var3_5 = "handshake";
                            var2_2.deadline = System.nanoTime() + DiscordPresence.d;
                            JsonObject var4_6 = new JsonObject();
                            var4_6.addProperty("v", (Number)1);
                            var4_6.addProperty("client_id", "1491537245591572480");
                            DiscordPresence.A(var2_2, 0, var4_6);
                            JsonObject var5_8 = DiscordPresence.M(var2_2);
                            if ("DISPATCH".equals(DiscordPresence.text(var5_8, "cmd")) == false) throw new IOException("Discord handshake rejected");
                            if (!"READY".equals(DiscordPresence.text(var5_8, "evt"))) {
                                throw new IOException("Discord handshake rejected");
                            }
                            DiscordAccount var6_9 = DiscordAccount.read(DiscordPresence.object(DiscordPresence.object(var5_8, "data"), "user"));
                            if (this.V(var2_2)) {
                                String var7_11 = UUID.randomUUID().toString();
                                String var8_12 = this.h;
                                var3_5 = "activity acknowledgement";
                                var2_2.sent = var8_12;
                                var2_2.sentAt = System.nanoTime();
                                DiscordPresence.A(var2_2, 1, DiscordPresence.activity(this.s, var7_11, var8_12));
                                JsonObject var9_13 = DiscordPresence.M(var2_2);
                                if ("SET_ACTIVITY".equals(DiscordPresence.text(var9_13, "cmd")) == false) throw new IOException("Discord activity acknowledgement missing");
                                if (!var7_11.equals(DiscordPresence.text(var9_13, "nonce"))) {
                                    throw new IOException("Discord activity acknowledgement missing");
                                }
                                if (this.V(var2_2)) {
                                    var2_2.deadline = 0x7FFFFFFFFFFFFFFFL;
                                    var2_2.live = true;
                                    var1_1 = false;
                                    DiscordLink.publish(DiscordLink.State.ONLINE, var6_9);
                                    this.O.accept("Rich Presence connected: Playing Blacklist Client, " + var8_12 + (var6_9 == null ? "" : "; desktop account shown on the account card"));
                                    var3_5 = "connected session";
                                    while (this.V(var2_2)) {
                                        DiscordPresence.M(var2_2);
                                    }
                                } else {
                                    var2_2.close();
                                    this.L = null;
                                    DiscordLink.publish(this.e != false && this.z == false ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
                                    if (this.e || this.z || var2_2.channel == null) continue;
                                    this.O.accept("Rich Presence disabled; local IPC released");
                                    continue;
                                }
                            } else {
                                var2_2.close();
                                this.L = null;
                                DiscordLink.publish(this.e != false && this.z == false ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
                                if (this.e || this.z || var2_2.channel == null) continue;
                                this.O.accept("Rich Presence disabled; local IPC released");
                                continue;
                            }
                        }
                    }
                    catch (IOException | RuntimeException var4_7) {
                        try {
                            if (this.V(var2_2) && !var1_1) {
                                this.O.accept("Rich Presence unavailable at " + var3_5 + "; retrying every 15 seconds while enabled");
                                var1_1 = true;
                            }
                            var2_2.close();
                            this.L = null;
                            if (this.e && !this.z) {
                                v0 = DiscordLink.State.WAITING;
                            } else {
                                v0 = DiscordLink.State.OFF;
                            }
                        }
                        catch (Throwable var10_14) {
                            var2_2.close();
                            this.L = null;
                            DiscordLink.publish(this.e != false && this.z == false ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
                            if (this.e != false) throw var10_14;
                            if (this.z != false) throw var10_14;
                            if (var2_2.channel == null) throw var10_14;
                            this.O.accept("Rich Presence disabled; local IPC released");
                            throw var10_14;
                        }
                        var2_2.close();
                        this.L = null;
                        DiscordLink.publish(this.e != false && this.z == false ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
                        if (this.e || this.z || var2_2.channel == null) continue;
                        this.O.accept("Rich Presence disabled; local IPC released");
                        continue;
                    }
                    var2_2.close();
                    this.L = null;
                    DiscordLink.publish(this.e != false && this.z == false ? DiscordLink.State.WAITING : DiscordLink.State.OFF, null);
                    if (!this.e && !this.z && var2_2.channel != null) {
                        this.O.accept("Rich Presence disabled; local IPC released");
                    }
                    DiscordLink.publish(v0, null);
                    if (this.e || this.z || var2_2.channel == null) break block30;
                    this.O.accept("Rich Presence disabled; local IPC released");
                }
                Object var4_6 = this.V;
                synchronized (var4_6) {
                    if (this.V(var61)) {
                        var4_6.wait(this.l);
                    }
                }
            }
            return;
        }
        catch (InterruptedException var2_3) {
            Thread.currentThread().interrupt();
            return;
        }
        finally {
            Session var2_4 = this.L;
            if (var2_4 != null) {
                var2_4.close();
            }
            this.T.shutdown();
            this.O.accept("Rich Presence stopped; local IPC released");
        }
    }

    static JsonObject activity(long l, String string, String string2) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", (Number)0);
        jsonObject.addProperty("name", NAME);
        jsonObject.addProperty("details", "Playing Blacklist on " + ClientVersion.MINECRAFT);
        jsonObject.addProperty("state", string2);
        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.addProperty("start", (Number)l);
        jsonObject.add("timestamps", (JsonElement)jsonObject2);
        JsonObject jsonObject3 = new JsonObject();
        jsonObject3.addProperty("large_image", LOGO);
        jsonObject3.addProperty("large_text", NAME);
        jsonObject.add("assets", (JsonElement)jsonObject3);
        JsonObject jsonObject4 = new JsonObject();
        jsonObject4.addProperty("label", "Get Blacklist Client");
        jsonObject4.addProperty("url", WEBSITE);
        JsonArray jsonArray = new JsonArray();
        jsonArray.add((JsonElement)jsonObject4);
        jsonObject.add("buttons", (JsonElement)jsonArray);
        JsonObject jsonObject5 = new JsonObject();
        jsonObject5.addProperty("pid", (Number)ProcessHandle.current().pid());
        jsonObject5.add("activity", (JsonElement)jsonObject);
        JsonObject jsonObject6 = new JsonObject();
        jsonObject6.addProperty("cmd", "SET_ACTIVITY");
        jsonObject6.addProperty("nonce", string);
        jsonObject6.add("args", (JsonElement)jsonObject5);
        return jsonObject6;
    }

    private static void A(Session session, int n, JsonObject jsonObject) throws IOException {
        DiscordPresence.G(session, n, jsonObject.toString().getBytes(StandardCharsets.UTF_8));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void G(Session session, int n, byte[] byArray) throws IOException {
        Object object = session.writeLock;
        synchronized (object) {
            DiscordIpc.write(session.channel, n, byArray);
        }
    }

    private static JsonObject M(Session session) throws IOException {
        DiscordIpc.Frame frame;
        while (true) {
            if ((frame = DiscordIpc.read(session.channel)).opcode() == 3) {
                DiscordPresence.G(session, 4, frame.data());
                continue;
            }
            if (frame.opcode() != 4) break;
        }
        if (frame.opcode() != 1) {
            throw new IOException("Discord closed IPC");
        }
        JsonObject jsonObject = JsonParser.parseString((String)new String(frame.data(), StandardCharsets.UTF_8)).getAsJsonObject();
        if ("ERROR".equals(DiscordPresence.text(jsonObject, "evt"))) {
            throw new IOException("Discord rejected RPC command");
        }
        return jsonObject;
    }

    static JsonObject object(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject == null ? null : jsonObject.get(string);
        return jsonElement != null && jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : null;
    }

    static String text(JsonObject jsonObject, String string) {
        JsonElement jsonElement = jsonObject.get(string);
        return jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString() ? jsonElement.getAsString() : "";
    }

    @FunctionalInterface
    static interface Connector {
        public ByteChannel open(String var1) throws IOException;
    }

    private static final class Session
    implements AutoCloseable {
        final long generation;
        final Object writeLock = new Object();
        volatile ByteChannel channel;
        volatile long deadline = Long.MAX_VALUE;
        volatile boolean live;
        volatile String sent;
        volatile long sentAt;

        Session(long l) {
            this.generation = l;
        }

        @Override
        public void close() {
            ByteChannel byteChannel = this.channel;
            if (byteChannel != null) {
                try {
                    byteChannel.close();
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
        }
    }
}

