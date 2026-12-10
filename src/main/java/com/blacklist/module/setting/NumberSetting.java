/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.setting;

import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public class NumberSetting
extends Setting<Double> {
    private final double U;
    private final double P;
    private final double f;
    private NumberSetting M;
    private NumberSetting K;
    private String a;
    private boolean W;
    private static final String[] A = new String[]{"K", "M", "B", "T"};

    public NumberSetting(Module module, String string, String string2, double d, double d2, double d3, double d4) {
        this(string, string2, d, d2, d3, d4);
    }

    public NumberSetting(String string, String string2, double d, double d2, double d3, double d4) {
        super(string, string2, d);
        this.U = d2;
        this.P = d3;
        this.f = d4;
    }

    @Override
    public void setValue(Double d) {
        if (d == null || !Double.isFinite(d)) {
            throw new IllegalArgumentException("Non-finite number");
        }
        d = Math.max(this.U, Math.min(this.P, d));
        d = this.U + (double)Math.round((d - this.U) / this.f) * this.f;
        d = (double)Math.round(d * 1000.0) / 1000.0;
        super.setValue(Math.clamp(d, this.U, this.P));
    }

    public NumberSetting compactAmount() {
        this.W = true;
        return this;
    }

    public boolean isCompactAmount() {
        return this.W;
    }

    public static String compact(double d) {
        BigDecimal bigDecimal = BigDecimal.valueOf(d).stripTrailingZeros();
        for (int i = A.length - 1; i >= 0; --i) {
            BigDecimal bigDecimal2 = bigDecimal.movePointLeft(3 * (i + 1)).stripTrailingZeros();
            if (bigDecimal2.abs().compareTo(BigDecimal.ONE) < 0 || bigDecimal2.scale() > 2) continue;
            return bigDecimal2.toPlainString() + A[i];
        }
        return bigDecimal.scale() < 0 ? bigDecimal.setScale(0).toPlainString() : bigDecimal.toPlainString();
    }

    public static double parseAmount(String string) {
        String string2 = string.strip().replace(",", "").replace("_", "").replace(" ", "").replace("$", "").toUpperCase(Locale.ROOT);
        if (string2.isEmpty()) {
            throw new NumberFormatException("Empty amount");
        }
        int n = 0;
        char c = string2.charAt(string2.length() - 1);
        for (int i = 0; i < A.length; ++i) {
            if (c != A[i].charAt(0)) continue;
            n = 3 * (i + 1);
            string2 = string2.substring(0, string2.length() - 1);
        }
        if (string2.isEmpty() || !string2.matches("[0-9]*\\.?[0-9]*")) {
            throw new NumberFormatException("Not an amount: " + string);
        }
        return new BigDecimal(string2).movePointRight(n).doubleValue();
    }

    public NumberSetting rangeWith(NumberSetting numberSetting) {
        if (numberSetting == this || numberSetting.U != this.U || numberSetting.P != this.P || numberSetting.f != this.f) {
            throw new IllegalArgumentException("Range bounds must share limits and step");
        }
        this.M = numberSetting;
        numberSetting.K = this;
        return this;
    }

    public NumberSetting rangeUpper() {
        return this.M;
    }

    public boolean isRangeUpper() {
        return this.K != null;
    }

    public NumberSetting decimalUnit(String string) {
        this.a = Objects.requireNonNull(string);
        return this;
    }

    public boolean hasDecimalUnit() {
        return this.a != null;
    }

    public String unit() {
        return this.a;
    }

    public String getDisplayValue() {
        if (this.M != null) {
            return String.format(Locale.US, "%.1f - %.1f", this.getValue(), this.M.getValue());
        }
        if (this.a != null) {
            return String.format(Locale.US, "%.1f%s", this.getValue(), this.a);
        }
        if (this.W) {
            return NumberSetting.compact((Double)this.getValue());
        }
        return this.getValueAsString();
    }

    public String getWidestDisplayValue() {
        if (this.M != null) {
            return String.format(Locale.US, "%.1f - %.1f", this.P, this.P);
        }
        if (this.a != null) {
            return String.format(Locale.US, "%.1f%s", this.P, this.a);
        }
        return this.getValueAsString();
    }

    public double getMin() {
        return this.U;
    }

    public double getMax() {
        return this.P;
    }

    public double getStep() {
        return this.f;
    }

    public double getPercent() {
        return ((Double)this.getValue() - this.U) / (this.P - this.U);
    }

    public void setFromPercent(double d) {
        this.setValue(this.U + (this.P - this.U) * Math.max(0.0, Math.min(1.0, d)));
    }

    public String getEditValueAsString() {
        if (this.W) {
            return NumberSetting.compact((Double)this.getValue());
        }
        return BigDecimal.valueOf((Double)this.getValue()).stripTrailingZeros().toPlainString();
    }

    public void setFromEditString(String string) {
        double d;
        double d2 = d = this.W ? NumberSetting.parseAmount(string) : Double.parseDouble(string);
        if (Double.compare(d, (Double)this.getValue()) != 0) {
            this.setValue(d);
        }
    }

    @Override
    public String getValueAsString() {
        if (this.W) {
            return NumberSetting.compact((Double)this.getValue());
        }
        if (this.f >= 1.0) {
            return String.valueOf((int)((Double)this.getValue()).doubleValue());
        }
        return String.format(Locale.ROOT, "%.1f", this.getValue());
    }
}

