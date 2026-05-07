package fun.cblf.happyGhastAirport.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.Collections;
import java.util.List;

public final class DynamicCommand extends Command {
    private final CommandExecutor executor;
    private final TabCompleter completer;

    public DynamicCommand(
            String name,
            String description,
            String usageMessage,
            List<String> aliases,
            CommandExecutor executor,
            TabCompleter completer
    ) {
        super(name, description, usageMessage, aliases);
        this.executor = executor;
        this.completer = completer;
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!testPermission(sender)) return true;
        return executor.onCommand(sender, this, commandLabel, args);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) throws IllegalArgumentException {
        if (!testPermissionSilent(sender)) return Collections.emptyList();
        List<String> out = completer.onTabComplete(sender, this, alias, args);
        return out == null ? Collections.emptyList() : out;
    }

    @Override
    public String getPermissionMessage() {
        return super.getPermissionMessage();
    }
}

