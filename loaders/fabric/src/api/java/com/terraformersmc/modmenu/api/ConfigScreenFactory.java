package com.terraformersmc.modmenu.api;

import net.minecraft.client.gui.screens.Screen;

/** What Death Stats uses of Mod Menu, to compile without it. The release jars leave this out. */
@FunctionalInterface
public interface ConfigScreenFactory<S extends Screen> {
    S create(Screen parent);
}
