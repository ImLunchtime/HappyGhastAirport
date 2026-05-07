package fun.cblf.happyGhastAirport.command;

import fun.cblf.happyGhastAirport.config.ConfigLoader;
import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.HappyGhastAirport;
import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.model.Cuboid;
import fun.cblf.happyGhastAirport.model.SerializedLocation;
import fun.cblf.happyGhastAirport.service.AirportService;
import fun.cblf.happyGhastAirport.service.MessageService;
import fun.cblf.happyGhastAirport.service.RentalService;
import fun.cblf.happyGhastAirport.service.SelectionService;
import fun.cblf.happyGhastAirport.storage.AirportStore;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.*;

public final class HappyGhastAirportCommand implements CommandExecutor, TabCompleter {
    private final JavaPlugin plugin;
    private final AirportStore airportStore;
    private final AirportService airports;
    private final SelectionService selections;
    private final MessageService messages;
    private final RentalService rentals;
    private final ConfigLoader configLoader;
    private PluginConfig config;

    public HappyGhastAirportCommand(JavaPlugin plugin, AirportStore airportStore, AirportService airports, SelectionService selections, MessageService messages, RentalService rentals, ConfigLoader configLoader, PluginConfig config) {
        this.plugin = plugin;
        this.airportStore = airportStore;
        this.airports = airports;
        this.selections = selections;
        this.messages = messages;
        this.rentals = rentals;
        this.configLoader = configLoader;
        this.config = config;
    }

    public void reloadConfig(PluginConfig config) {
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) return help(sender);

        String root = args[0].toLowerCase(Locale.ROOT);
        return switch (root) {
            case "help" -> help(sender);
            case "reload" -> reload(sender);
            case "airport" -> airport(sender, Arrays.copyOfRange(args, 1, args.length));
            default -> help(sender);
        };
    }

    private boolean help(CommandSender sender) {
        messages.send(sender, "用法：/hga airport <create|delete|list|setregion|setspawn|setconsole> ...");
        messages.send(sender, "      /hga reload");
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (plugin instanceof HappyGhastAirport hga) {
            hga.reloadAll();
        }
        messages.send(sender, "已重载配置与数据文件");
        return true;
    }

    private boolean airport(CommandSender sender, String[] args) {
        if (args.length == 0) return help(sender);
        String sub = args[0].toLowerCase(Locale.ROOT);
        return switch (sub) {
            case "create" -> airportCreate(sender, args);
            case "delete" -> airportDelete(sender, args);
            case "list" -> airportList(sender);
            case "setregion" -> airportSetRegion(sender, args);
            case "setspawn" -> airportSetSpawn(sender, args);
            case "setconsole" -> airportSetConsole(sender, args);
            default -> help(sender);
        };
    }

    private boolean airportCreate(CommandSender sender, String[] args) {
        if (args.length < 2) return help(sender);
        String id = normalizeId(args[1]);
        if (id == null) return true;
        if (airports.exists(id)) return true;

        String worldName = (sender instanceof Player p) ? p.getWorld().getName() : firstWorldName();
        airports.create(id, worldName);
        try {
            airports.save();
        } catch (IOException ignored) {
        }
        messages.send(sender, messages.messages().airportCreated(), Map.of("id", id));
        return true;
    }

    private boolean airportDelete(CommandSender sender, String[] args) {
        if (args.length < 2) return help(sender);
        String id = normalizeId(args[1]);
        if (id == null) return true;
        if (!airports.exists(id)) {
            messages.send(sender, messages.messages().noAirport(), Map.of("id", id));
            return true;
        }
        airports.delete(id);
        try {
            airports.save();
        } catch (IOException ignored) {
        }
        messages.send(sender, messages.messages().airportDeleted(), Map.of("id", id));
        return true;
    }

    private boolean airportList(CommandSender sender) {
        messages.send(sender, messages.messages().airportListHeader());
        for (Airport a : airports.all()) {
            messages.send(sender, messages.messages().airportListLine(), Map.of(
                    "id", a.id(),
                    "world", a.world() == null ? "?" : a.world()
            ));
        }
        return true;
    }

    private boolean airportSetRegion(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (args.length < 2) return help(sender);
        String id = normalizeId(args[1]);
        if (id == null) return true;
        Optional<Airport> airport = airports.find(id);
        if (airport.isEmpty()) {
            messages.send(sender, messages.messages().noAirport(), Map.of("id", id));
            return true;
        }
        Optional<Cuboid> sel = selections.selection(p.getUniqueId());
        if (sel.isEmpty()) {
            messages.send(sender, messages.messages().needSelection());
            return true;
        }
        airports.setRegion(airport.get(), sel.get());
        try {
            airports.save();
        } catch (IOException ignored) {
        }
        messages.send(sender, messages.messages().airportSetRegion(), Map.of("id", id));
        return true;
    }

    private boolean airportSetSpawn(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (args.length < 2) return help(sender);
        String id = normalizeId(args[1]);
        if (id == null) return true;
        Optional<Airport> airport = airports.find(id);
        if (airport.isEmpty()) {
            messages.send(sender, messages.messages().noAirport(), Map.of("id", id));
            return true;
        }
        airports.setSpawn(airport.get(), SerializedLocation.from(p.getLocation()));
        try {
            airports.save();
        } catch (IOException ignored) {
        }
        messages.send(sender, messages.messages().airportSetSpawn(), Map.of("id", id));
        return true;
    }

    private boolean airportSetConsole(CommandSender sender, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (args.length < 2) return help(sender);
        String id = normalizeId(args[1]);
        if (id == null) return true;
        Optional<Airport> airport = airports.find(id);
        if (airport.isEmpty()) {
            messages.send(sender, messages.messages().noAirport(), Map.of("id", id));
            return true;
        }

        Block target = p.getTargetBlockExact(6);
        if (target == null || !(target.getState() instanceof Sign)) {
            messages.send(sender, messages.messages().needLookSign());
            return true;
        }
        airports.setConsole(airport.get(), BlockPos.from(target.getLocation()));
        try {
            airports.save();
        } catch (IOException ignored) {
        }
        messages.send(sender, messages.messages().airportSetConsole(), Map.of("id", id));
        return true;
    }

    private static String normalizeId(String raw) {
        if (raw == null) return null;
        String id = raw.trim().toLowerCase(Locale.ROOT);
        if (!id.matches("[a-z0-9_-]{1,32}")) return null;
        return id;
    }

    private static String firstWorldName() {
        World w = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().getFirst();
        return w == null ? "world" : w.getName();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filterPrefix(List.of("help", "reload", "airport"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("airport")) {
            return filterPrefix(List.of("create", "delete", "list", "setregion", "setspawn", "setconsole"), args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("airport")) {
            String sub = args[1].toLowerCase(Locale.ROOT);
            if (sub.equals("delete") || sub.equals("setregion") || sub.equals("setspawn") || sub.equals("setconsole")) {
                List<String> ids = airports.all().stream().map(Airport::id).toList();
                return filterPrefix(ids, args[2]);
            }
        }
        return List.of();
    }

    private static List<String> filterPrefix(List<String> options, String prefix) {
        if (prefix == null || prefix.isBlank()) return options;
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String o : options) {
            if (o.toLowerCase(Locale.ROOT).startsWith(p)) out.add(o);
        }
        return out;
    }
}

