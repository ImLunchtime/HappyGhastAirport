package fun.cblf.happyGhastAirport.config;

import org.bukkit.Material;

public record PluginConfig(
        boolean vaultRequire,
        long monitorIntervalTicks,
        Material wandMaterial,
        String wandMessageSelectA,
        String wandMessageSelectB,
        String happyGhastEntityType,
        String happyGhastCustomName,
        boolean happyGhastMountPlayer,
        String harnessMaterialName,
        String harnessLeatherColorRgb,
        double flyingSpeed,
        double depositAmount,
        boolean allowMultipleRentals,
        boolean cancelOnQuitRefundDeposit,
        boolean protectEntity,
        PricingMode pricingMode,
        double minFee,
        double maxFee,
        double flatFee,
        double distanceBaseFee,
        double distanceFeePerBlock,
        double durationBaseFee,
        double durationFeePerMinute,
        boolean durationCeilMinutes,
        Messages messages
) {
    public record Messages(
            String prefix,
            String noAirport,
            String airportCreated,
            String airportDeleted,
            String airportListHeader,
            String airportListLine,
            String airportSetRegion,
            String airportSetSpawn,
            String airportSetConsole,
            String needSelection,
            String needLookSign,
            String vaultMissing,
            String alreadyRenting,
            String depositPaid,
            String depositRefunded,
            String feeCharged,
            String rentSuccess,
            String returnSuccess
    ) {
    }
}

