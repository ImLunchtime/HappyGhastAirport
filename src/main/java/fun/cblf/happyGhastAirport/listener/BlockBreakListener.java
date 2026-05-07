package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.service.AirportService;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.io.IOException;
import java.util.Optional;

public final class BlockBreakListener implements Listener {
    private final AirportService airports;

    public BlockBreakListener(AirportService airports) {
        this.airports = airports;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        if (!(b.getState() instanceof Sign)) return;

        Optional<Airport> airport = airports.findByConsole(BlockPos.from(b.getLocation()));
        if (airport.isEmpty()) return;

        airport.get().console(null);
        try {
            airports.save();
        } catch (IOException ignored) {
        }
    }
}

