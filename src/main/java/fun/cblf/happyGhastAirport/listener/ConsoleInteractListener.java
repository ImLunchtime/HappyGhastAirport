package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.gui.AirportGui;
import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.service.AirportService;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Optional;

public final class ConsoleInteractListener implements Listener {
    private final AirportService airports;
    private final AirportGui gui;

    public ConsoleInteractListener(AirportService airports, AirportGui gui) {
        this.airports = airports;
        this.gui = gui;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block b = e.getClickedBlock();
        if (b == null) return;
        if (!(b.getState() instanceof Sign)) return;

        Optional<Airport> airport = airports.findByConsole(BlockPos.from(b.getLocation()));
        if (airport.isEmpty()) return;

        e.setCancelled(true);
        e.getPlayer().openInventory(gui.create(airport.get()));
    }
}

