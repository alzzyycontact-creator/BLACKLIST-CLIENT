package com.blacklist.render;

import com.blacklist.module.modules.render.CustomGlint;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

/**
 * The bridge between {@link CustomGlint} and the vanilla glint check.
 *
 * <p>{@code ItemStack.hasGlint} is called from the item render path, the inventory screen
 * and the tooltip builder, all of which then decide whether to draw the enchantment foil.
 * Overriding that one boolean is enough to give an item our finish: the vanilla pipeline
 * still draws its glint layer, just at the moments we choose. That avoids reimplementing
 * item rendering, which would break every modded item with a custom model.
 *
 * <p>The class is separate from the module because the mixin runs inside vanilla code and
 * must not hold a module reference at class-load time; a static lookup is safe because it
 * resolves lazily on the first draw.
 */
public final class ItemGlint {
    private ItemGlint() {
    }

    /**
     * The glint answer for this stack, or null when the module has no opinion.
     *
     * <p>Returning null rather than false is what keeps the module from removing the glint
     * on ordinary enchanted items; it only ever adds the foil, never strips it. A stack the
     * server gave a glint keeps it regardless of our settings.
     */
    public static Boolean glintOverride(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CustomGlint module = instance();
        if (module == null || !module.isRuntimeActive()) {
            return null;
        }
        // Enchanted items already glint; leave the vanilla answer alone so the module only
        // extends the effect to plain items instead of fighting the enchantment system.
        if (Boolean.TRUE.equals(vanillaGlint(stack))) {
            return null;
        }
        if (!module.showsOn(stack)) {
            return null;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null) {
            return module.applies(net.minecraft.item.ItemDisplayContext.GUI) ? Boolean.TRUE : null;
        }
        return Boolean.TRUE;
    }

    /**
     * The vanilla answer, read without recursing through this mixin.
     *
     * <p>Called while the mixin is already inside {@code hasGlint}, so the enchantment
     * component is inspected directly rather than calling back into the hooked method.
     */
    private static Boolean vanillaGlint(ItemStack stack) {
        var enchantments = stack.get(net.minecraft.component.DataComponentTypes.ENCHANTMENTS);
        if (enchantments != null && !enchantments.isEmpty()) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /** The live module, or null while the client is still starting up. */
    private static CustomGlint instance() {
        try {
            return com.blacklist.loader.LoaderWorkspace.get() == null
                    ? null
                    : com.blacklist.loader.LoaderWorkspace.get().getModule(CustomGlint.class);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
