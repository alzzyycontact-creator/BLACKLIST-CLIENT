/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.InventoryWalk
 *  com.blacklist.loader.InventoryWalk$Host
 *  com.blacklist.mixin.CreativeSearchAccessor
 *  com.blacklist.mixin.RecipeBookScreenAccessor
 *  com.blacklist.mixin.RecipeBookSearchAccessor
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.InventoryWalk;
import com.blacklist.mixin.CreativeSearchAccessor;
import com.blacklist.mixin.RecipeBookScreenAccessor;
import com.blacklist.mixin.RecipeBookSearchAccessor;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.screen.ingame.RecipeBookScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;

public final class m2
implements InventoryWalk {
    private static final int I = 16;
    private final Set<KeyBinding> v = new LinkedHashSet<KeyBinding>();

    public void tick(InventoryWalk.Host host, Screen screen) {
        String string = m2.M(host, screen);
        if (string != null) {
            this.release(screen);
            host.report(string);
            return;
        }
        List<KeyBinding> list = m2.a(host);
        for (KeyBinding keyBinding : List.copyOf(this.v)) {
            if (list.contains(keyBinding)) continue;
            keyBinding.setPressed(false);
            this.v.remove(keyBinding);
        }
        for (KeyBinding keyBinding : list) {
            keyBinding.setPressed(MovementControl.physicalKeyDown((KeyBinding)keyBinding));
            this.v.add(keyBinding);
        }
        host.report("Moving in inventory");
    }

    private static List<KeyBinding> a(InventoryWalk.Host host) {
        GameOptions gameOptions = MinecraftClient.getInstance().options;
        ArrayList<KeyBinding> arrayList = new ArrayList<KeyBinding>(List.of(gameOptions.forwardKey, gameOptions.backKey, gameOptions.leftKey, gameOptions.rightKey, gameOptions.jumpKey));
        if (host.sneak()) {
            arrayList.add(gameOptions.sneakKey);
        }
        if (host.sprint()) {
            arrayList.add(gameOptions.sprintKey);
        }
        return arrayList;
    }

    private static String M(InventoryWalk.Host host, Screen screen) {
        String string = host.blocked();
        if (string != null) {
            return string;
        }
        if (!(screen instanceof HandledScreen)) {
            return "Waiting for an inventory";
        }
        if (m2.W(screen)) {
            return "Paused while typing";
        }
        return null;
    }

    public static boolean W(Screen screen) {
        CreativeInventoryScreen creativeInventoryScreen;
        Element element;
        Element element2;
        Element element3 = screen.getFocused();
        for (int i2 = 0; i2 < 16 && element3 != null; ++i2) {
            if (element3 instanceof TextFieldWidget) {
                element2 = (TextFieldWidget)element3;
                return ((TextFieldWidget)element2).isActive();
            }
            if (!(element3 instanceof ParentElement) || (element = ((ParentElement)(element2 = (ParentElement)element3)).getFocused()) == element3) break;
            element3 = element;
        }
        if (screen instanceof CreativeInventoryScreen && (element = ((CreativeSearchAccessor)(creativeInventoryScreen = (CreativeInventoryScreen)screen)).blacklistSearchBox()) instanceof TextFieldWidget && ((TextFieldWidget)(element2 = element)).isActive()) {
            return true;
        }
        if (screen instanceof RecipeBookScreen) {
            TextFieldWidget textFieldWidget;
            RecipeBookScreen recipeBookScreen = (RecipeBookScreen)screen;
            element2 = ((RecipeBookScreenAccessor)recipeBookScreen).blacklistRecipeBook();
            return element2 != null && ((RecipeBookWidget)element2).isOpen() && (textFieldWidget = ((RecipeBookSearchAccessor)element2).blacklistSearchBox()) instanceof TextFieldWidget && ((TextFieldWidget)(element = textFieldWidget)).isActive();
        }
        return false;
    }

    public void release(Screen screen) {
        if (this.v.isEmpty()) {
            return;
        }
        for (KeyBinding keyBinding : this.v) {
            keyBinding.setPressed(screen == null && MovementControl.physicalKeyDown((KeyBinding)keyBinding));
        }
        this.v.clear();
    }

    public void close() {
        if (this.v.isEmpty()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.release(minecraftClient.currentScreen);
    }
}

