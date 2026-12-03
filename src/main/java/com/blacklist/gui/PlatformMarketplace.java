/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.gui;

import com.google.gson.JsonObject;
import com.blacklist.gui.PlatformScreen;
import com.blacklist.platform.MarketplacePage;
import com.blacklist.platform.PlatformModels;
import com.blacklist.platform.Profiles;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

final class PlatformMarketplace {
    private final PlatformScreen Y;
    String marketplaceQuery = "";
    int marketOffset;
    int marketTotal;
    long filterAt;
    boolean marketLoaded;
    List<JsonObject> marketItems = List.of();
    JsonObject selected;

    PlatformMarketplace(PlatformScreen platformScreen) {
        this.Y = platformScreen;
    }

    void clearSelection() {
        this.selected = null;
    }

    void buildEntries() {
        String string = this.marketplaceQuery.toLowerCase(Locale.ROOT);
        for (JsonObject jsonObject : this.marketItems) {
            String string2;
            String string3 = Profiles.text(jsonObject, "name", 32);
            if (!(string3 + " " + (string2 = Profiles.text(jsonObject, "description", 4000)) + " " + Profiles.text(jsonObject, "author", 160)).toLowerCase(Locale.ROOT).contains(string)) continue;
            this.Y.entry(string3, Profiles.text(jsonObject, "author", 160), this.selected == jsonObject, () -> {
                this.selected = jsonObject;
                this.Y.scroll = 0;
                this.Y.build();
            });
        }
    }

    void buildDetail() {
        if (this.selected == null) {
            return;
        }
        String string = Profiles.text(this.selected, "author", 160);
        this.Y.heading(Profiles.text(this.selected, "name", 32), (String)(string.isBlank() ? "" : "By " + string));
        String string2 = Profiles.text(this.selected, "description", 4000);
        if (!string2.isBlank()) {
            this.Y.text(string2);
        }
        ArrayList<CallSite> arrayList = new ArrayList<CallSite>();
        String string3 = Profiles.text(this.selected, "minecraftVersion", 160);
        String string4 = Profiles.text(this.selected, "blacklistVersion", 160);
        if (!string3.isBlank()) {
            arrayList.add((CallSite)((Object)("Minecraft " + string3)));
        }
        if (!string4.isBlank()) {
            arrayList.add((CallSite)((Object)("Blacklist " + string4)));
        }
        if (!arrayList.isEmpty()) {
            this.Y.text(String.join((CharSequence)" \u00b7 ", arrayList));
        }
        this.Y.footerButton((String)"Preview import", (Runnable)this::w).primary = true;
    }

    void refresh() {
        this.Y.scroll = 0;
        this.selected = null;
        this.marketLoaded = false;
        this.marketItems = List.of();
        this.Y.run("Loading marketplace...", (CompletableFuture<JsonObject>)this.Y.platform.api.get("/api/configs?limit=30&offset=" + this.marketOffset, false).thenApply(jsonObject -> {
            MarketplacePage.validate(jsonObject);
            return jsonObject;
        }), jsonObject -> {
            this.marketItems = MarketplacePage.validate(jsonObject).items();
            this.marketTotal = jsonObject.get("total").getAsInt();
            this.marketLoaded = true;
            this.Y.status = "Search filters this loaded page (" + this.marketItems.size() + " of " + this.marketTotal + ").";
        });
    }

    void tick() {
        if (this.filterAt != 0L && System.currentTimeMillis() >= this.filterAt && this.Y.marketplaceGrid()) {
            this.filterAt = 0L;
            this.Y.refreshSearch();
        }
    }

    private /* synthetic */ void w() {
        this.Y.profiles.fetchImport(PlatformModels.shareCode(this.selected));
    }
}

