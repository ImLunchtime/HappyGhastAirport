package fun.cblf.happyGhastAirport.storage;

import fun.cblf.happyGhastAirport.model.Rental;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class RentalStore {
    private final YamlFile yamlFile;

    public RentalStore(JavaPlugin plugin) {
        this.yamlFile = new YamlFile(plugin, "rentals.yml");
    }

    public void ensureDefault() {
        yamlFile.ensureDefaultFromResource();
    }

    public Map<UUID, Rental> load() {
        yamlFile.load();
        YamlConfiguration c = yamlFile.config();
        Map<UUID, Rental> rentals = new LinkedHashMap<>();
        ConfigurationSection root = c.getConfigurationSection("rentals");
        if (root == null) return rentals;
        for (String key : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(key);
            if (s == null) continue;
            UUID entityId;
            UUID playerId;
            try {
                entityId = UUID.fromString(key);
                playerId = UUID.fromString(s.getString("player", ""));
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            String origin = s.getString("origin_airport");
            long start = s.getLong("start_epoch_millis", 0L);
            double deposit = s.getDouble("deposit_amount", 0D);
            boolean hasLeft = s.getBoolean("has_left_origin", false);
            if (origin == null) continue;
            rentals.put(entityId, new Rental(entityId, playerId, origin, start, deposit, hasLeft));
        }
        return rentals;
    }

    public void save(Map<UUID, Rental> rentals) throws IOException {
        YamlConfiguration c = yamlFile.config();
        c.set("rentals", null);
        ConfigurationSection root = c.createSection("rentals");
        for (Rental r : rentals.values()) {
            ConfigurationSection s = root.createSection(r.entityId().toString());
            s.set("player", r.playerId().toString());
            s.set("origin_airport", r.originAirportId());
            s.set("start_epoch_millis", r.startEpochMillis());
            s.set("deposit_amount", r.depositAmount());
            s.set("has_left_origin", r.hasLeftOrigin());
        }
        yamlFile.save();
    }
}

