package fun.cblf.happyGhastAirport.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class AirportGuiHolder implements InventoryHolder {
    private final String airportId;
    private Inventory inventory;

    public AirportGuiHolder(String airportId) {
        this.airportId = airportId;
    }

    public String airportId() {
        return airportId;
    }

    public void inventory(Inventory inv) {
        this.inventory = inv;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}

