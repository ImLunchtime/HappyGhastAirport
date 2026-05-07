package fun.cblf.happyGhastAirport.config;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Locale;

public final class ConfigLoader {
    public PluginConfig load(FileConfiguration c) {
        boolean vaultRequire = c.getBoolean("vault.require", true);

        long monitorIntervalTicks = Math.max(1L, c.getLong("airport.monitor_interval_ticks", 20L));

        Material wandMaterial = materialOrFallback(c.getString("airport.wand.material"), Material.STICK);
        String wandMessageSelectA = c.getString("airport.wand.message_select_a", "已设置点A：{world} {x} {y} {z}");
        String wandMessageSelectB = c.getString("airport.wand.message_select_b", "已设置点B：{world} {x} {y} {z}");

        String entityType = strOr(c.getString("happy_ghast.entity_type"), "HAPPY_GHAST");
        String customName = strOr(c.getString("happy_ghast.custom_name"), "");
        boolean mountPlayer = c.getBoolean("happy_ghast.mount_player", true);

        String harnessMaterial = strOr(c.getString("happy_ghast.harness.material"), "WHITE_HARNESS");
        String harnessLeatherColorRgb = strOr(c.getString("happy_ghast.harness.leather_color_rgb"), "7FD4FF");

        double flyingSpeed = c.getDouble("happy_ghast.attributes.flying_speed", 0.12D);

        double depositAmount = Math.max(0D, c.getDouble("rent.deposit", 500D));
        boolean allowMultipleRentals = c.getBoolean("rent.allow_multiple", false);
        boolean cancelOnQuitRefundDeposit = c.getBoolean("rent.on_quit.cancel_and_refund_deposit", true);
        boolean protectEntity = c.getBoolean("rent.protect_entity", true);

        PricingMode pricingMode = pricingModeOrFallback(c.getString("pricing.mode"), PricingMode.FLAT);

        double minFee = Math.max(0D, c.getDouble("pricing.limits.min_fee", 0D));
        double maxFee = Math.max(minFee, c.getDouble("pricing.limits.max_fee", 1000000D));

        double flatFee = Math.max(0D, c.getDouble("pricing.flat.fee", 50D));

        double distanceBaseFee = Math.max(0D, c.getDouble("pricing.distance.base_fee", 20D));
        double distanceFeePerBlock = Math.max(0D, c.getDouble("pricing.distance.fee_per_block", 0.05D));

        double durationBaseFee = Math.max(0D, c.getDouble("pricing.duration.base_fee", 10D));
        double durationFeePerMinute = Math.max(0D, c.getDouble("pricing.duration.fee_per_minute", 2D));
        boolean durationCeilMinutes = c.getBoolean("pricing.duration.ceil_minutes", true);

        PluginConfig.Messages messages = new PluginConfig.Messages(
                c.getString("messages.prefix", "§b[乐魂机场]§r "),
                c.getString("messages.no_airport", "机场不存在：{id}"),
                c.getString("messages.airport_created", "已创建机场：{id}"),
                c.getString("messages.airport_deleted", "已删除机场：{id}"),
                c.getString("messages.airport_list_header", "机场列表："),
                c.getString("messages.airport_list_line", " - {id} ({world})"),
                c.getString("messages.airport_set_region", "已设置机场范围：{id}"),
                c.getString("messages.airport_set_spawn", "已设置生成点：{id}"),
                c.getString("messages.airport_set_console", "已绑定控制台告示牌：{id}"),
                c.getString("messages.need_selection", "请先使用选区工具设置点A与点B"),
                c.getString("messages.need_look_sign", "请看着一个告示牌方块"),
                c.getString("messages.vault_missing", "未检测到 Vault 经济系统，无法租赁"),
                c.getString("messages.already_renting", "你已经在租赁一只乐魂了"),
                c.getString("messages.deposit_paid", "已收取押金：{amount}"),
                c.getString("messages.deposit_refunded", "押金已退还：{amount}"),
                c.getString("messages.fee_charged", "已扣除租赁费用：{amount}"),
                c.getString("messages.rent_success", "租赁成功，请起飞"),
                c.getString("messages.return_success", "已归还乐魂：{from} -> {to}")
        );

        return new PluginConfig(
                vaultRequire,
                monitorIntervalTicks,
                wandMaterial,
                wandMessageSelectA,
                wandMessageSelectB,
                entityType,
                customName,
                mountPlayer,
                harnessMaterial,
                harnessLeatherColorRgb,
                flyingSpeed,
                depositAmount,
                allowMultipleRentals,
                cancelOnQuitRefundDeposit,
                protectEntity,
                pricingMode,
                minFee,
                maxFee,
                flatFee,
                distanceBaseFee,
                distanceFeePerBlock,
                durationBaseFee,
                durationFeePerMinute,
                durationCeilMinutes,
                messages
        );
    }

    private static Material materialOrFallback(String raw, Material fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        Material m = Material.matchMaterial(raw.trim().toUpperCase(Locale.ROOT));
        return m != null ? m : fallback;
    }

    private static PricingMode pricingModeOrFallback(String raw, PricingMode fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try {
            return PricingMode.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    private static String strOr(String raw, String fallback) {
        if (raw == null) return fallback;
        return raw;
    }
}

