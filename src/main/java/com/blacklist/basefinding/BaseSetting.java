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

        public void set(boolean value) {
            this.delegate.setValue(value);
        }

        public void toggle() {
            this.set(!this.value());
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
        private String[] labels;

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

        /**
         * Names for the values of a whole-number setting.
         *
         * <p>Kept so the ported call sites read the same. The client's slider shows the
         * number, not the name, so the labels are remembered and handed back rather than
         * drawn; a caller that wants the name can ask for it.
         */
        public Num labelled(String... names) {
            this.labels = names;
            return this;
        }

        /** The label for the current value, or null when this setting has none. */
        public String label() {
            if (this.labels == null) {
                return null;
            }
            int index = this.intValue() - (int) Math.round(this.delegate.getMin());
            return index >= 0 && index < this.labels.length ? this.labels[index] : null;
        }

        public NumberSetting delegate() {
            return this.delegate;
        }
    }

    /**
     * A colour.
     *
     * <p>The ported modules carried a hue and saturation and derived a packed colour from
     * them. The client's own colour control stores a packed colour directly, so this keeps
     * the original construction and hands back the same packed value the modules expect.
     */
    public static final class Hue {
        private final com.blacklist.module.setting.ColorSetting delegate;
        private float hue;
        private float saturation;
        private float value;

        public Hue(String name, float hue) {
            this(name, hue, 0.78f, 1.0f);
        }

        private Hue(String name, float hue, float saturation, float value) {
            this.hue = hue;
            this.saturation = saturation;
            this.value = value;
            this.delegate = new com.blacklist.module.setting.ColorSetting(name, name, packed(hue, saturation, value));
        }

        /*
         * The wheel adjusts this colour rather than producing a new one.
         *
         * Returning a fresh Hue used to be harmless because the caller kept its own field
         * pointing at the original, but the setting registered with the module is the one
         * created here: a copy meant the config file described a colour nobody drew, and
         * the reader rejected it as "Expected number" on the next start. Mutating in place
         * keeps the registered setting and the drawing code looking at the same object.
         */
        public Hue wheel(float sat, float val) {
            this.saturation = sat;
            this.value = val;
            this.delegate.setValue(packed(this.hue, this.saturation, this.value));
            return this;
        }

        public Hue wheel() {
            return this.wheel(0.78f, 1.0f);
        }

        /** The colour as drawn: read back from the stored setting, so an edit sticks. */
        public int rgb() {
            Object stored = this.delegate.getValue();
            return stored instanceof Number number ? number.intValue() & 0x00FFFFFF
                    : packed(this.hue, this.saturation, this.value) & 0x00FFFFFF;
        }

        public int argb(int alpha) {
            return (alpha << 24) | (this.rgb() & 0x00FFFFFF);
        }

        public com.blacklist.module.setting.ColorSetting delegate() {
            return this.delegate;
        }

        /**
         * HSV to packed RGB.
         *
         * <p>Written out rather than taken from a helper so the arithmetic is visible: the
         * six sectors each blend two of the three channels, and the third is fixed at the
         * sector's floor or ceiling.
         */
        private static int packed(float h, float s, float v) {
            int sector = (int) (h * 6.0f) % 6;
            float f = h * 6.0f - (float) (int) (h * 6.0f);
            float p = v * (1.0f - s);
            float q = v * (1.0f - f * s);
            float t = v * (1.0f - (1.0f - f) * s);
            float r;
            float g;
            float b;
            switch (Math.max(0, sector)) {
                case 0 -> { r = v; g = t; b = p; }
                case 1 -> { r = q; g = v; b = p; }
                case 2 -> { r = p; g = v; b = t; }
                case 3 -> { r = p; g = q; b = v; }
                case 4 -> { r = t; g = p; b = v; }
                default -> { r = v; g = p; b = q; }
            }
            return ((int) (r * 255.0f) << 16) | ((int) (g * 255.0f) << 8) | (int) (b * 255.0f);
        }
    }

    /**
     * A button that runs once when pressed.
     *
     * <p>The client's settings screen has no button row, so this surfaces as a switch that
     * flips itself back off: turning it on is the press. That keeps the action reachable
     * without adding a control type the screen cannot draw.
     */
    public static final class Button {
        private final String name;
        private final Runnable action;

        public Button(String name, Runnable action) {
            this.name = name;
            this.action = action;
        }

        public String name() {
            return this.name;
        }

        public void press() {
            if (this.action != null) {
                this.action.run();
            }
        }
    }

    /** A free text box, used for the command the random-teleport finder repeats. */
    public static final class Text {
        private final com.blacklist.module.setting.StringSetting delegate;
        private final Consumer<String> onSubmit;
        private boolean persistent;
        /** Longest accepted text; the ported finders set this directly. */
        public int maxLen = 32;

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
