package dev.buildwithoutreason.deathstats.v26_2;

import dev.buildwithoutreason.deathstats.Menu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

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
        open(this);
    }

    /** The usual method for this moved in 26.2, but this build is for 26.1 too. */
    private static void open(Screen screen) {
        Minecraft.getInstance().setScreenAndShow(screen);
    }

    @Override
    public void leave() {
        onClose();
    }

    @Override
    public void onClose() {
        menu.close();
        open(Menu.after(before));
    }

    @Override
    public boolean isPauseScreen() {
        return before == null || before.isPauseScreen();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.level == null || !menu.isPreview()) super.extractBackground(graphics, mouseX, mouseY, partialTick);
        menu.drawBehind(new ScreenCanvas(graphics, font));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        menu.draw(new ScreenCanvas(graphics, font), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDouble) {
        return menu.press(event.x(), event.y(), event.button() == InputConstants.MOUSE_BUTTON_LEFT, event.button() == InputConstants.MOUSE_BUTTON_RIGHT)
                || super.mouseClicked(event, isDouble);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double moveX, double moveY) {
        return menu.drag(event.x(), event.y()) || super.mouseDragged(event, moveX, moveY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        menu.release();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amountX, double amountY) {
        return amountY != 0 && menu.scroll(amountY) || super.mouseScrolled(x, y, amountX, amountY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int x = event.key() == InputConstants.KEY_RIGHT ? 1 : event.key() == InputConstants.KEY_LEFT ? -1 : 0;
        int y = event.key() == InputConstants.KEY_DOWN ? 1 : event.key() == InputConstants.KEY_UP ? -1 : 0;
        return (x != 0 || y != 0) && menu.nudge(x, y) || super.keyPressed(event);
    }
}
