/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import com.blacklist.module.setting.Setting;
import java.util.function.Predicate;

public final class StringSetting
extends Setting<String> {
    public static final int MAX_LENGTH = 128;
    private String f = "Menu title";
    private Predicate<String> v = string -> false;
    private String s = "";

    public StringSetting(String string2, String string3, String string4) {
        super(string2, string3, StringSetting.validate(string4));
    }

    public StringSetting refusing(Predicate<String> predicate, String string) {
        this.v = predicate;
        this.s = string;
        return this;
    }

    public String check(String string) {
        StringSetting.validate(string);
        if (this.v.test(string)) {
            throw new IllegalArgumentException(this.s);
        }
        return string;
    }

    public StringSetting placeholder(String string) {
        this.f = string;
        return this;
    }

    public String getPlaceholder() {
        return this.f;
    }

    public static String validate(String string) {
        if (string == null || string.length() > 128 || string.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Expected plain text of at most 128 characters");
        }
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (!(Character.isHighSurrogate(c) ? ++i >= string.length() || !Character.isLowSurrogate(string.charAt(i)) : Character.isLowSurrogate(c))) continue;
            throw new IllegalArgumentException("Incomplete text character");
        }
        return string;
    }

    @Override
    public void setValue(String string) {
        super.setValue(this.check(string));
    }

    @Override
    public String getValueAsString() {
        return (String)this.getValue();
    }
}

