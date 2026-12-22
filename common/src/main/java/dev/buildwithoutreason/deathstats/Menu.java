package dev.buildwithoutreason.deathstats;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * One of the mod's own screens, without the parts that differ between Minecraft versions. The {@code MenuScreen} of the
 * running version shows it and passes on what the player does.
 */
public abstract class Menu {
    /** The screen that shows a menu. */
    public interface Host {
        void addButton(Button button);

        /** Removes every button and opens the menu again. */
        void reopen();

        void show();

        void leave();
    }

    static final int GRAY = 0xFFA0A0A0;

    protected Host host;
    protected Font font;
    protected int width;
    protected int height;

    /** Shows a menu, and later the screen before it again. */
    static void show(Menu menu, Screen before) {
        ((Host) screen(menu, before)).show();
    }

    /**
     * The screen that edits the death screen, for lists of mods.
     *
     * @param before the screen to return to
     */
    public static Screen editor(Screen before) {
        return screen(new LayoutEditor(), before);
    }

    private static Screen screen(Menu menu, Screen before) {
        String name = Menu.class.getPackage().getName() + "." + MinecraftVersion.folder() + ".MenuScreen";
        try {
            return (Screen) Class.forName(name).getConstructor(Menu.class, Screen.class).newInstance(menu, before);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The screen to return to: a server can respawn the player while the menu is open. */
    public static Screen after(Screen before) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean alive = minecraft.player != null && minecraft.player.isAlive();
        return before instanceof DeathScreen && alive ? null : before;
    }

    /** Called when the screen opens and whenever its size changes. */
    public final void open(Host host, Font font, int width, int height) {
        this.host = host;
        this.font = font;
        this.width = width;
        this.height = height;
        build();
    }

    public abstract Component title();

    protected abstract void build();

    /** Whether it looks like the death screen, with the world behind it. */
    public boolean isPreview() {
        return false;
    }

    /** Draws what goes behind the buttons. */
    public void drawBehind(Canvas canvas) {}

    /** Draws what goes over the buttons. */
    public void draw(Canvas canvas, int mouseX, int mouseY) {}

    /** @return whether the click was for the menu rather than for a button */
    public boolean press(double x, double y, boolean left, boolean right) {
        return false;
    }

    public boolean drag(double x, double y) {
        return false;
    }

    public void release() {}

    /** @param amount above zero to scroll up */
    public boolean scroll(double amount) {
        return false;
    }

    /** An arrow key was pressed. */
    public boolean nudge(int x, int y) {
        return false;
    }

    /** The screen closes. */
    public void close() {
        DeathStats.saveSettings();
    }

    protected final Button button(Component label, int x, int y, int width, Runnable action) {
        Button button = Compat.button(label, x, y, width, action);
        host.addButton(button);
        return button;
    }
}
