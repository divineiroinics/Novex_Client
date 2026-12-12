package org.xirx.novexinterface.screen;

import net.minecraft.client.gui.GuiGraphics;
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, "NOVEX CLIENT", this.width / 2 + 48, this.height / 2 - 86, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, activeSection, this.width / 2 + 48, this.height / 2 - 50, 0xFF8DB7FF);
        graphics.drawCenteredString(this.font, "NOVEX control centre", this.width / 2 + 48, this.height / 2 - 30, 0xFFE5EAF2);
        graphics.drawCenteredString(this.font, "Section UI is being connected to the mod and profile APIs.", this.width / 2 + 48, this.height / 2 - 12, 0xFF9AA7B8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
