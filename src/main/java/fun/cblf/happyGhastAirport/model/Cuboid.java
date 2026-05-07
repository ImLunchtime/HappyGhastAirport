package fun.cblf.happyGhastAirport.model;

import org.bukkit.Location;

public record Cuboid(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public static Cuboid fromCorners(BlockPos a, BlockPos b) {
        int minX = Math.min(a.x(), b.x());
        int minY = Math.min(a.y(), b.y());
        int minZ = Math.min(a.z(), b.z());
        int maxX = Math.max(a.x(), b.x());
        int maxY = Math.max(a.y(), b.y());
        int maxZ = Math.max(a.z(), b.z());
        return new Cuboid(a.world(), minX, minY, minZ, maxX, maxY, maxZ);
    }

    public boolean contains(Location l) {
        if (l == null || l.getWorld() == null) return false;
        if (!l.getWorld().getName().equals(world)) return false;
        int x = l.getBlockX();
        int y = l.getBlockY();
        int z = l.getBlockZ();
        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }
}

