/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.platform;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ClientVersion {
    private static final Properties W = new Properties();
    public static final String VERSION;
    public static final String MINECRAFT;
    public static final String PRODUCT;
    public static final String EDITION;
    public static final String LOADER;
    public static final String CHANNEL;
    public static final String FLAVOR;
    public static final String BUILD_ID;

    private ClientVersion() {
    }

    static {
        try (InputStream inputStream = ClientVersion.class.getResourceAsStream("/blacklist-version.properties");){
            if (inputStream == null) {
                throw new IllegalStateException("Missing build metadata");
            }
            W.load(inputStream);
        }
        catch (IOException iOException) {
            throw new ExceptionInInitializerError(iOException);
        }
        VERSION = W.getProperty("blacklistVersion");
        MINECRAFT = W.getProperty("minecraftVersion");
        PRODUCT = W.getProperty("product");
        EDITION = W.getProperty("edition");
        LOADER = W.getProperty("loader");
        CHANNEL = W.getProperty("channel");
        FLAVOR = W.getProperty("flavor");
        BUILD_ID = W.getProperty("buildId");
    }
}

