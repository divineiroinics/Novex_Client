package org.xirx.novexinterface.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NovexControlScreen extends Screen {
    private final Screen parent;
    private String activeSection = "Overview";

    public NovexControlScreen(Screen parent) {
        super(Component.literal("NOVEX Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 92;
        String[] sections = {"Overview", "Modules", "Keybinds", "HUD Editor", "Profiles", "Performance"};
        for (int i = 0; i < sections.length; i++) {
            final String section = sections[i];
            this.addRenderableWidget(Button.builder(Component.literal(section), button -> {
                activeSection = section;
                rebuildWidgets();
            }).bounds(left, top + i * 27, 112, 22).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(this.width / 2 + 38, this.height / 2 + 66, 112, 22).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        drawCentered(graphics, "NOVEX CLIENT", this.width / 2 + 48, this.height / 2 - 86, 0xFFFFFFFF);
        drawCentered(graphics, activeSection, this.width / 2 + 48, this.height / 2 - 50, 0xFF8DB7FF);
        drawCentered(graphics, "NOVEX control centre", this.width / 2 + 48, this.height / 2 - 30, 0xFFE5EAF2);
        drawCentered(graphics, "Interface sections are being connected to their APIs.", this.width / 2 + 48, this.height / 2 - 12, 0xFF9AA7B8);
    }

    private void drawCentered(GuiGraphicsExtractor graphics, String text, int centerX, int y, int color) {
        graphics.text(this.font, text, centerX - this.font.width(text) / 2, y, color, false);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
