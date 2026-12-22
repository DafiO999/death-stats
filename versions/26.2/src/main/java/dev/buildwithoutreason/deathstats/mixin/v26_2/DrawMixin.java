package dev.buildwithoutreason.deathstats.mixin.v26_2;

import dev.buildwithoutreason.deathstats.DeathPanel;
import dev.buildwithoutreason.deathstats.v26_2.ScreenCanvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DrawMixin extends Screen implements DeathPanel.Holder {
    /** What places the title, the cause of death and the score, in this order. */
    private static final String TEXT = "Lnet/minecraft/client/gui/ActiveTextCollector;accept"
            + "(Lnet/minecraft/client/gui/TextAlignment;IILnet/minecraft/network/chat/Component;)V";

    private DrawMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void deathstats$draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        deathstats$panel().draw(new ScreenCanvas(graphics, font), font);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void deathstats$addEditButton(CallbackInfo ci) {
        Button button = deathstats$panel().editButton(this, font);
        if (button != null) addRenderableWidget(button);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 0), index = 1)
    private int deathstats$titleX(int x) {
        return deathstats$panel().titleX(x);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 0), index = 2)
    private int deathstats$titleY(int y) {
        return deathstats$panel().titleY(y);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 1), index = 1)
    private int deathstats$causeX(int x) {
        return deathstats$panel().causeX(x);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 1), index = 2)
    private int deathstats$causeY(int y) {
        return deathstats$panel().causeY(y);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 2), index = 1)
    private int deathstats$scoreX(int x) {
        return deathstats$panel().scoreX(x);
    }

    @ModifyArg(method = "visitText", at = @At(value = "INVOKE", target = TEXT, ordinal = 2), index = 2)
    private int deathstats$scoreY(int y) {
        return deathstats$panel().scoreY(y);
    }
}
