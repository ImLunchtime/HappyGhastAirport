package fun.cblf.happyGhastAirport.model;

import java.util.UUID;

public final class Rental {
    private final UUID entityId;
    private final UUID playerId;
    private final String originAirportId;
    private final long startEpochMillis;
    private final double depositAmount;
    private boolean hasLeftOrigin;

    public Rental(UUID entityId, UUID playerId, String originAirportId, long startEpochMillis, double depositAmount, boolean hasLeftOrigin) {
        this.entityId = entityId;
        this.playerId = playerId;
        this.originAirportId = originAirportId;
        this.startEpochMillis = startEpochMillis;
        this.depositAmount = depositAmount;
        this.hasLeftOrigin = hasLeftOrigin;
    }

    public UUID entityId() {
        return entityId;
    }

    public UUID playerId() {
        return playerId;
    }

    public String originAirportId() {
        return originAirportId;
    }

    public long startEpochMillis() {
        return startEpochMillis;
    }

    public double depositAmount() {
        return depositAmount;
    }

    public boolean hasLeftOrigin() {
        return hasLeftOrigin;
    }

    public void hasLeftOrigin(boolean v) {
        this.hasLeftOrigin = v;
    }
}

