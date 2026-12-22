package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathPanel;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen implements DeathPanel.Holder {
    @Shadow private int delayTicker;
    @Unique private final DeathPanel deathstats$panel = new DeathPanel();

    private DeathScreenMixin(Component title) {
        super(title);
    }

    @Override
    public DeathPanel deathstats$panel() {
        return deathstats$panel;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void deathstats$open(CallbackInfo ci) {
        deathstats$panel.open();
        deathstats$panel.arrange(font, children(), width, height, delayTicker);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void deathstats$update(CallbackInfo ci) {
        deathstats$panel.arrange(font, children(), width, height, delayTicker);
    }
}
