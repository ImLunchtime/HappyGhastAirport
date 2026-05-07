package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.service.RentalService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerQuitListener implements Listener {
    private final RentalService rentals;

    public PlayerQuitListener(RentalService rentals) {
        this.rentals = rentals;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        rentals.cancelOnQuit(e.getPlayer());
    }
}

