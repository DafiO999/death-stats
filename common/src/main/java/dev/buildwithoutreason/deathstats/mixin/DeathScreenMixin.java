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
    @Shadow private Component causeOfDeath;
    /** The alias is its name on Fabric 1.21.11, whose jar is built for the name it had in 1.21. */
    @Shadow(aliases = "field_63894") private Component deathScore;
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
        deathstats$arrange();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void deathstats$update(CallbackInfo ci) {
        deathstats$arrange();
    }

    @Unique
    private void deathstats$arrange() {
        deathstats$panel.arrange(font, children(), title, causeOfDeath, deathScore, width, height, delayTicker);
    }
}
