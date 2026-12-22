package dev.buildwithoutreason.deathstats.mixin.v26_2;

import dev.buildwithoutreason.deathstats.DeathPanel;
import dev.buildwithoutreason.deathstats.v26_2.ScreenCanvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DrawMixin extends Screen implements DeathPanel.Holder {
    private DrawMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void deathstats$draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        deathstats$panel().draw(new ScreenCanvas(graphics, font), font);
    }
}
