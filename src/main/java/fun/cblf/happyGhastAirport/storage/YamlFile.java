package fun.cblf.happyGhastAirport.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class YamlFile {
    private final JavaPlugin plugin;
    private final File file;
    private YamlConfiguration config;

    public YamlFile(JavaPlugin plugin, String fileName) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), fileName);
    }

    public void ensureDefaultFromResource() {
        if (file.exists()) return;
        plugin.saveResource(file.getName(), false);
    }

    public void load() {
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public YamlConfiguration config() {
        if (config == null) {
            load();
        }
        return config;
    }

    public void save() throws IOException {
        if (config == null) return;
        config.save(file);
    }

    public File file() {
        return file;
    }
}

