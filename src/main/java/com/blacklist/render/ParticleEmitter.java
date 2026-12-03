/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.render;

import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleEngine;
import net.minecraft.util.math.Vec3d;

public final class ParticleEmitter {
    public Contact contact = Contact.NONE;
    public double groundY = Double.NaN;
    public Vec3d ringNormal = new Vec3d(0.0, 1.0, 0.0);
    public SpriteSet spriteSet = SpriteSet.DEFAULT;
    public Shape shape = Shape.POINT;
    public ParticleEngine.Style sprite = ParticleEngine.Style.Glow;
    public Blend blend = Blend.ADDITIVE;
    public EffectCurve.Alpha alpha = EffectCurve.Alpha.SMOOTH;
    public EffectCurve.Scale scale = EffectCurve.Scale.POP;
    public int count = 8;
    public int from = -1;
    public int to = -1;
    public int owner;
    public double minLife = 0.3;
    public double maxLife = 0.65;
    public double minSize = 0.04;
    public double maxSize = 0.1;
    public double width = 1.0;
    public double height = 1.0;
    public double depth = 1.0;
    public double speed = 0.7;
    public double spread = 1.0;
    public double upward = 0.3;
    public double gravity = 0.4;
    public double drag = 1.2;
    public double drift;
    public double turbulence = 0.2;
    public double orbit;
    public double rotation = 3.0;
    public double biasX;
    public double biasY;
    public double biasZ;
    public double radius = 1.0;
    public double thickness = 0.035;
    public double delay;
    public double verticalAmplitude;
    public double sidewaysAmplitude;
    public double motionPeriod = 5.0;
    public int maximum = 2048;
    public double distance = Double.NaN;
    public boolean referenceMotion;
    public boolean animatedColor;
    public double alphaPower = 1.0;
    public double rotationMin = Double.NaN;
    public boolean bloom = true;

    public static enum Contact {

        NONE,
        BOUNCE,
        SETTLE;

    }

    public static enum SpriteSet {

        DEFAULT("effects.png"),
        HITFX("hitfx.png"),
        BLOOM("bloom.png");
        public final String texture;

        private SpriteSet(String string2) {
            this.texture = string2;
        }

    }

    public static enum Shape {

        POINT,
        BOX,
        SPHERE,
        CYLINDER,
        RING;

    }

    public static enum Blend {

        ALPHA,
        ADDITIVE,
        PREMULTIPLIED_ALPHA;

    }
}

