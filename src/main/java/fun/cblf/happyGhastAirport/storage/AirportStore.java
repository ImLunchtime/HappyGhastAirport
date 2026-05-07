package fun.cblf.happyGhastAirport.storage;

import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.model.Cuboid;
import fun.cblf.happyGhastAirport.model.SerializedLocation;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class AirportStore {
    private final YamlFile yamlFile;
    private final Map<String, Airport> airports = new LinkedHashMap<>();

    public AirportStore(JavaPlugin plugin) {
        this.yamlFile = new YamlFile(plugin, "airports.yml");
    }

    public void ensureDefault() {
        yamlFile.ensureDefaultFromResource();
    }

    public void load() {
        airports.clear();
        yamlFile.load();
        YamlConfiguration c = yamlFile.config();
        ConfigurationSection root = c.getConfigurationSection("airports");
        if (root == null) return;
        for (String id : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(id);
            if (s == null) continue;
            Airport a = new Airport(id);
            a.world(s.getString("world"));

            ConfigurationSection r = s.getConfigurationSection("region");
            if (r != null) {
                String w = r.getString("world");
                if (w != null) {
                    a.region(new Cuboid(
                            w,
                            r.getInt("min.x"), r.getInt("min.y"), r.getInt("min.z"),
                            r.getInt("max.x"), r.getInt("max.y"), r.getInt("max.z")
                    ));
                }
            }

            ConfigurationSection console = s.getConfigurationSection("console");
            if (console != null) {
                String w = console.getString("world");
                if (w != null) {
                    a.console(new BlockPos(w, console.getInt("x"), console.getInt("y"), console.getInt("z")));
                }
            }

            ConfigurationSection spawn = s.getConfigurationSection("spawn");
            if (spawn != null) {
                String w = spawn.getString("world");
                if (w != null) {
                    a.spawn(new SerializedLocation(
                            w,
                            spawn.getDouble("x"),
                            spawn.getDouble("y"),
                            spawn.getDouble("z"),
                            (float) spawn.getDouble("yaw"),
                            (float) spawn.getDouble("pitch")
                    ));
                }
            }

            airports.put(id, a);
        }
    }

    public void save() throws IOException {
        YamlConfiguration c = yamlFile.config();
        c.set("airports", null);
        ConfigurationSection root = c.createSection("airports");
        for (Airport a : airports.values()) {
            ConfigurationSection s = root.createSection(a.id());
            if (a.world() != null) s.set("world", a.world());

            if (a.region() != null) {
                ConfigurationSection r = s.createSection("region");
                r.set("world", a.region().world());
                ConfigurationSection min = r.createSection("min");
                min.set("x", a.region().minX());
                min.set("y", a.region().minY());
                min.set("z", a.region().minZ());
                ConfigurationSection max = r.createSection("max");
                max.set("x", a.region().maxX());
                max.set("y", a.region().maxY());
                max.set("z", a.region().maxZ());
            }

            if (a.console() != null) {
                ConfigurationSection console = s.createSection("console");
                console.set("world", a.console().world());
                console.set("x", a.console().x());
                console.set("y", a.console().y());
                console.set("z", a.console().z());
            }

            if (a.spawn() != null) {
                ConfigurationSection spawn = s.createSection("spawn");
                spawn.set("world", a.spawn().world());
                spawn.set("x", a.spawn().x());
                spawn.set("y", a.spawn().y());
                spawn.set("z", a.spawn().z());
                spawn.set("yaw", a.spawn().yaw());
                spawn.set("pitch", a.spawn().pitch());
            }
        }
        yamlFile.save();
    }

    public Optional<Airport> find(String id) {
        return Optional.ofNullable(airports.get(id));
    }

    public boolean exists(String id) {
        return airports.containsKey(id);
    }

    public Airport create(String id) {
        Airport a = new Airport(id);
        airports.put(id, a);
        return a;
    }

    public void delete(String id) {
        airports.remove(id);
    }

    public Collection<Airport> all() {
        return airports.values();
    }
}

