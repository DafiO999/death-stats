package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathStats;
import dev.buildwithoutreason.deathstats.PanelRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {
    @Unique private boolean deathstats$asked;

    private DeathScreenMixin(Component title) {
        super(title);
    }

    /** The screen is set up again whenever the window is resized, but the player died only once. */
    @Inject(method = "init", at = @At("TAIL"))
    private void deathstats$death(CallbackInfo ci) {
        if (deathstats$asked) return;
        deathstats$asked = true;
        DeathStats.onDeath();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void deathstats$panel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        var summary = DeathStats.summary();
        if (summary != null) PanelRenderer.draw(graphics, font, summary, width);
    }
}
