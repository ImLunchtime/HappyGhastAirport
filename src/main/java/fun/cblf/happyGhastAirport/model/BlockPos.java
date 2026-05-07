package fun.cblf.happyGhastAirport.model;

import org.bukkit.Location;
import org.bukkit.World;

public record BlockPos(String world, int x, int y, int z) {
    public static BlockPos from(Location l) {
        return new BlockPos(l.getWorld().getName(), l.getBlockX(), l.getBlockY(), l.getBlockZ());
    }

    public Location toLocation(World w) {
        return new Location(w, x + 0.5D, y + 0.5D, z + 0.5D);
    }
}

