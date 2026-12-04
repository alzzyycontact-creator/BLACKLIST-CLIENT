/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ImpactBursts
 *  com.blacklist.loader.ImpactBursts$Recipe
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EffectCurve$Alpha
 *  com.blacklist.render.EffectCurve$Scale
 *  com.blacklist.render.ParticleContact$Trace
 *  com.blacklist.render.ParticleEmitter
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEmitter$Contact
 *  com.blacklist.render.ParticleEmitter$Shape
 *  com.blacklist.render.ParticleEmitter$SpriteSet
 *  com.blacklist.render.ParticleEngine
 *  com.blacklist.render.ParticleEngine$Style
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.ImpactBursts;
import com.blacklist.loader.features.render.r_;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class gk
implements ImpactBursts {
    private Vec3d U = Vec3d.ZERO;
    private final ParticleEmitter g = new ParticleEmitter();

    public void emit(ParticleEngine particleEngine, Vec3d vec3d, double d2, double d3, Box box, Vec3d vec3d2, Vec3d vec3d3, ParticleContact.Trace trace, ImpactBursts.Recipe recipe) {
        this.q(particleEngine, vec3d, d2, d3, r_.r(box, vec3d2, vec3d3, trace), recipe);
    }

    public void emitImpact(ParticleEngine particleEngine, Vec3d vec3d, double d2, double d3, Vec3d vec3d2, ImpactBursts.Recipe recipe) {
        this.q(particleEngine, vec3d, d2, d3, new r_(vec3d.add(0.0, d3 * 0.5, 0.0), vec3d2, vec3d.add(0.0, 0.035, 0.0), new Vec3d(0.0, 1.0, 0.0)), recipe);
    }

    public void q(ParticleEngine particleEngine, Vec3d vec3d, double d2, double d3, r_ r_2, ImpactBursts.Recipe recipe) {
        this.U = r_2.t();
        this.g.maximum = recipe.maximum();
        this.g.distance = recipe.distance();
        Vec3d vec3d2 = r_2.V();
        this.g.owner = 1;
        this.g.shape = ParticleEmitter.Shape.BOX;
        this.g.width = this.g.depth = Math.max(0.08, d2 * 0.45);
        this.g.height = Math.min(0.4, d3 * 0.22);
        this.g.from = recipe.from();
        this.g.to = recipe.to();
        this.g.bloom = recipe.bloom();
        this.g.delay = 0.0;
        this.g.contact = ParticleEmitter.Contact.NONE;
        this.g.groundY = r_2.g();
        this.g.ringNormal = r_2.c();
        this.g.animatedColor = false;
        this.g.referenceMotion = false;
        this.g.alphaPower = 1.0;
        this.g.rotationMin = Double.NaN;
        double d4 = recipe.amount() / 18.0;
        double d5 = recipe.size() / 0.08;
        double d6 = recipe.life() / 0.8;
        boolean bl = recipe.preset().equals("Heavy");
        boolean bl2 = recipe.preset().equals("Petal");
        boolean bl3 = recipe.preset().equals("Energy");
        boolean bl4 = recipe.preset().equals("Spark");
        ParticleEmitter.SpriteSet spriteSet = this.g.spriteSet = bl3 ? ParticleEmitter.SpriteSet.HITFX : ParticleEmitter.SpriteSet.DEFAULT;
        if (recipe.particles() && recipe.preset().equals("Bloom")) {
            this.g.spriteSet = ParticleEmitter.SpriteSet.BLOOM;
            this.g.shape = ParticleEmitter.Shape.POINT;
            this.g.sprite = ParticleEngine.Style.Glow;
            this.g.count = recipe.bloomCount();
            this.g.minSize = this.g.maxSize = recipe.bloomSize() * 0.5;
            this.g.minLife = this.g.maxLife = recipe.bloomLife();
            this.g.from = this.g.to = recipe.from();
            this.g.bloom = recipe.bloom();
            this.g.blend = ParticleEmitter.Blend.ADDITIVE;
            this.g.speed = recipe.bloomSpread() * 20.0;
            this.g.spread = 1.0;
            this.g.upward = 0.0;
            this.g.gravity = recipe.bloomGravity() * 400.0;
            this.g.drag = -Math.log(0.98) * 20.0;
            this.g.biasZ = 0.0;
            this.g.biasY = 0.0;
            this.g.biasX = 0.0;
            this.g.orbit = 0.0;
            this.g.drift = 0.0;
            this.g.turbulence = 0.0;
            this.g.referenceMotion = true;
            this.g.animatedColor = recipe.animatedColor();
            this.g.alpha = EffectCurve.Alpha.LINEAR;
            this.g.alphaPower = recipe.bloomFade();
            this.g.scale = EffectCurve.Scale.CONSTANT;
            this.g.rotationMin = Math.toRadians(20.0);
            this.g.rotation = Math.toRadians(80.0);
            particleEngine.emit(vec3d.add(0.0, d3 * 0.5 + 0.1, 0.0), this.g);
        } else if (recipe.particles() && recipe.preset().equals("BL")) {
            this.r(recipe, particleEngine, vec3d2, ParticleEngine.Style.Paper, 14.0 * d4, 0.32 * d5, 0.46 * d5, 1.4 * d6, 2.2 * d6, 1.25, 1.15, 0.22, ParticleEmitter.Blend.ALPHA);
        } else if (recipe.particles()) {
            this.r(recipe, particleEngine, vec3d2, ParticleEngine.Style.Glow, (double)(bl3 ? 10 : (bl4 || bl2 ? 4 : 6)) * d4, 0.065 * d5, 0.13 * d5, 0.3 * d6, 0.6 * d6, 0.35, 0.05, 0.35, ParticleEmitter.Blend.ADDITIVE);
            this.r(recipe, particleEngine, vec3d2, ParticleEngine.Style.Spark, (double)(bl2 ? 6 : (bl4 ? 36 : (bl ? 18 : (bl3 ? 12 : 8)))) * d4, 0.018 * d5, 0.04 * d5, 0.28 * d6, 0.55 * d6, bl ? 4.2 : 3.2, 0.8, 0.08, ParticleEmitter.Blend.ADDITIVE);
            this.r(recipe, particleEngine, vec3d2, bl2 ? ParticleEngine.Style.Petal : (bl ? ParticleEngine.Style.Shard : (bl3 ? ParticleEngine.Style.Diamond : (bl4 ? ParticleEngine.Style.Streak : ParticleEngine.Style.valueOf((String)recipe.particleType())))), (double)(bl2 ? 52 : (bl ? 38 : (bl3 ? 34 : (bl4 ? 14 : 36)))) * d4, (bl4 ? 0.025 : (bl ? 0.07 : 0.045)) * d5, (bl4 ? 0.065 : (bl ? 0.14 : 0.09)) * d5, (bl4 ? 0.35 : 0.65) * d6, (bl4 ? 0.7 : 1.2) * d6, bl2 ? 0.65 : (bl ? 1.8 : 1.1), bl2 ? 0.15 : (bl ? 1.5 : 0.45), bl2 ? 0.35 : (bl3 ? 0.4 : 0.1), ParticleEmitter.Blend.ALPHA);
        }
        if (recipe.particles() && recipe.hitTrails() && !recipe.preset().equals("Bloom")) {
            this.r(recipe, particleEngine, vec3d2, ParticleEngine.Style.Streak, 6.0 * d4, 0.025 * d5, 0.055 * d5, 0.25 * d6, 0.5 * d6, 3.0, 0.1, 0.0, ParticleEmitter.Blend.ADDITIVE);
        }
        if (recipe.rings()) {
            this.g.animatedColor = false;
            this.g.referenceMotion = false;
            this.g.contact = ParticleEmitter.Contact.NONE;
            this.g.delay = 0.0;
            this.g.alphaPower = 1.0;
            this.g.rotationMin = Double.NaN;
            this.g.spriteSet = bl3 ? ParticleEmitter.SpriteSet.HITFX : ParticleEmitter.SpriteSet.DEFAULT;
            this.g.from = recipe.from();
            this.g.to = recipe.to();
            this.g.bloom = recipe.bloom();
            this.g.shape = ParticleEmitter.Shape.POINT;
            this.g.sprite = ParticleEngine.Style.Ring;
            this.g.count = 1;
            this.g.minLife = this.g.maxLife = recipe.ringFade();
            this.g.radius = recipe.ringSize() * recipe.ringSpeed();
            this.g.thickness = recipe.thickness();
            this.g.blend = ParticleEmitter.Blend.ADDITIVE;
            this.g.alpha = EffectCurve.Alpha.QUICK_FADE;
            particleEngine.emit(r_2.h(), this.g);
            if (bl || bl3) {
                this.g.delay = 0.075;
                this.g.radius *= 1.25;
                particleEngine.emit(r_2.h().add(r_2.c().multiply(0.005)), this.g);
            }
        }
    }

    private void r(ImpactBursts.Recipe recipe, ParticleEngine particleEngine, Vec3d vec3d, ParticleEngine.Style style, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, ParticleEmitter.Blend blend) {
        boolean bl = style == ParticleEngine.Style.Spark || style == ParticleEngine.Style.Streak;
        boolean bl2 = style == ParticleEngine.Style.Glow;
        this.g.contact = style == ParticleEngine.Style.Shard ? ParticleEmitter.Contact.BOUNCE : ParticleEmitter.Contact.NONE;
        this.g.delay = bl2 || bl ? 0.0 : 0.025;
        ParticleEmitter.Shape shape = this.g.shape = bl2 ? ParticleEmitter.Shape.BOX : ParticleEmitter.Shape.SPHERE;
        this.g.upward = (style == ParticleEngine.Style.Cash || style == ParticleEngine.Style.Paper) ? 0.65 : (style == ParticleEngine.Style.Petal ? 0.35 : 0.15);
        this.g.from = bl ? ColorUtil.mix((int)recipe.from(), (int)-1, (double)0.65) : ColorUtil.alpha((int)recipe.from(), (double)(bl2 ? 0.52 : 0.92));
        this.g.to = ColorUtil.alpha((int)recipe.to(), (double)(bl2 ? 0.16 : 0.65));
        if (style == ParticleEngine.Style.Cash || style == ParticleEngine.Style.Paper) {
            this.g.to = -1;
            this.g.from = -1;
        }
        this.g.bloom = recipe.bloom() && blend == ParticleEmitter.Blend.ADDITIVE;
        this.g.spread = bl ? 0.65 : 1.0;
        double d11 = style == ParticleEngine.Style.Spark || style == ParticleEngine.Style.Streak ? d7 * 0.95 : 0.0;
        this.g.biasX = this.U.x * d11;
        this.g.biasY = this.U.y * d11;
        this.g.biasZ = this.U.z * d11;
        this.g.sprite = style;
        this.g.count = (int)Math.round(d2);
        this.g.minSize = d3;
        this.g.maxSize = d4;
        this.g.minLife = d5;
        this.g.maxLife = d6;
        this.g.speed = bl ? d7 * 0.3 : d7;
        this.g.gravity = d8;
        this.g.turbulence = d9;
        this.g.blend = blend;
        double d12 = bl ? 2.4 : (this.g.drag = style == ParticleEngine.Style.Petal ? 0.8 : 1.4);
        this.g.rotation = (style == ParticleEngine.Style.Cash || style == ParticleEngine.Style.Paper) ? 3.2 : (style == ParticleEngine.Style.Petal ? 2.1 : (style == ParticleEngine.Style.Shard ? 5.0 : 3.0));
        EffectCurve.Alpha alpha = this.g.alpha = bl2 ? EffectCurve.Alpha.QUICK_FADE : EffectCurve.Alpha.HOLD_FADE;
        this.g.scale = bl2 ? EffectCurve.Scale.POP : (bl ? EffectCurve.Scale.SHRINK : EffectCurve.Scale.CONSTANT);
        particleEngine.emit(vec3d, this.g);
    }
}

