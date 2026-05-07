package fun.cblf.happyGhastAirport.task;

import fun.cblf.happyGhastAirport.service.RentalService;

public final class RentalMonitorTask implements Runnable {
    private final RentalService rentals;

    public RentalMonitorTask(RentalService rentals) {
        this.rentals = rentals;
    }

    @Override
    public void run() {
        rentals.tick();
    }
}

