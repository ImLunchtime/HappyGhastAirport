package fun.cblf.happyGhastAirport;

import fun.cblf.happyGhastAirport.command.CommandRegistrar;
import fun.cblf.happyGhastAirport.command.DynamicCommand;
import fun.cblf.happyGhastAirport.command.HappyGhastAirportCommand;
import fun.cblf.happyGhastAirport.config.ConfigLoader;
import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.gui.AirportGui;
import fun.cblf.happyGhastAirport.hook.VaultEconomyHook;
import fun.cblf.happyGhastAirport.listener.*;
import fun.cblf.happyGhastAirport.service.*;
import fun.cblf.happyGhastAirport.storage.AirportStore;
import fun.cblf.happyGhastAirport.storage.RentalStore;
import fun.cblf.happyGhastAirport.task.RentalMonitorTask;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

public final class HappyGhastAirport extends JavaPlugin {
    private final ConfigLoader configLoader = new ConfigLoader();
    private PluginConfig config;

    private AirportStore airportStore;
    private RentalStore rentalStore;

    private VaultEconomyHook economyHook;
    private AirportService airportService;
    private SelectionService selectionService;
    private MessageService messageService;
    private RentalService rentalService;
    private AirportGui airportGui;

    private WandListener wandListener;
    private EntityProtectionListener entityProtectionListener;
    private int monitorTaskId = -1;

    public void reloadAll() {
        reloadConfig();
        config = configLoader.load(getConfig());
        messageService.reload(config.messages());
        rentalService.reloadConfig(config);
        wandListener.reloadConfig(config);
        entityProtectionListener.reloadConfig(config);
        airportGui.reload(config, economyHook);
        airportService.load();

        if (monitorTaskId != -1) {
            getServer().getScheduler().cancelTask(monitorTaskId);
        }
        monitorTaskId = getServer().getScheduler().scheduleSyncRepeatingTask(this, new RentalMonitorTask(rentalService), config.monitorIntervalTicks(), config.monitorIntervalTicks());
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        config = configLoader.load(getConfig());

        airportStore = new AirportStore(this);
        airportStore.ensureDefault();
        rentalStore = new RentalStore(this);
        rentalStore.ensureDefault();

        economyHook = new VaultEconomyHook();
        boolean economyOk = economyHook.setup(this);
        if (config.vaultRequire() && !economyOk) {
            getLogger().severe(config.messages().vaultMissing());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        airportService = new AirportService(airportStore);
        airportService.load();
        selectionService = new SelectionService();
        messageService = new MessageService(config.messages());
        rentalService = new RentalService(this, economyHook, airportService, rentalStore, messageService, config);
        rentalService.load();

        airportGui = new AirportGui(config, economyHook);

        wandListener = new WandListener(selectionService, messageService, config);
        entityProtectionListener = new EntityProtectionListener(rentalService, config);

        getServer().getPluginManager().registerEvents(new ConsoleInteractListener(airportService, airportGui), this);
        getServer().getPluginManager().registerEvents(new GuiListener(airportService, rentalService), this);
        getServer().getPluginManager().registerEvents(wandListener, this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(rentalService), this);
        getServer().getPluginManager().registerEvents(entityProtectionListener, this);
        getServer().getPluginManager().registerEvents(new BlockBreakListener(airportService), this);

        Permission adminPerm = new Permission("happyghastairport.admin", PermissionDefault.OP);
        if (getServer().getPluginManager().getPermission(adminPerm.getName()) == null) {
            getServer().getPluginManager().addPermission(adminPerm);
        }

        HappyGhastAirportCommand cmd = new HappyGhastAirportCommand(this, airportStore, airportService, selectionService, messageService, rentalService, configLoader, config);
        DynamicCommand hga = new DynamicCommand(
                "hga",
                "HappyGhastAirport 管理命令",
                "/hga help",
                java.util.List.of("happyghastairport"),
                cmd,
                cmd
        );
        hga.setPermission("happyghastairport.admin");
        hga.setPermissionMessage("你没有权限使用该命令");
        if (!CommandRegistrar.register(this, hga)) {
            getLogger().severe("命令注册失败：hga");
        }

        monitorTaskId = getServer().getScheduler().scheduleSyncRepeatingTask(this, new RentalMonitorTask(rentalService), config.monitorIntervalTicks(), config.monitorIntervalTicks());
    }

    @Override
    public void onDisable() {
        if (monitorTaskId != -1) {
            getServer().getScheduler().cancelTask(monitorTaskId);
        }
        if (rentalService != null) {
            rentalService.save();
        }
    }
}
