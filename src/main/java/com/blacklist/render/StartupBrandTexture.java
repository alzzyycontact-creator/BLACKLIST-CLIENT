/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.TextureContents
 *  net.minecraft.client.resource.metadata.TextureResourceMetadata
 *  net.minecraft.client.texture.MipmapStrategy
 *  net.minecraft.util.Identifier
 *  net.minecraft.resource.ResourceManager
 *  org.slf4j.LoggerFactory
 */
package com.blacklist.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.render.MipmappedTexture;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.util.Identifier;
import net.minecraft.resource.ResourceManager;
import org.slf4j.LoggerFactory;

public final class StartupBrandTexture
extends MipmappedTexture {
    public static final Identifier ID = Identifier.of((String)"blacklist-client", (String)"textures/gui/startup-brand.png");
    public static final Identifier LEFT_ID = Identifier.of("blacklist-client", "startup/logo_b");
    public static final Identifier RIGHT_ID = Identifier.of("blacklist-client", "startup/logo_l");
    public static final Identifier WAIT_ID = Identifier.of("blacklist-client", "startup/wait");
    public static final Identifier TITLE_ID = Identifier.of((String)"blacklist-client", (String)"startup/typography");
    private final String m;

    public static Appearance appearance(Path path) {
        boolean bl = true;
        if (!Files.exists(path, new LinkOption[0])) {
            return new Appearance(bl);
        }
        try {
            if (Files.isSymbolicLink(path) || Files.size(path) > 131072L) {
                throw new IOException("Unsafe startup appearance preferences");
            }
            JsonObject jsonObject = JsonParser.parseString((String)Files.readString(path)).getAsJsonObject();
            JsonElement jsonElement = jsonObject.get("motion");
            if (jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isBoolean()) {
                bl = jsonElement.getAsBoolean();
            }
        }
        catch (IOException | RuntimeException exception) {
            LoggerFactory.getLogger((String)"Blacklist/Startup").warn("Startup motion preferences unavailable; using default motion", (Throwable)exception);
        }
        return new Appearance(bl);
    }

    public StartupBrandTexture() {
        this(ID, "textures/gui/logo-hd.png", true);
    }

    public StartupBrandTexture(Identifier identifier, String string) {
        this(identifier, string, false);
    }

    private StartupBrandTexture(Identifier identifier, String string, boolean bl) {
        super(identifier, bl);
        this.m = "/assets/blacklist-client/" + string;
    }

    @Override
    public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
        try (InputStream inputStream = StartupBrandTexture.class.getResourceAsStream(this.m);){
            if (inputStream == null) {
                throw new IOException("Missing startup asset: " + this.m);
            }
            TextureContents textureContents = new TextureContents(NativeImage.read((InputStream)inputStream), new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0f));
            return textureContents;
        }
    }

    public record Appearance(boolean motion) {
    }
}

