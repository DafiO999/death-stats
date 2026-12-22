package dev.buildwithoutreason.deathstats;

import net.minecraft.client.gui.screens.Screen;

import java.util.function.BiFunction;

/** Opens the editor from a loader's list of mods. The loaders' own code is compiled without Minecraft, so this names none of it. */
public final class ConfigScreen {
    /** Makes the screen from Minecraft and the screen to return to. */
    public static final BiFunction<Object, Object, Object> FACTORY = (minecraft, before) -> Menu.editor((Screen) before);

    private ConfigScreen() {}
}
