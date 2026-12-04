/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonObject;
import com.blacklist.config.LoaderProfiles;
import com.blacklist.config.ProfileStore;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.util.List;

public final class LoaderProfileStore
implements ProfileStore {
    private final LoaderProfiles T;

    public LoaderProfileStore(LoaderProfiles loaderProfiles) {
        this.T = loaderProfiles;
    }

    @Override
    public String getActiveProfile() {
        return this.T.activeProfile();
    }

    @Override
    public List<String> listProfiles() {
        return this.T.profiles();
    }

    @Override
    public boolean loadProfile(String string) {
        try {
            this.T.loadProfile(string);
            return true;
        }
        catch (IOException | IllegalArgumentException exception) {
            BlacklistLog.error("Config", "Loader profile could not load", exception);
            return false;
        }
    }

    @Override
    public void saveCurrentAs(String string, boolean bl) throws IOException {
        this.T.saveCurrentAs(string, bl);
    }

    @Override
    public void duplicateProfile(String string, String string2) throws IOException {
        this.T.duplicateProfile(string, string2);
    }

    @Override
    public void renameProfile(String string, String string2) throws IOException {
        this.T.renameProfile(string, string2);
    }

    @Override
    public void deleteSavedProfile(String string) throws IOException {
        this.T.deleteSavedProfile(string);
    }

    @Override
    public void resetActiveProfile() throws IOException {
        this.T.resetActiveProfile();
    }

    @Override
    public JsonObject readSavedProfile(String string) throws IOException {
        return this.T.readSavedProfile(string);
    }

    @Override
    public boolean profileExists(String string) {
        return this.T.profileExists(string);
    }

    @Override
    public void importProfile(String string, JsonObject jsonObject, boolean bl, List<Module> list) throws IOException {
        this.T.importProfile(string, jsonObject, bl);
    }
}

