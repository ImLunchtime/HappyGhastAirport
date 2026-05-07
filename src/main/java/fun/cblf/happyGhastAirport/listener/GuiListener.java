package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.gui.AirportGui;
import fun.cblf.happyGhastAirport.gui.AirportGuiHolder;
import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.service.AirportService;
import fun.cblf.happyGhastAirport.service.RentalService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.Optional;

public final class GuiListener implements Listener {
    private final AirportService airports;
    private final RentalService rentals;

    public GuiListener(AirportService airports, RentalService rentals) {
        this.airports = airports;
        this.rentals = rentals;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        if (!(e.getView().getTopInventory().getHolder() instanceof AirportGuiHolder holder)) return;
        e.setCancelled(true);

        if (e.getRawSlot() != AirportGui.SLOT_RENT) return;
        if (e.getCurrentItem() == null) return;

        Optional<Airport> airport = airports.find(holder.airportId());
        if (airport.isEmpty()) return;

        boolean ok = rentals.rent(player, airport.get());
        if (ok) player.closeInventory();
    }
}

