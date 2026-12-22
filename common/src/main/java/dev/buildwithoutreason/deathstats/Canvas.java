package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** What the death screen draws, in the way each Minecraft version draws it. Positions are top left corners. */
public interface Canvas {
    void text(String text, int x, int y, int color);

    /** @param center the middle of the text */
    void centeredText(Component text, int center, int y, int color);

    /** Text at twice the size. */
    void largeText(String text, int x, int y, int color);

    void item(ItemStack stack, int x, int y);

    /** The clock at noon. As an item, it would turn with the time of day. */
    void clock(int x, int y);

    void heart(int x, int y);

    void fill(int x, int y, int width, int height, int color);

    /** Fills from one color at the top to another at the bottom. */
    void gradient(int width, int height, int top, int bottom);

    /** A thin line around a box. */
    default void frame(Box box, int color) {
        fill(box.x - 2, box.y - 2, box.width + 4, 1, color);
        fill(box.x - 2, box.y + box.height + 1, box.width + 4, 1, color);
        fill(box.x - 2, box.y - 1, 1, box.height + 2, color);
        fill(box.x + box.width + 1, box.y - 1, 1, box.height + 2, color);
    }
}
