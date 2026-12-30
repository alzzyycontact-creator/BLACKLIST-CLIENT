package com.blacklist.mixin;

import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={RecipeBookScreen.class})
public interface RecipeBookScreenAccessor {
    @Accessor(value="recipeBook")
    public RecipeBookWidget<?> blacklistRecipeBook();
}

