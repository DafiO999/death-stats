package dev.buildwithoutreason.deathstats.forge;

import dev.buildwithoutreason.deathstats.ConfigScreen;
import net.minecraftforge.fml.common.Mod;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/** Almost everything happens in mixins; Forge needs a class to load the mod by, and to open its settings. */
@Mod("deathstats")
public final class DeathStatsForge {
    /** This class is the same for every version since 1.18.2, but Forge renamed what it needs in between. */
    public DeathStatsForge() throws ReflectiveOperationException {
        Class<?> factory;
        try {
            factory = Class.forName("net.minecraftforge.client.ConfigScreenHandler$ConfigScreenFactory");
        } catch (ClassNotFoundException e) {
            factory = Class.forName("net.minecraftforge.client.ConfigGuiHandler$ConfigGuiFactory");
        }
        Object screen = factory.getConstructor(BiFunction.class).newInstance(ConfigScreen.FACTORY);
        Class<?> context = Class.forName("net.minecraftforge.fml.ModLoadingContext");
        context.getMethod("registerExtensionPoint", Class.class, Supplier.class)
                .invoke(context.getMethod("get").invoke(null), factory, (Supplier<?>) () -> screen);
    }
}
