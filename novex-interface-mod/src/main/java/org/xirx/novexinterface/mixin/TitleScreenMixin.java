package org.xirx.novexinterface.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xirx.novexinterface.screen.NovexControlScreen;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void novex$addControlCenterButton(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(
                Component.literal("NOVEX"),
                button -> Minecraft.getInstance().gui.setScreen(new NovexControlScreen(this))
        ).bounds(this.width - 104, 8, 96, 20).build());
    }
}
