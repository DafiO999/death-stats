package dev.buildwithoutreason.deathstats.forge;

import dev.buildwithoutreason.deathstats.ConfigScreen;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;

/** Almost everything happens in mixins; Forge needs a class to load the mod by, and to open its settings. */
@Mod("deathstats")
public final class DeathStatsForge {
    /** Later versions read from mods.toml that servers don't need the mod; this one has to be told in code. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public DeathStatsForge() {
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (version, fromServer) -> true));
        ExtensionPoint screens = ExtensionPoint.CONFIGGUIFACTORY;
        ModLoadingContext.get().registerExtensionPoint(screens, () -> ConfigScreen.FACTORY);
    }
}
