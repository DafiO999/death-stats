package dev.buildwithoutreason.deathstats.mixin.v1_18_2;

import dev.buildwithoutreason.deathstats.DeathPanel;
import dev.buildwithoutreason.deathstats.v1_18_2.ScreenCanvas;
import com.mojang.blaze3d.vertex.PoseStack;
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
    /** What draws the title, the cause of death and the score, in this order. */
    private static final String TEXT = "Lnet/minecraft/client/gui/screens/DeathScreen;drawCenteredString"
            + "(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V";

    private DrawMixin(Component title) {
        super(title);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void deathstats$draw(PoseStack pose, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        deathstats$panel().draw(new ScreenCanvas(pose, font), font);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void deathstats$addEditButton(CallbackInfo ci) {
        Button button = deathstats$panel().editButton(this, font);
        if (button != null) addRenderableWidget(button);
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = TEXT, ordinal = 0), index = 3)
    private int deathstats$titleX(int x) {
        return deathstats$panel().titleX(x);
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = TEXT, ordinal = 1), index = 3)
    private int deathstats$causeX(int x) {
        return deathstats$panel().causeX(x);
    }

    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = TEXT, ordinal = 2), index = 3)
    private int deathstats$scoreX(int x) {
        return deathstats$panel().scoreX(x);
    }
}
