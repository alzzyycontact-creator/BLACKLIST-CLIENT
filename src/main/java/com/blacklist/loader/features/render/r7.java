/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.blacklist.appearance.AppearanceHttp
 *  com.blacklist.appearance.TextureCache
 *  com.blacklist.loader.SkinSwap
 *  com.blacklist.loader.SkinSwap$Choice
 *  com.blacklist.mixin.SkinTextureProcessInvoker
 *  com.blacklist.module.modules.render.SkinChanger
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.appearance.AppearanceHttp;
import com.blacklist.appearance.TextureCache;
import com.blacklist.loader.SkinSwap;
import com.blacklist.mixin.SkinTextureProcessInvoker;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.render.BlacklistLog;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;

public final class r7
implements SkinSwap {
    private final AtomicLong b = new AtomicLong();
    private Identifier w;
    private boolean h;
    private volatile boolean s;
    private volatile String I = "Select a skin or enter a username";
    private String A = "";
    private String E = "";
    private long O;
    private long X;
    private String L = "";
    private boolean t;

    public String status() {
        return this.I;
    }

    public void report(String string) {
        this.I = string;
    }

    public boolean holdsTexture() {
        return this.w != null;
    }

    public void forget(boolean bl) {
        this.E = "";
        if (bl) {
            this.L = "";
        }
        this.X = 0L;
    }

    public void edited(String string) {
        this.b.incrementAndGet();
        this.t = true;
        this.X = 0L;
        this.A = string.strip();
        this.O = System.nanoTime();
    }

    public void chosen() {
        this.X = 0L;
    }

    public void release() {
        this.b.incrementAndGet();
        this.q();
        this.L = "";
        this.E = "";
    }

    public void restore() {
        this.release();
        this.I = "Original skin restored";
    }

    public void tick(SkinSwap.Choice choice) {
        String string = choice.copyPlayer().strip();
        long l5 = System.nanoTime();
        if (!string.equals(this.A)) {
            this.A = string;
            this.O = l5;
        }
        if (!(this.s || !this.t && string.equals(this.E) && choice.skin().equals(this.L) || l5 - this.O < 600000000L || l5 < this.X)) {
            this.applySelection(choice);
        }
    }

    public void applySelection(SkinSwap.Choice choice) {
        if (!choice.loading()) {
            return;
        }
        if (this.s) {
            this.b.incrementAndGet();
            this.t = true;
            return;
        }
        this.t = false;
        String string = choice.copyPlayer().strip();
        String string2 = choice.skin();
        if (!string.isEmpty() && !SkinChanger.validUsername((String)string)) {
            this.I = "Enter a Minecraft username (1 to 16 characters)";
            return;
        }
        if (string.isEmpty() && (string2.equals("None") || string2.equals("Default"))) {
            this.b.incrementAndGet();
            this.q();
            this.E = string;
            this.L = string2;
            this.I = string2.equals("Default") ? "Default Minecraft skin" : "Original skin";
            return;
        }
        long l5 = this.b.incrementAndGet();
        this.s = true;
        this.I = string.isEmpty() ? "Loading " + string2 : "Looking up " + string + "...";
        Path path = choice.folder();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        choice.worker().execute(() -> {
            NativeImage nativeImage = null;
            try {
                byte[] byArray;
                Object object;
                boolean bl = false;
                if (!string.isEmpty()) {
                    object = AppearanceHttp.getJson((String)("https://api.mojang.com/users/profiles/minecraft/" + string), (int)8192);
                    String var12_10 = object.get("id").getAsString();
                    if (!((String)var12_10).matches("[a-fA-F0-9]{32}")) {
                        throw new IllegalArgumentException("Invalid player profile");
                    }
                    JsonObject jsonObject = AppearanceHttp.getJson((String)("https://sessionserver.mojang.com/session/minecraft/profile/" + (String)var12_10), (int)32768);
                    JsonObject jsonObject2 = null;
                    for (JsonElement jsonElement : jsonObject.getAsJsonArray("properties")) {
                        JsonObject jsonObject3 = jsonElement.getAsJsonObject();
                        if (!jsonObject3.get("name").getAsString().equals("textures")) continue;
                        jsonObject2 = JsonParser.parseString((String)new String(Base64.getDecoder().decode(jsonObject3.get("value").getAsString()), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
                    }
                    if (jsonObject2 == null) {
                        throw new IllegalArgumentException("Player has no public skin");
                    }
                    String string3 = jsonObject2.get("url").getAsString().replace("http://", "https://");
                    if (!string3.matches("https://textures\\.minecraft\\.net/texture/[a-fA-F0-9]+")) {
                        throw new IllegalArgumentException("Unexpected texture URL");
                    }
                    bl = jsonObject2.has("metadata") && "slim".equals(jsonObject2.getAsJsonObject("metadata").get("model").getAsString());
                    byArray = AppearanceHttp.getBytes((String)string3, (int)131072);
                } else {
                    object = path.resolve(string2).normalize();
                    if (!object.getParent().equals(path.normalize()) || !string2.toLowerCase(Locale.ROOT).endsWith(".png")) {
                        throw new IllegalArgumentException("Choose a PNG from the skins folder");
                    }
                    InputStream var12_10 = Files.newInputStream((Path)object, new OpenOption[0]);
                    try {
                        byArray = ((InputStream)var12_10).readNBytes(131073);
                    }
                    finally {
                        if (var12_10 != null) {
                            ((InputStream)var12_10).close();
                        }
                    }
                }
                SkinChanger.validatePng((byte[])byArray);
                nativeImage = NativeImage.read(new ByteArrayInputStream(byArray));
                nativeImage = SkinTextureProcessInvoker.blacklistProcessSkin((NativeImage)nativeImage, (String)"Skin Changer");
                object = nativeImage;
                nativeImage = null;
                boolean bl2 = bl;
                minecraftClient.execute(() -> this.t(l5, choice, (NativeImage)object, bl2, string, string2));
            }
            catch (Exception exception) {
                minecraftClient.execute(() -> {
                    if (l5 == this.b.get() && choice.loading()) {
                        this.I = "Skin failed: " + exception.getMessage();
                        this.X = System.nanoTime() + 30000000000L;
                        BlacklistLog.error((String)"SkinChanger", (String)"Resolve/decode failed; original or previous skin retained", (Throwable)exception);
                    }
                });
            }
            finally {
                if (nativeImage != null) {
                    nativeImage.close();
                }
                minecraftClient.execute(() -> {
                    this.s = false;
                });
            }
        });
    }

    private void q() {
        TextureCache.release((Identifier)this.w);
        this.w = null;
    }

    public SkinTextures replace(SkinTextures skinTextures, SkinSwap.Choice choice) {
        PlayerSkinType playerSkinType;
        AssetInfo$TextureAsset textureAsset;
        if (skinTextures == null) {
            return null;
        }
        String string = choice.skin();
        String string2 = choice.model();
        if (string.equalsIgnoreCase("None") && choice.copyPlayer().isBlank() && this.w == null) {
            return skinTextures;
        }
        AssetInfo$TextureAsset textureAsset2 = this.w == null ? (string.equalsIgnoreCase("Default") ? DefaultSkinHelper.getSteve().comp_1626() : skinTextures.comp_1626()) : (textureAsset = new AssetInfo$TextureAssetInfo(this.w, this.w));
        PlayerSkinType playerSkinType2 = this.w == null ? (string.equalsIgnoreCase("Default") ? DefaultSkinHelper.getSteve().comp_1629() : skinTextures.comp_1629()) : (playerSkinType = this.h ? PlayerSkinType.field_41122 : PlayerSkinType.field_41123);
        PlayerSkinType playerSkinType3 = string2.equalsIgnoreCase("Auto") ? playerSkinType : (string2.equalsIgnoreCase("Slim") ? PlayerSkinType.field_41122 : PlayerSkinType.field_41123);
        return new SkinTextures(textureAsset, skinTextures.comp_1627(), skinTextures.comp_1628(), playerSkinType3, skinTextures.comp_1630());
    }

    private /* synthetic */ void t(long l5, SkinSwap.Choice choice, NativeImage nativeImage, boolean bl, String string, String string2) {
        if (l5 != this.b.get() || !choice.loading()) {
            nativeImage.close();
            return;
        }
        try {
            Identifier identifier = TextureCache.register((String)("skin-changer-" + l5), (NativeImage)nativeImage);
            this.q();
            this.w = identifier;
            this.h = bl;
            this.E = string;
            this.L = string2;
            this.I = string.isEmpty() ? string2 : "Copied " + string;
            BlacklistLog.info((String)"SkinChanger", (String)"Skin applied: {}, model={}", (Object[])new Object[]{this.I, choice.model()});
        }
        catch (RuntimeException runtimeException) {
            nativeImage.close();
            this.I = "Texture registration failed";
            BlacklistLog.error((String)"SkinChanger", (String)"GPU registration failed; previous skin retained", (Throwable)runtimeException);
        }
    }
}

