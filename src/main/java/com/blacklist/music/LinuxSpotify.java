/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.DesktopSpotify;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SessionBus;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public final class LinuxSpotify
implements DesktopSpotify {
    private static final String n = "org.mpris.MediaPlayer2.";
    private static final String o = "org.freedesktop.DBus";
    private static final long D = 2000000000L;
    private static final String W = "<track><player>{{markup_escape(playerName)}}</player><id>{{markup_escape(mpris:trackid)}}</id><title>{{markup_escape(title)}}</title><artist>{{markup_escape(artist)}}</artist><album>{{markup_escape(album)}}</album><duration>{{mpris:length}}</duration><position>{{position}}</position><status>{{status}}</status></track>";
    private final MediaPlayers K;
    private volatile SessionBus Y;
    private volatile Process P;
    private boolean I;
    private boolean E;
    private boolean S;
    private boolean b;

    public LinuxSpotify() {
        this(MediaPlayers.spotify());
    }

    public LinuxSpotify(MediaPlayers mediaPlayers) {
        this.K = mediaPlayers;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public SpotifyPlayback read() throws IOException, InterruptedException {
        Object object;
        if (this.U()) {
            return null;
        }
        long l = System.nanoTime() + 2000000000L;
        SessionBus sessionBus = this.Y;
        if (sessionBus == null) {
            try {
                sessionBus = SessionBus.open(l);
            }
            catch (IOException iOException) {
                if (!this.S) {
                    BlacklistLog.warn("WorldLyrics", "Linux session bus unavailable ({}); trying playerctl", iOException.getMessage());
                    this.S = true;
                }
                return this.Q(iOException);
            }
            object = this;
            synchronized (object) {
                if (this.I) {
                    sessionBus.close();
                    return null;
                }
                this.Y = sessionBus;
            }
            if (!this.E) {
                BlacklistLog.info("WorldLyrics", "Direct Linux MPRIS reader ready on the D-Bus session bus", new Object[0]);
                this.E = true;
            }
            this.S = false;
        }
        try {
            object = LinuxSpotify.query(sessionBus, l, this.K);
            if (object == null && !this.b && Files.exists(Path.of("/.flatpak-info", new String[0]), new LinkOption[0])) {
                BlacklistLog.info("WorldLyrics", "Flatpak launcher detected; if " + this.K.describe() + " is playing, allow its org.mpris.MediaPlayer2.* name with flatpak override --talk-name", new Object[0]);
                this.b = true;
            }
            return object;
        }
        catch (IOException | InterruptedException exception) {
            this.v(sessionBus);
            if (exception instanceof InterruptedException || this.U()) {
                throw exception;
            }
            throw new IOException("Spotify media session query failed; retrying", exception);
        }
        catch (RuntimeException runtimeException) {
            this.v(sessionBus);
            if (this.U()) {
                return null;
            }
            throw new IOException("Spotify returned invalid media metadata", runtimeException);
        }
    }

    static SpotifyPlayback query(SessionBus sessionBus, long l) throws IOException, InterruptedException {
        return LinuxSpotify.query(sessionBus, l, MediaPlayers.spotify());
    }

    static SpotifyPlayback query(SessionBus sessionBus, long l, MediaPlayers mediaPlayers) throws IOException, InterruptedException {
        Object object2;
        List<Object> list = sessionBus.call(o, "/org/freedesktop/DBus", o, "ListNames", l, new String[0]);
        if (list == null || list.size() != 1 || !((object2 = list.getFirst()) instanceof List)) {
            throw new IOException("D-Bus session returned invalid player names");
        }
        List list2 = (List)object2;
        object2 = null;
        boolean bl = mediaPlayers.namesSuffice();
        List<Object> list3 = list2.stream().filter(object -> {
            String string;
            return object instanceof String && (string = (String)object).startsWith(n) && string.length() > n.length() && (!bl || mediaPlayers.accepts(string.substring(n.length())));
        }).sorted().toList();
        if (list3.size() > 64) {
            list3 = list3.subList(0, 64);
        }
        for (Object object3 : list3) {
            Object object4;
            List<Object> list4;
            if (!bl && !mediaPlayers.accepts(((String)object3).substring(n.length())) && !LinuxSpotify.M(sessionBus, (String)object3, l, mediaPlayers) || (list4 = sessionBus.call((String)object3, "/org/mpris/MediaPlayer2", "org.freedesktop.DBus.Properties", "GetAll", l, "org.mpris.MediaPlayer2.Player")) == null || list4.size() != 1 || !((object4 = list4.getFirst()) instanceof Map)) continue;
            Map map = (Map)object4;
            if ((object4 = LinuxSpotify.project(map, System.nanoTime())) != null && (object2 == null || ((SpotifyPlayback)object4).playing() && !((SpotifyPlayback)object2).playing())) {
                object2 = object4;
            }
            if (object2 == null || !((SpotifyPlayback)object2).playing()) continue;
            break;
        }
        return object2;
    }

    static boolean spotify(String string) {
        return string.startsWith(n) && string.substring(n.length()).toLowerCase(Locale.ROOT).contains("spotify");
    }

    private static boolean M(SessionBus sessionBus, String string, long l, MediaPlayers mediaPlayers) throws IOException, InterruptedException {
        Object object;
        List<Object> list = sessionBus.call(string, "/org/mpris/MediaPlayer2", "org.freedesktop.DBus.Properties", "GetAll", l, "org.mpris.MediaPlayer2");
        if (list == null || list.size() != 1 || !((object = list.getFirst()) instanceof Map)) {
            return false;
        }
        Map map = (Map)object;
        return mediaPlayers.accepts(LinuxSpotify.b(map.get("Identity")), LinuxSpotify.b(map.get("DesktopEntry")));
    }

    static SpotifyPlayback project(Map<?, ?> map, long l) throws IOException {
        Object object = map.get("Metadata");
        if (!(object instanceof Map)) {
            return null;
        }
        Map map2 = (Map)object;
        object = LinuxSpotify.b(map2.get("xesam:title"));
        String string = LinuxSpotify.b(map2.get("xesam:artist"));
        if (((String)object).isBlank() || string.isBlank()) {
            return null;
        }
        String string2 = LinuxSpotify.b(map2.get("xesam:album"));
        String string3 = LinuxSpotify.b(map2.get("mpris:trackid"));
        if (((String)object).length() > 512 || string.length() > 512 || string2.length() > 512 || string3.length() > 1024) {
            throw new IOException("Oversized Spotify media metadata");
        }
        double d = Math.max(0.0, LinuxSpotify.y(map2.get("mpris:length")));
        double d2 = Math.max(0.0, LinuxSpotify.y(map.get("Position")));
        if (d > 0.0) {
            d2 = Math.min(d, d2);
        }
        return new SpotifyPlayback(string3, (String)object, string, string2, d, d2, "Playing".equals(map.get("PlaybackStatus")), l);
    }

    private static String b(Object object) {
        if (object instanceof String) {
            String string = (String)object;
            return string.strip();
        }
        if (!(object instanceof List)) {
            return "";
        }
        List list = (List)object;
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (Object e : list) {
            String string;
            if (!(e instanceof String) || (string = (String)e).isBlank()) continue;
            stringJoiner.add(string.strip());
        }
        return stringJoiner.toString();
    }

    private static double y(Object object) {
        double d;
        if (object instanceof Double) {
            Double d2 = (Double)object;
            return Double.isFinite(d2) ? d2 / 1000000.0 : 0.0;
        }
        if (object instanceof Long) {
            Long l = (Long)object;
            d = (double)l.longValue() / 1000000.0;
        } else {
            d = 0.0;
        }
        return d;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private SpotifyPlayback Q(IOException iOException) throws IOException, InterruptedException {
        Process process;
        Object object;
        Object object2;
        try {
            object2 = this;
            synchronized (object2) {
                if (this.I) {
                    return null;
                }
                object = this.K.spotifyOnly() ? List.of("playerctl", "--player=spotify", "metadata", "--format", W) : List.of("playerctl", "--all-players", "metadata", "--format", W);
                this.P = process = new ProcessBuilder((List<String>)object).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            }
        }
        catch (IOException iOException2) {
            IOException iOException3 = new IOException("Spotify needs the desktop D-Bus session or playerctl (" + iOException.getMessage() + ")", iOException2);
            iOException3.addSuppressed(iOException);
            throw iOException3;
        }
        try {
            object2 = CompletableFuture.supplyAsync(() -> {
                try {
                    return process.getInputStream().readNBytes(16385);
                }
                catch (IOException iOException2d) {
                    return new byte[0];
                }
            });
            if (!process.waitFor(2L, TimeUnit.SECONDS)) {
                throw new IOException("Spotify media query timed out");
            }
            if (process.exitValue() != 0) {
                object = null;
                return object;
            }
            object = (byte[])((CompletableFuture)object2).get(1L, TimeUnit.SECONDS);
            if (((Object)object).length > 16384) {
                throw new IOException("Spotify metadata is too large");
            }
            long l = System.nanoTime();
            SpotifyPlayback spotifyPlayback = null;
            for (String string : new String((byte[])object, StandardCharsets.UTF_8).lines().limit(32L).toList()) {
                SpotifyPlayback spotifyPlayback2;
                if (string.isBlank() || !this.K.accepts(LinuxSpotify.z(string)) || (spotifyPlayback2 = LinuxSpotify.parse(string, l)) == null || spotifyPlayback != null && (!spotifyPlayback2.playing() || spotifyPlayback.playing())) continue;
                spotifyPlayback = spotifyPlayback2;
            }
            Iterator<String> iterator = spotifyPlayback;
            return iterator;
        }
        catch (ExecutionException | TimeoutException exception) {
            throw new IOException("Spotify media query failed", exception);
        }
        finally {
            process.destroyForcibly();
            this.P = null;
        }
    }

    private static String z(String string) {
        int n = string.indexOf("<player>");
        int n2 = string.indexOf("</player>");
        return n < 0 || n2 < n ? "spotify" : string.substring(n + 8, n2);
    }

    public static SpotifyPlayback parse(String string, long l) throws IOException {
        try {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            documentBuilderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            documentBuilderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            Element element = documentBuilderFactory.newDocumentBuilder().parse(new InputSource(new StringReader(string))).getDocumentElement();
            String string2 = LinuxSpotify.A(element, "title");
            String string3 = LinuxSpotify.A(element, "artist");
            if (string2.isBlank() || string3.isBlank()) {
                return null;
            }
            return new SpotifyPlayback(LinuxSpotify.A(element, "id"), string2, string3, LinuxSpotify.A(element, "album"), LinuxSpotify.t(element, "duration") / 1000000.0, LinuxSpotify.t(element, "position") / 1000000.0, LinuxSpotify.A(element, "status").equals("Playing"), l);
        }
        catch (Exception exception) {
            throw new IOException("Spotify returned invalid media metadata", exception);
        }
    }

    private static String A(Element element, String string) {
        NodeList nodeList = element.getElementsByTagName(string);
        return nodeList.getLength() == 0 ? "" : nodeList.item(0).getTextContent().strip();
    }

    private static double t(Element element, String string) {
        String string2 = LinuxSpotify.A(element, string);
        return string2.isEmpty() ? 0.0 : Double.parseDouble(string2);
    }

    private synchronized boolean U() {
        return this.I;
    }

    private synchronized void v(SessionBus sessionBus) {
        if (this.Y == sessionBus) {
            this.Y = null;
        }
        sessionBus.close();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void close() {
        Process process;
        SessionBus sessionBus;
        LinuxSpotify linuxSpotify = this;
        synchronized (linuxSpotify) {
            this.I = true;
            sessionBus = this.Y;
            this.Y = null;
            process = this.P;
        }
        if (sessionBus != null) {
            sessionBus.close();
        }
        if (process != null) {
            process.destroyForcibly();
        }
    }
}

