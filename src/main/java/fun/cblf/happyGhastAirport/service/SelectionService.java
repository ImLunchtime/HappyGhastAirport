package fun.cblf.happyGhastAirport.service;

import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.model.Cuboid;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SelectionService {
    private final Map<UUID, BlockPos> a = new ConcurrentHashMap<>();
    private final Map<UUID, BlockPos> b = new ConcurrentHashMap<>();

    public void setA(UUID playerId, BlockPos pos) {
        a.put(playerId, pos);
    }

    public void setB(UUID playerId, BlockPos pos) {
        b.put(playerId, pos);
    }

    public Optional<Cuboid> selection(UUID playerId) {
        BlockPos pa = a.get(playerId);
        BlockPos pb = b.get(playerId);
        if (pa == null || pb == null) return Optional.empty();
        if (!pa.world().equals(pb.world())) return Optional.empty();
        return Optional.of(Cuboid.fromCorners(pa, pb));
    }
}

