package fun.cblf.happyGhastAirport.service;

import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.model.Cuboid;
import fun.cblf.happyGhastAirport.model.SerializedLocation;
import fun.cblf.happyGhastAirport.storage.AirportStore;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.IOException;
import java.util.*;

public final class AirportService {
    private final AirportStore store;
    private final Map<String, String> consoleIndex = new HashMap<>();

    public AirportService(AirportStore store) {
        this.store = store;
    }

    public void load() {
        store.load();
        rebuildIndex();
    }

    public void save() throws IOException {
        store.save();
        rebuildIndex();
    }

    public Optional<Airport> find(String id) {
        return store.find(id);
    }

    public Collection<Airport> all() {
        return store.all();
    }

    public boolean exists(String id) {
        return store.exists(id);
    }

    public Airport create(String id, String worldName) {
        Airport a = store.create(id);
        a.world(worldName);
        rebuildIndex();
        return a;
    }

    public void delete(String id) {
        store.delete(id);
        rebuildIndex();
    }

    public void setRegion(Airport airport, Cuboid region) {
        airport.region(region);
        airport.world(region.world());
        rebuildIndex();
    }

    public void setConsole(Airport airport, BlockPos console) {
        airport.console(console);
        airport.world(console.world());
        rebuildIndex();
    }

    public void setSpawn(Airport airport, SerializedLocation spawn) {
        airport.spawn(spawn);
        airport.world(spawn.world());
        rebuildIndex();
    }

    public Optional<Airport> findByConsole(BlockPos pos) {
        String key = consoleKey(pos.world(), pos.x(), pos.y(), pos.z());
        String airportId = consoleIndex.get(key);
        if (airportId == null) return Optional.empty();
        return store.find(airportId);
    }

    public Optional<Airport> findByLocation(Location l) {
        for (Airport a : store.all()) {
            if (a.region() != null && a.region().contains(l)) return Optional.of(a);
        }
        return Optional.empty();
    }

    public Optional<Location> spawnLocation(Airport airport, World world) {
        if (airport.spawn() == null) return Optional.empty();
        if (!airport.spawn().world().equals(world.getName())) return Optional.empty();
        return Optional.of(airport.spawn().toLocation(world));
    }

    private void rebuildIndex() {
        consoleIndex.clear();
        for (Airport a : store.all()) {
            if (a.console() == null) continue;
            consoleIndex.put(consoleKey(a.console().world(), a.console().x(), a.console().y(), a.console().z()), a.id());
        }
    }

    private static String consoleKey(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }
}

