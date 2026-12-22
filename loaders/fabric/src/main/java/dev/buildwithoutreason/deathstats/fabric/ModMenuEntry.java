package dev.buildwithoutreason.deathstats.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.buildwithoutreason.deathstats.Menu;

/** Opens the editor from Mod Menu's list of mods. Only Mod Menu loads this class. */
public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return Menu::editor;
    }
}
