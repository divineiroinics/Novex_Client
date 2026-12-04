package org.xirx.novex;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** First usable in-game NOVEX module browser. */
public final class NovexScreen extends Screen {
    private final Screen parent;
    private final List<ButtonWidget> moduleButtons = new ArrayList<>();
    private int page;

    public NovexScreen(Screen parent) {
        super(Text.literal("NOVEX Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        moduleButtons.clear();
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 75;
        int index = 0;
        for (NovexModules.ModuleDefinition module : NovexModules.all()) {
            final String id = module.id();
            int y = top + index * 25;
            if (y > this.height - 45) break;
            ButtonWidget button = ButtonWidget.builder(moduleLabel(module), widget -> {
                NovexModules.setEnabled(id, !NovexModules.isEnabled(id));
                widget.setMessage(moduleLabel(module));
            }).dimensions(left, y, 300, 20).build();
            moduleButtons.add(button);
            addDrawableChild(button);
            index++;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> close())
                .dimensions(this.width / 2 - 50, this.height - 30, 100, 20).build());
    }

    private Text moduleLabel(NovexModules.ModuleDefinition module) {
        return Text.literal((NovexModules.isEnabled(module.id()) ? "[ON] " : "[OFF] ")
                + module.displayName() + "  •  " + module.category().name());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "NOVEX CLIENT", this.width / 2, this.height / 2 - 105, 0x55FFAA);
        context.drawCenteredTextWithShadow(textRenderer, "Modules  •  click to toggle  •  settings save automatically",
                this.width / 2, this.height / 2 - 91, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
