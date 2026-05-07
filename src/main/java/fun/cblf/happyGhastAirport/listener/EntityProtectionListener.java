package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.service.RentalService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public final class EntityProtectionListener implements Listener {
    private final RentalService rentals;
    private PluginConfig config;

    public EntityProtectionListener(RentalService rentals, PluginConfig config) {
        this.rentals = rentals;
        this.config = config;
    }

    public void reloadConfig(PluginConfig config) {
        this.config = config;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (!config.protectEntity()) return;
        if (!rentals.isRentedEntity(e.getEntity().getUniqueId())) return;
        e.setCancelled(true);
    }
}

