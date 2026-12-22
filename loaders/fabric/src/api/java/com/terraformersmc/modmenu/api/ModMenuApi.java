package com.terraformersmc.modmenu.api;

/** What Death Stats uses of Mod Menu, to compile without it. The release jars leave this out. */
public interface ModMenuApi {
    ConfigScreenFactory<?> getModConfigScreenFactory();
}
