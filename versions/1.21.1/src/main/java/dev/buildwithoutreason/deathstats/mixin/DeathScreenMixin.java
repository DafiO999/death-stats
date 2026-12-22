package dev.buildwithoutreason.deathstats.mixin;

import dev.buildwithoutreason.deathstats.DeathScreenArranger;
import dev.buildwithoutreason.deathstats.DeathStats;
import dev.buildwithoutreason.deathstats.LifeSummary;
import dev.buildwithoutreason.deathstats.PanelRenderer;
import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {
    @Shadow private int delayTicker;
    @Shadow @Final private List<Button> exitButtons;
    @Unique private boolean deathstats$asked;
    @Unique private LifeSummary deathstats$summary;
    /** Null while the screen looks as Minecraft made it. */
    @Unique private PanelLayout deathstats$layout;

    private DeathScreenMixin(Component title) {
        super(title);
    }

    /** The screen is set up again whenever the window is resized, but the player died only once. */
    @Inject(method = "init", at = @At("TAIL"))
    private void deathstats$death(CallbackInfo ci) {
        if (!deathstats$asked) {
            deathstats$asked = true;
            DeathStats.onDeath();
        }
        deathstats$arrange();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void deathstats$update(CallbackInfo ci) {
        deathstats$arrange();
    }

    @Unique
    private void deathstats$arrange() {
        deathstats$summary = DeathStats.summary();
        deathstats$layout = DeathScreenArranger.arrange(font, deathstats$summary, width, height, delayTicker);
        DeathScreenArranger.moveButtons(exitButtons, deathstats$layout, width, height);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void deathstats$panel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (deathstats$summary != null && deathstats$layout != null) {
            PanelRenderer.draw(graphics, font, deathstats$summary, deathstats$layout, width);
        }
    }

    /** The title is drawn at twice the size, so its position is halved. */
    @ModifyConstant(method = "render", constant = @Constant(intValue = 30))
    private int deathstats$title(int y) {
        return deathstats$layout == null ? y : deathstats$layout.titleY() / 2;
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 85))
    private int deathstats$cause(int y) {
        return deathstats$layout == null ? y : deathstats$layout.causeY();
    }

    /**
     * The mouse has to be between 85 and 85 + 9 to touch the cause of death. Recompiled copies of the game, such as
     * NeoForge's development one, hold 94 instead of the sum, so each form is optional.
     */
    @ModifyConstant(method = "render", constant = @Constant(intValue = 94), require = 0)
    private int deathstats$hoverEnd(int y) {
        return deathstats$layout == null ? y : deathstats$layout.causeY() + 9;
    }

    @ModifyConstant(method = "render", constant = @Constant(intValue = 100))
    private int deathstats$score(int y) {
        return deathstats$layout == null ? y : deathstats$layout.scoreY();
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(doubleValue = 85.0))
    private double deathstats$clickStart(double y) {
        return deathstats$layout == null ? y : deathstats$layout.causeY();
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(intValue = 85), require = 0)
    private int deathstats$clickEndSum(int y) {
        return deathstats$layout == null ? y : deathstats$layout.causeY();
    }

    @ModifyConstant(method = "mouseClicked", constant = @Constant(doubleValue = 94.0), require = 0)
    private double deathstats$clickEnd(double y) {
        return deathstats$layout == null ? y : deathstats$layout.causeY() + 9;
    }
}
