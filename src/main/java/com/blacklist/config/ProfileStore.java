/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonObject;
import com.blacklist.module.Module;
import java.io.IOException;
import java.util.List;

public interface ProfileStore {
    public String getActiveProfile();

    public List<String> listProfiles();

    public boolean loadProfile(String var1);

    public void saveCurrentAs(String var1, boolean var2) throws IOException;

    public void duplicateProfile(String var1, String var2) throws IOException;

    public void renameProfile(String var1, String var2) throws IOException;

    public void deleteSavedProfile(String var1) throws IOException;

    public void resetActiveProfile() throws IOException;

    public JsonObject readSavedProfile(String var1) throws IOException;

    public boolean profileExists(String var1);

    public void importProfile(String var1, JsonObject var2, boolean var3, List<Module> var4) throws IOException;
}

