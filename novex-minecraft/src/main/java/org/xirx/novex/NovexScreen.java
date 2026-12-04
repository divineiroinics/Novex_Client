package org.xirx.novex;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** First usable in-game NOVEX module browser for Minecraft 26.3+. */
public final class NovexScreen extends Screen {
    private final Screen parent;

    public NovexScreen(Screen parent) {
        super(Component.literal("NOVEX Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int top = Math.max(48, this.height / 2 - (NovexModules.all().size() * 13));
        int index = 0;

        for (NovexModules.ModuleDefinition module : NovexModules.all()) {
            final String id = module.id();
            int y = top + index * 25;
            if (y > this.height - 42) break;

            addRenderableWidget(Button.builder(moduleLabel(module), button -> {
                NovexModules.setEnabled(id, !NovexModules.isEnabled(id));
                button.setMessage(moduleLabel(module));
            }).bounds(left, y, 300, 20).build());
            index++;
        }

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(this.width / 2 - 50, this.height - 30, 100, 20).build());
    }

    private Component moduleLabel(NovexModules.ModuleDefinition module) {
        return Component.literal((NovexModules.isEnabled(module.id()) ? "[ON] " : "[OFF] ")
                + module.displayName() + "  •  " + module.category().name());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.text(this.font, "NOVEX CLIENT", this.width / 2 - this.font.width("NOVEX CLIENT") / 2,
                18, 0xFF55FFAA, true);
        graphics.text(this.font, "Modules  •  click to toggle  •  settings save automatically",
                this.width / 2 - this.font.width("Modules  •  click to toggle  •  settings save automatically") / 2,
                32, 0xFFFFFFFF, true);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
