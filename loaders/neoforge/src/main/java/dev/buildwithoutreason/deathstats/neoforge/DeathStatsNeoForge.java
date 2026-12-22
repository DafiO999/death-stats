package dev.buildwithoutreason.deathstats.neoforge;

import dev.buildwithoutreason.deathstats.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.IExtensionPoint;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/** Almost everything happens in mixins; NeoForge needs a class to load the mod by, and to open its settings. */
@Mod(value = "deathstats", dist = Dist.CLIENT)
public final class DeathStatsNeoForge {
    /** This is compiled without Minecraft, which NeoForge's type for settings screens mentions. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public DeathStatsNeoForge(ModContainer mod) throws ClassNotFoundException {
        Class factory = Class.forName("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
        InvocationHandler open = (proxy, method, values) -> {
            switch (method.getName()) {
                case "createScreen": return ConfigScreen.FACTORY.apply(null, values[1]);
                case "equals": return proxy == values[0];
                case "hashCode": return System.identityHashCode(proxy);
                default: return "Death Stats settings";
            }
        };
        mod.registerExtensionPoint(factory, (IExtensionPoint) Proxy.newProxyInstance(factory.getClassLoader(), new Class[] {factory}, open));
    }
}
