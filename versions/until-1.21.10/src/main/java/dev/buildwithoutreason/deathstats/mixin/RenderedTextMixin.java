package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathPanel;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Moves the vanilla text up to Minecraft 1.21.10, where the screen draws it and finds the mouse over it by itself. */
@Mixin(DeathScreen.class)
public abstract class RenderedTextMixin extends Screen implements DeathPanel.Holder {
    private RenderedTextMixin(Component title) {
        super(title);
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 30))
    private int deathstats$title(int y) {
        return deathstats$panel().titleY(y);
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 85))
    private int deathstats$cause(int y) {
        return deathstats$panel().causeY(y);
    }

    /**
     * The mouse has to be between 85 and 85 + 9 to touch the cause of death. Recompiled copies of the game, such as
     * NeoForge's, can hold 94 instead of the sum, so each form is optional.
     */
    @ModifyConstant(method = "render", constant = @Constant(intValue = 94), require = 0)
    private int deathstats$hoverEnd(int y) {
        return deathstats$panel().causeEndY(y);
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 100))
    private int deathstats$score(int y) {
        return deathstats$panel().scoreY(y);
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(doubleValue = 85.0))
    private double deathstats$clickStart(double y) {
        return deathstats$panel().causeY((int) y);
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(intValue = 85), require = 0)
    private int deathstats$clickEndSum(int y) {
        return deathstats$panel().causeY(y);
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(doubleValue = 94.0), require = 0)
    private double deathstats$clickEnd(double y) {
        return deathstats$panel().causeEndY((int) y);
    }

    /** The mouse is looked for around the middle of the screen, so it moves back as far as the text moved. */
    @ModifyVariable(method = "getClickedComponentStyleAt", at = @At("HEAD"), argsOnly = true)
    private int deathstats$mouseX(int x) {
        int middle = width / 2;
        return x + middle - deathstats$panel().causeX(middle);
    }
}
