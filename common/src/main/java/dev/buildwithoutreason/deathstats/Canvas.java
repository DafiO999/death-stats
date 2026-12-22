package dev.buildwithoutreason.deathstats;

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
}
