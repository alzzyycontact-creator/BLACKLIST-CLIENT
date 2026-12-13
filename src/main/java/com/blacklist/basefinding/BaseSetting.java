package com.blacklist.basefinding;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.function.Consumer;

/**
 * The settings the ported finders use, expressed as the ones the client already draws.
 *
 * <p>The finders were written against a small setting type of their own: a number that can
 * carry text labels, a boolean, a text box and a colour wheel. Every one of those has a
 * counterpart here, so rather than carrying a second settings system into the client - two
 * sets of controls, two save formats, two places a value can disagree with itself - each
 * one maps onto the existing type and the existing screen renders it.
 *
 * <p>The cost is that a label-carrying number is a mode inside the finder but a slider on
 * the screen. That is acceptable: the value still means the same thing, and a slider that
 * shows "0" and "1" is honest about what it is.
 */
public final class BaseSetting {
    private BaseSetting() {
    }

    /**
     * A switch.
     *
     * <p>pameska's boolean exposed its value as a field. This one keeps that shape so the
     * ported code does not have to change, and reads the screen's value through it.
     */
    public static final class Bool {
        private final BooleanSetting delegate;

        public Bool(String name, boolean value) {
            this.delegate = new BooleanSetting(name, name, value);
        }

        public boolean value() {
            return (Boolean) this.delegate.getValue();
        }

        public BooleanSetting delegate() {
            return this.delegate;
        }
    }

    /**
     * A number.
     *
     * <p>{@code intValue} rounds rather than truncates because the finders compare against
     * limits like "at least 8 blocks", and truncating would let 7.9 read as 7 and quietly
     * move the limit.
     */
    public static final class Num {
        private final NumberSetting delegate;

        public Num(String name, double value, double min, double max, double step) {
            this.delegate = new NumberSetting(name, name, value, min, max, step);
        }

        public double value() {
            return (Double) this.delegate.getValue();
        }

        public int intValue() {
            return (int) Math.round(this.value());
        }

        public void set(double v) {
            this.delegate.setValue(v);
        }

        public NumberSetting delegate() {
            return this.delegate;
        }
    }

    /** A free text box, used for the command the random-teleport finder repeats. */
    public static final class Text {
        private final com.blacklist.module.setting.StringSetting delegate;
        private final Consumer<String> onSubmit;
        private boolean persistent;
        private int maxLen = 32;

        public Text(String name, Consumer<String> onSubmit) {
            this.delegate = new com.blacklist.module.setting.StringSetting(name, name, "");
            this.onSubmit = onSubmit;
        }

        public Text persistValue() {
            this.persistent = true;
            return this;
        }

        public void maxLen(int length) {
            this.maxLen = length;
        }

        public String value() {
            return (String) this.delegate.getValue();
        }

        public void set(String v) {
            this.delegate.setValue(v);
        }

        public void submit() {
            String trimmed = this.value().trim();
            if (!this.persistent) {
                this.delegate.setValue("");
            }
            if (!trimmed.isEmpty() && this.onSubmit != null) {
                this.onSubmit.accept(trimmed);
            }
        }

        public com.blacklist.module.setting.StringSetting delegate() {
            return this.delegate;
        }
    }
}
