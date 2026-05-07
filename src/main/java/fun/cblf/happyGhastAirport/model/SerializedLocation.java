package fun.cblf.happyGhastAirport.model;

import org.bukkit.Location;
import org.bukkit.World;

public record SerializedLocation(String world, double x, double y, double z, float yaw, float pitch) {
    public static SerializedLocation from(Location l) {
        return new SerializedLocation(l.getWorld().getName(), l.getX(), l.getY(), l.getZ(), l.getYaw(), l.getPitch());
    }

    public Location toLocation(World w) {
        return new Location(w, x, y, z, yaw, pitch);
    }
}

