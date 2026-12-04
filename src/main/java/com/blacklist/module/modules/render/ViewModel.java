/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.util.math.RotationAxis
 *  org.joml.Quaternionfc
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Poses;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class ViewModel
extends Module {
    public static final double MIN_SCALE = 0.1;
    public static final double MAX_SCALE = 2.0;
    private static final int j = 2;
    private final HandSettings o = this.e("Main", "main hand");
    private final HandSettings F = this.e("Off", "offhand");
    private final NumberSetting W = this.U("Swing Speed", "Speed", "How fast your hits animate. 1 is normal, lower is slower, higher is faster", 1.0, 0.25, 3.0, 0.25);
    private static ViewModel c;

    public ViewModel() {
        super("ViewModel", "Resize, move and rotate the item in each hand and change swing speed. You can drag the hands around while chat is open", Category.VISUALS, -1);
        c = this;
    }

    public static ViewModel getInstance() {
        return c;
    }

    public List<Setting<?>> swingSettings() {
        return List.of(this.W);
    }

    public List<Setting<?>> mainHandSettings() {
        return this.o.settings();
    }

    public List<Setting<?>> offHandSettings() {
        return this.F.settings();
    }

    public int swingDuration(int n) {
        double d = (Double)this.W.getValue();
        return d == 1.0 ? n : Math.max(2, (int)Math.round((double)n / d));
    }

    private HandSettings f(Hand hand2) {
        return hand2 == Hand.OFF_HAND ? this.F : this.o;
    }

    public void translate(MatrixStack matrixStack, Hand hand2, boolean bl) {
        HandSettings hand = this.f(hand2);
        matrixStack.translate((double)(bl ? -1 : 1) * (Double)hand.x().getValue(), ((Double)hand.y().getValue()).doubleValue(), ((Double)hand.z().getValue()).doubleValue());
    }

    public void shapeItem(MatrixStack matrixStack, Hand hand2, boolean bl) {
        HandSettings hand = this.f(hand2);
        float f = bl ? -1.0f : 1.0f;
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotationDegrees(((Double)hand.pitch().getValue()).floatValue()));
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotationDegrees(f * ((Double)hand.yaw().getValue()).floatValue()));
        Poses.rotate(matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotationDegrees(f * ((Double)hand.roll().getValue()).floatValue()));
        float f2 = ((Double)hand.scale().getValue()).floatValue();
        matrixStack.scale(f2, f2, f2);
    }

    public void shapeArm(MatrixStack matrixStack, Hand hand2, boolean bl) {
        float f = (float)(bl ? 6 : -6) / 16.0f;
        float f2 = 0.75f;
        matrixStack.translate(f, f2, 0.0f);
        this.shapeItem(matrixStack, hand2, bl);
        matrixStack.translate(-f, -f2, 0.0f);
    }

    public double scale(Hand hand2) {
        return (Double)this.f(hand2).scale().getValue();
    }

    public double offsetX(Hand hand2) {
        return (Double)this.f(hand2).x().getValue();
    }

    public double offsetY(Hand hand2) {
        return (Double)this.f(hand2).y().getValue();
    }

    public void place(Hand hand2, double d, double d2) {
        HandSettings hand = this.f(hand2);
        hand.x().setValue(d);
        hand.y().setValue(d2);
    }

    public void resize(Hand hand2, double d) {
        HandSettings hand = this.f(hand2);
        hand.scale().setValue((Double)hand.scale().getValue() + d * 0.05);
    }

    public void resetPlacement(Hand hand2) {
        HandSettings hand = this.f(hand2);
        for (NumberSetting numberSetting : List.of(hand.scale(), hand.x(), hand.y(), hand.z())) {
            numberSetting.reset();
        }
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("ViewModel", "Active: main {}x, offhand {}x, swing speed {}x", this.o.scale().getValue(), this.F.scale().getValue(), this.W.getValue());
    }

    @Override
    public void onDisable() {
        BlacklistLog.info("ViewModel", "Hands returned to vanilla placement", new Object[0]);
    }

    private HandSettings e(String string, String string2) {
        return new HandSettings(this.U(string + " Scale", "Size", "Size of the " + string2 + " item or arm", 1.0, 0.1, 2.0, 0.05), this.U(string + " X", "Sideways", "Positive moves the " + string2 + " outward", 0.0, -2.5, 2.5, 0.01), this.U(string + " Y", "Height", "Vertical offset of the " + string2, 0.0, -2.0, 2.0, 0.01), this.U(string + " Z", "Depth", "Negative moves the " + string2 + " away from you", 0.0, -2.0, 1.0, 0.01), this.U(string + " Pitch", "Pitch", "Tilt of the " + string2 + " item", 0.0, -180.0, 180.0, 1.0), this.U(string + " Yaw", "Yaw", "Turn of the " + string2 + " item", 0.0, -180.0, 180.0, 1.0), this.U(string + " Roll", "Roll", "Roll of the " + string2 + " item", 0.0, -180.0, 180.0, 1.0));
    }

    private NumberSetting U(String string, String string2, String string3, double d, double d2, double d3, double d4) {
        NumberSetting numberSetting = this.addSetting(new NumberSetting(string, string3, d, d2, d3, d4));
        numberSetting.label(string2);
        return numberSetting;
    }

    private record HandSettings(NumberSetting scale, NumberSetting x, NumberSetting y, NumberSetting z, NumberSetting pitch, NumberSetting yaw, NumberSetting roll) {
        List<Setting<?>> settings() {
            return List.of(this.scale, this.x, this.y, this.z, this.pitch, this.yaw, this.roll);
        }
    }
}

