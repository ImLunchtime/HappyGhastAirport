package fun.cblf.happyGhastAirport.command;

import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public final class CommandRegistrar {
    private CommandRegistrar() {
    }

    public static boolean register(Plugin plugin, DynamicCommand command) {
        CommandMap map = commandMap(plugin.getServer());
        if (map == null) return false;
        return map.register(plugin.getName().toLowerCase(), command);
    }

    private static CommandMap commandMap(Server server) {
        try {
            Method m = server.getClass().getMethod("getCommandMap");
            Object out = m.invoke(server);
            return (out instanceof CommandMap cm) ? cm : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}

