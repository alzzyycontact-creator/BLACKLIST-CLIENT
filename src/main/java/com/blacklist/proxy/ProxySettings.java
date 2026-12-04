/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.proxy;

import com.google.gson.JsonObject;
import java.net.IDN;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public record ProxySettings(UUID id, Type type, String host, int port, String username, String password) {
    public static final int MAX_CREDENTIAL = 255;

    public ProxySettings {
        Objects.requireNonNull(id);
        Objects.requireNonNull(type);
        host = ProxySettings.host(host);
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Use a proxy port from 1 to 65535.");
        }
        username = username == null ? "" : username;
        String string4 = password = password == null ? "" : password;
        if (username.getBytes(StandardCharsets.UTF_8).length > 255 || password.getBytes(StandardCharsets.UTF_8).length > 255) {
            throw new IllegalArgumentException("Proxy usernames and passwords are limited to 255 bytes.");
        }
        if (username.chars().anyMatch(Character::isISOControl) || password.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Proxy credentials cannot contain control characters.");
        }
        if (type == Type.SOCKS4 && !password.isEmpty()) {
            throw new IllegalArgumentException("SOCKS4 proxies use a user ID only, without a password.");
        }
        if (type == Type.HTTP && username.contains(":")) {
            throw new IllegalArgumentException("HTTP proxy usernames cannot contain a colon.");
        }
    }

    public boolean authenticated() {
        return !this.username.isEmpty() || !this.password.isEmpty();
    }

    public String label() {
        return this.type.label + " " + this.endpoint();
    }

    public String endpoint() {
        return (String)(this.host.indexOf(58) >= 0 ? "[" + this.host + "]" : this.host) + ":" + this.port;
    }

    @Override
    public String toString() {
        return "Saved proxy " + this.label();
    }

    public Resolved resolve() throws UnknownHostException {
        return new Resolved(this, new InetSocketAddress(InetAddress.getByName(this.host), this.port));
    }

    public JsonObject json() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", this.id.toString());
        jsonObject.addProperty("type", this.type.name());
        jsonObject.addProperty("host", this.host);
        jsonObject.addProperty("port", (Number)this.port);
        if (!this.username.isEmpty()) {
            jsonObject.addProperty("username", this.username);
        }
        if (!this.password.isEmpty()) {
            jsonObject.addProperty("password", this.password);
        }
        return jsonObject;
    }

    public static ProxySettings fromJson(JsonObject jsonObject) {
        return new ProxySettings(UUID.fromString(jsonObject.get("id").getAsString()), Type.valueOf(jsonObject.get("type").getAsString()), jsonObject.get("host").getAsString(), jsonObject.get("port").getAsInt(), jsonObject.has("username") ? jsonObject.get("username").getAsString() : "", jsonObject.has("password") ? jsonObject.get("password").getAsString() : "");
    }

    public static ProxySettings parse(Type type, String string, String string2, String string3) {
        String string4;
        String string5 = string4 = string == null ? "" : string.strip();
        if (string4.isEmpty()) {
            throw new IllegalArgumentException("Enter the proxy host and port.");
        }
        String string6 = string4;
        int n2 = type.defaultPort;
        if (string4.startsWith("[")) {
            int n3 = string4.indexOf(93);
            if (n3 < 0) {
                throw new IllegalArgumentException("Close the IPv6 address with ].");
            }
            string6 = string4.substring(1, n3);
            String string7 = string4.substring(n3 + 1);
            if (!string7.isEmpty()) {
                if (!string7.startsWith(":")) {
                    throw new IllegalArgumentException("Use [address]:port for IPv6 proxies.");
                }
                n2 = ProxySettings.port(string7.substring(1));
            }
        } else if (string4.chars().filter(n -> n == 58).count() == 1L) {
            string6 = string4.substring(0, string4.indexOf(58));
            n2 = ProxySettings.port(string4.substring(string4.indexOf(58) + 1));
        }
        return new ProxySettings(UUID.randomUUID(), type, string6, n2, string2 == null ? "" : string2.strip(), string3 == null ? "" : string3);
    }

    public static Pasted split(String string, Type type) {
        String[] stringArray;
        int n;
        String string2 = string == null ? "" : string.strip();
        Type type2 = type;
        int n2 = string2.indexOf("://");
        if (n2 > 0) {
            switch (string2.substring(0, n2).toLowerCase(Locale.ROOT)) {
                case "socks5": 
                case "socks5h": 
                case "socks": {
                    Type type3 = Type.SOCKS5;
                    break;
                }
                case "socks4": 
                case "socks4a": {
                    Type type3 = Type.SOCKS4;
                    break;
                }
                case "http": 
                case "https": {
                    Type type3 = Type.HTTP;
                    break;
                }
                default: {
                    Type type3 = type2 = null;
                }
            }
            if (type2 == null) {
                return null;
            }
            if ((string2 = string2.substring(n2 + 3)).endsWith("/")) {
                string2 = string2.substring(0, string2.length() - 1);
            }
        }
        if ((n = string2.lastIndexOf(64)) > 0) {
            String string3 = string2.substring(0, n);
            int n3 = string3.indexOf(58);
            return new Pasted(type2, string2.substring(n + 1), n3 < 0 ? string3 : string3.substring(0, n3), n3 < 0 ? "" : string3.substring(n3 + 1));
        }
        if (!string2.startsWith("[") && (stringArray = string2.split(":", 4)).length == 4) {
            return new Pasted(type2, stringArray[0] + ":" + stringArray[1], stringArray[2], stringArray[3]);
        }
        return n2 > 0 ? new Pasted(type2, string2, "", "") : null;
    }

    private static int port(String string) {
        try {
            int n = Integer.parseInt(string.strip());
            if (n >= 1 && n <= 65535) {
                return n;
            }
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        throw new IllegalArgumentException("Use a proxy port from 1 to 65535.");
    }

    private static String host(String string) {
        String string2;
        String string3;
        String string4 = string3 = string == null ? "" : string.strip();
        if (string3.startsWith("[") && string3.endsWith("]")) {
            string3 = string3.substring(1, string3.length() - 1);
        }
        if (string3.isEmpty()) {
            throw new IllegalArgumentException("Enter the proxy host and port.");
        }
        if (string3.indexOf(58) >= 0) {
            if (!string3.matches("[0-9A-Fa-f:.]{2,45}")) {
                throw new IllegalArgumentException("That IPv6 proxy address is not valid.");
            }
            return string3.toLowerCase(Locale.ROOT);
        }
        try {
            string2 = IDN.toASCII(string3, 2);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            throw new IllegalArgumentException("That proxy host name is not valid.");
        }
        if (string2.length() > 253 || !string2.matches("[A-Za-z0-9.-]+") || string2.startsWith(".") || string2.contains("..")) {
            throw new IllegalArgumentException("That proxy host name is not valid.");
        }
        return string2.toLowerCase(Locale.ROOT);
    }

    public static enum Type {

        SOCKS5("SOCKS5", 1080),
        SOCKS4("SOCKS4", 1080),
        HTTP("HTTP", 8080);
        public final String label;
        public final int defaultPort;

        private Type(String string2, int n2) {
            this.label = string2;
            this.defaultPort = n2;
        }

    }

    public record Resolved(ProxySettings settings, InetSocketAddress address) {
        public Resolved {
            Objects.requireNonNull(settings);
            if (Objects.requireNonNull(address).isUnresolved()) {
                throw new IllegalArgumentException("Unresolved proxy address");
            }
        }

        @Override
        public String toString() {
            return this.settings.label();
        }
    }

    public record Pasted(Type type, String address, String username, String password) {
    }
}

