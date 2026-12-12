package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.CustomGlintContract;

/**
 * Turns a position on an item's foil into a colour.
 *
 * <p>The reference client ships this contract but no kernel, so the colour maths is
 * written here from the preset descriptions it does ship: each of the twelve presets is
 * a pair of waves over the texture coordinate plus, where the name calls for it, a
 * twinkle or a travelling band.
 *
 * <p>The inputs are the same as the contract's: which preset, the position on the item,
 * the elapsed time in seconds, and the three size controls the module exposes. The
 * result is premultiplied-free ARGB with a fixed alpha, because the caller blends it over
 * the item.
 */
public final class CustomGlintKernel
implements CustomGlintContract {
    /** Preset names, in the order the reference client lists them. */
    public static final String[] PRESETS = {
        "Default", "Galaxy", "Ender", "Void", "Toxic", "Amethyst",
        "Cyber", "Solar", "Prismatic", "Abyss", "Aurora", "Inferno"
    };

    @Override
    public int pixel(String preset, float u, float v, double time, float detail, SizeData size) {
        float energy = size == null ? 1.0f : size.energy();
        float detailScale = detail <= 0.0f ? 1.0f : detail;
        double t = time;

        return switch (preset == null ? "Default" : preset) {
            case "Galaxy" -> {
                // Two drifting nebulae plus a sparse starfield keyed to the coordinate.
                double a = Math.sin((u * 6.0 + t * 0.25) * detailScale)
                        * Math.cos((v * 5.0 - t * 0.18) * detailScale);
                double b = Math.sin((u * 13.0 - v * 9.0 + t * 0.45) * detailScale);
                float stars = hash(u, v) > 0.985 ? 1.0f : 0.0f;
                yield argb(0.18 + 0.22 * a, 0.12 + 0.20 * b, 0.45 + 0.30 * a * b, stars, energy);
            }
            case "Ender" -> {
                double ripple = Math.sin((Math.hypot(u - 0.5, v - 0.5) * 22.0 - t * 1.4) * detailScale);
                double spark = Math.sin((u * 30.0 + v * 22.0 + t * 0.9) * detailScale);
                yield argb(0.42 + 0.18 * ripple, 0.10 + 0.34 * spark, 0.66 + 0.24 * ripple, 0.0f, energy);
            }
            case "Void" -> {
                double wave = Math.sin((u * 8.0 + v * 6.0 + t * 0.6) * detailScale);
                double seam = Math.cos((u * 40.0 - t * 1.6) * detailScale);
                yield argb(0.16 + 0.10 * wave, 0.06, 0.34 + 0.22 * wave + 0.12 * Math.abs(seam), 0.0f, energy);
            }
            case "Toxic" -> {
                double pulse = 0.5 + 0.5 * Math.sin(t * 1.2 + u * 5.0 * detailScale);
                double pool = Math.sin((v * 12.0 - t * 0.8) * detailScale);
                yield argb(0.30 * pool, 0.62 + 0.30 * pulse, 0.18, 0.0f, energy);
            }
            case "Amethyst" -> {
                double facet = Math.abs(Math.sin((u * 9.0) * detailScale) - Math.cos((v * 11.0 + t * 0.4) * detailScale));
                yield argb(0.52 + 0.22 * facet, 0.32 + 0.16 * facet, 0.78 + 0.20 * facet, 0.0f, energy);
            }
            case "Cyber" -> {
                // A grid of lines with a signal sweeping across it.
                double gridU = Math.abs(((u * 12.0 + t * 1.2 * detailScale) % 1.0) - 0.5);
                double gridV = Math.abs(((v * 12.0) % 1.0) - 0.5);
                double line = gridU > 0.44 || gridV > 0.44 ? 1.0 : 0.0;
                double sweep = Math.max(0.0, Math.sin((u * 3.0 - t * 1.1) * detailScale));
                yield argb(0.10 + 0.30 * sweep, 0.55 + 0.40 * line, 0.75 + 0.25 * sweep, 0.0f, energy);
            }
            case "Solar" -> {
                double flare = 0.5 + 0.5 * Math.sin((u * 4.0 + v * 3.0 - t * 1.0) * detailScale);
                double ember = hash(u * 3.0f, v * 3.0f) > 0.96 ? 1.0f : 0.0f;
                yield argb(0.85 + 0.15 * flare, 0.42 + 0.36 * flare, 0.10, ember, energy);
            }
            case "Prismatic" -> {
                float hue = (float) ((u * 0.6 + v * 0.4 - t * 0.12) % 1.0);
                if (hue < 0.0f) {
                    hue += 1.0f;
                }
                int rgb = java.awt.Color.HSBtoRGB(hue, 0.62f, 1.0f);
                yield scale(rgb, energy);
            }
            case "Abyss" -> {
                double current = Math.sin((v * 9.0 + Math.sin(u * 4.0) * 2.0 - t * 0.7) * detailScale);
                double crest = Math.max(0.0, Math.sin((v * 16.0 - t * 1.3) * detailScale));
                yield argb(0.06, 0.22 + 0.24 * current, 0.48 + 0.34 * current + 0.24 * crest, 0.0f, energy);
            }
            case "Aurora" -> {
                double curtain = Math.sin((u * 3.0 + Math.sin(v * 4.0 + t * 0.5) * 1.5) * detailScale);
                double blend = Math.max(0.0, curtain);
                yield argb(0.20 + 0.30 * blend, 0.70 + 0.25 * blend, 0.62 + 0.20 * (1.0 - blend), 0.0f, energy);
            }
            case "Inferno" -> {
                double tongue = Math.max(0.0, Math.sin((v * 10.0 - t * 2.2 + Math.sin(u * 7.0) * 0.8) * detailScale));
                double ember = hash(u * 5.0f, (float) (v * 5.0 + t * 0.3)) > 0.95 ? 1.0f : 0.0f;
                yield argb(0.88 * tongue, 0.30 * tongue + 0.20 * ember, 0.06, ember, energy);
            }
            default -> {
                // "Default": the classic sweeping foil, angled so it crosses the item.
                double sweep = 0.5 + 0.5 * Math.sin((u * 7.0 + v * 5.0 - t * 1.1) * detailScale);
                yield argb(0.55 + 0.35 * sweep, 0.42 + 0.34 * sweep, 0.88, 0.0f, energy);
            }
        };
    }

    /** Cheap deterministic 0..1 noise for the twinkle and ember passes. */
    private static double hash(double u, double v) {
        int h = Float.floatToIntBits((float) (u * 91.7)) * 73856093
                ^ Float.floatToIntBits((float) (v * 47.3)) * 19349663;
        return ((h >>> 8) & 0xFFFF) / 65535.0;
    }

    private static int argb(double r, double g, double b, float white, float energy) {
        r = Math.clamp(r + white, 0.0, 1.0) * energy;
        g = Math.clamp(g + white, 0.0, 1.0) * energy;
        b = Math.clamp(b + white, 0.0, 1.0) * energy;
        return 0xFF000000
                | ((int) Math.round(Math.clamp(r, 0.0, 1.0) * 255.0) << 16)
                | ((int) Math.round(Math.clamp(g, 0.0, 1.0) * 255.0) << 8)
                | (int) Math.round(Math.clamp(b, 0.0, 1.0) * 255.0);
    }

    private static int scale(int rgb, float energy) {
        int r = (int) Math.round(((rgb >> 16) & 0xFF) * energy);
        int g = (int) Math.round(((rgb >> 8) & 0xFF) * energy);
        int b = (int) Math.round((rgb & 0xFF) * energy);
        return 0xFF000000 | (Math.clamp(r, 0, 255) << 16) | (Math.clamp(g, 0, 255) << 8) | Math.clamp(b, 0, 255);
    }
}
