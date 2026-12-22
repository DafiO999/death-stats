package dev.buildwithoutreason.deathstats.v1_21_1;

import dev.buildwithoutreason.deathstats.Menu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

/** Shows a {@link Menu} in this Minecraft version. */
public final class MenuScreen extends Screen implements Menu.Host {
    private final Menu menu;
    private final Screen before;

    public MenuScreen(Menu menu, Screen before) {
        super(menu.title());
        this.menu = menu;
        this.before = before;
    }

    @Override
    protected void init() {
        menu.open(this, font, width, height);
    }

    @Override
    public void addButton(Button button) {
        addRenderableWidget(button);
    }

    @Override
    public void reopen() {
        rebuildWidgets();
    }

    @Override
    public void show() {
        Minecraft.getInstance().setScreen(this);
    }

    @Override
    public void leave() {
        onClose();
    }

    @Override
    public void onClose() {
        menu.close();
        minecraft.setScreen(Menu.after(before));
    }

    @Override
    public boolean isPauseScreen() {
        return before == null || before.isPauseScreen();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.level == null || !menu.isPreview()) super.renderBackground(graphics, mouseX, mouseY, partialTick);
        menu.drawBehind(new ScreenCanvas(graphics, font));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        menu.draw(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return menu.press(x, y, button == InputConstants.MOUSE_BUTTON_LEFT, button == InputConstants.MOUSE_BUTTON_RIGHT)
                || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double moveX, double moveY) {
        return menu.drag(x, y) || super.mouseDragged(x, y, button, moveX, moveY);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        menu.release();
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amountX, double amountY) {
        return amountY != 0 && menu.scroll(amountY) || super.mouseScrolled(x, y, amountX, amountY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        int x = key == InputConstants.KEY_RIGHT ? 1 : key == InputConstants.KEY_LEFT ? -1 : 0;
        int y = key == InputConstants.KEY_DOWN ? 1 : key == InputConstants.KEY_UP ? -1 : 0;
        return (x != 0 || y != 0) && menu.nudge(x, y) || super.keyPressed(key, scanCode, modifiers);
    }
}
