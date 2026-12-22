package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathPanel;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Moves the vanilla text since Minecraft 1.21.11, where one method places it for both drawing and the mouse. */
@Mixin(DeathScreen.class)
public abstract class VisitedTextMixin implements DeathPanel.Holder {
    @ModifyConstant(method = "visitText", constant = @Constant(intValue = 30))
    private int deathstats$title(int y) {
        return deathstats$panel().titleY(y);
    }

    @ModifyConstant(method = "visitText", constant = @Constant(intValue = 85))
    private int deathstats$cause(int y) {
        return deathstats$panel().causeY(y);
    }

    @ModifyConstant(method = "visitText", constant = @Constant(intValue = 100))
    private int deathstats$score(int y) {
        return deathstats$panel().scoreY(y);
    }
}
