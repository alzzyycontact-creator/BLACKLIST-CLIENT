package com.blacklist.gui;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.AuroraSky;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.Glass;
import com.blacklist.module.modules.render.ShaderPackCheck;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.StarfallSky;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Home "Shaders" destination: toggles for the sky/visual shader modules. */
public final class MenuShadersScreen extends Screen {
    private static final Class<?>[] MODULES = {
            SkyShader.class, AuroraSky.class, StarfallSky.class, CustomSky.class, Glass.class, ShaderPackCheck.class
    };

    private final Screen parent;

    public MenuShadersScreen(Screen parent) {
        super(Text.literal("Shaders"));
        this.parent = parent;
    }

    @Override protected void init() {
        int x = width / 2 - 110, y = height / 2 - 90;
        int row = 0;
        for (Class<?> type : MODULES) {
            Module module = null;
            try {
                module = LoaderWorkspace.get().getModule((Class) type);
            } catch (RuntimeException ignored) {
            }
            final Module target = module;
            String label = target == null
                    ? type.getSimpleName() + " (unavailable)"
                    : target.getDisplayName() + ": " + (target.isEnabled() ? "ON" : "OFF");
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
                if (target != null) target.setEnabled(!target.isEnabled());
                this.clearChildren();
                this.init();
            }).dimensions(x, y + row * 24, 220, 20).build());
            row++;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> client.setScreen(parent))
                .dimensions(x, y + row * 24 + 6, 220, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 118, 0xffffffff);
        context.drawCenteredTextWithShadow(textRenderer, "Toggle sky and visual shader modules.", width / 2, height / 2 - 103, 0xffcccccc);
    }

    @Override public void close() { client.setScreen(parent); }
}
