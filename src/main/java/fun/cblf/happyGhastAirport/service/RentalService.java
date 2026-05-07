package fun.cblf.happyGhastAirport.service;

import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.config.PricingMode;
import fun.cblf.happyGhastAirport.hook.VaultEconomyHook;
import fun.cblf.happyGhastAirport.model.Airport;
import fun.cblf.happyGhastAirport.model.Rental;
import fun.cblf.happyGhastAirport.storage.RentalStore;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.*;

public final class RentalService {
    private final JavaPlugin plugin;
    private final VaultEconomyHook economy;
    private final AirportService airports;
    private final RentalStore store;
    private final MessageService messages;

    private PluginConfig config;

    private final Map<UUID, Rental> rentalsByEntity = new LinkedHashMap<>();
    private final Map<UUID, UUID> entityByPlayer = new HashMap<>();

    private final NamespacedKey keyPlayer;
    private final NamespacedKey keyOrigin;
    private final NamespacedKey keyStart;
    private final NamespacedKey keyDeposit;
    private final NamespacedKey keyHasLeft;

    public RentalService(JavaPlugin plugin, VaultEconomyHook economy, AirportService airports, RentalStore store, MessageService messages, PluginConfig config) {
        this.plugin = plugin;
        this.economy = economy;
        this.airports = airports;
        this.store = store;
        this.messages = messages;
        this.config = config;
        this.keyPlayer = new NamespacedKey(plugin, "rental_player");
        this.keyOrigin = new NamespacedKey(plugin, "rental_origin");
        this.keyStart = new NamespacedKey(plugin, "rental_start");
        this.keyDeposit = new NamespacedKey(plugin, "rental_deposit");
        this.keyHasLeft = new NamespacedKey(plugin, "rental_left_origin");
    }

    public void reloadConfig(PluginConfig config) {
        this.config = config;
    }

    public void load() {
        rentalsByEntity.clear();
        entityByPlayer.clear();

        Map<UUID, Rental> loaded = store.load();
        for (Rental r : loaded.values()) {
            Entity e = Bukkit.getEntity(r.entityId());
            if (!(e instanceof LivingEntity le)) continue;
            if (!isExpectedEntityType(le.getType(), config.happyGhastEntityType())) continue;
            rentalsByEntity.put(r.entityId(), r);
            entityByPlayer.put(r.playerId(), r.entityId());
            ensurePdc(le, r);
        }

        for (World w : Bukkit.getWorlds()) {
            for (Entity e : w.getEntities()) {
                if (!(e instanceof LivingEntity le)) continue;
                Rental r = readFromPdc(le);
                if (r == null) continue;
                rentalsByEntity.putIfAbsent(r.entityId(), r);
                entityByPlayer.putIfAbsent(r.playerId(), r.entityId());
            }
        }
    }

    public void save() {
        try {
            store.save(rentalsByEntity);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save rentals.yml: " + e.getMessage());
        }
    }

    public boolean isRentedEntity(UUID entityId) {
        return rentalsByEntity.containsKey(entityId);
    }

    public Optional<Rental> rentalByEntity(UUID entityId) {
        return Optional.ofNullable(rentalsByEntity.get(entityId));
    }

    public Optional<Rental> rentalByPlayer(UUID playerId) {
        UUID entityId = entityByPlayer.get(playerId);
        if (entityId == null) return Optional.empty();
        return Optional.ofNullable(rentalsByEntity.get(entityId));
    }

    public boolean rent(Player player, Airport airport) {
        if (economy.economy().isEmpty()) {
            messages.send(player, messages.messages().vaultMissing());
            return false;
        }

        if (!config.allowMultipleRentals() && entityByPlayer.containsKey(player.getUniqueId())) {
            messages.send(player, messages.messages().alreadyRenting());
            return false;
        }

        if (airport.spawn() == null) return false;
        World world = Bukkit.getWorld(airport.spawn().world());
        if (world == null) return false;

        Location spawn = airport.spawn().toLocation(world);

        double deposit = config.depositAmount();
        OfflinePlayer op = player;
        if (deposit > 0D) {
            if (!economy.has(op, deposit)) return false;
            EconomyResponse r = economy.withdraw(op, deposit);
            if (!r.transactionSuccess()) return false;
            messages.send(player, messages.messages().depositPaid(), Map.of("amount", economy.format(deposit)));
        }

        LivingEntity entity;
        try {
            EntityType type = resolveHappyGhastType();
            Entity spawned = world.spawnEntity(spawn, type);
            if (!(spawned instanceof LivingEntity le)) {
                spawned.remove();
                if (deposit > 0D) economy.deposit(op, deposit);
                return false;
            }
            entity = le;
        } catch (IllegalArgumentException ex) {
            if (deposit > 0D) economy.deposit(op, deposit);
            return false;
        }

        if (entity instanceof LivingEntity le) {
            le.setRemoveWhenFarAway(false);
        }

        if (config.happyGhastCustomName() != null && !config.happyGhastCustomName().isBlank()) {
            entity.customName(Component.text(config.happyGhastCustomName()));
            entity.setCustomNameVisible(true);
        }

        applyHarness(entity);
        applyFlyingSpeed(entity);

        if (config.happyGhastMountPlayer()) {
            entity.addPassenger(player);
        }

        Rental rental = new Rental(entity.getUniqueId(), player.getUniqueId(), airport.id(), System.currentTimeMillis(), deposit, false);
        rentalsByEntity.put(entity.getUniqueId(), rental);
        entityByPlayer.put(player.getUniqueId(), entity.getUniqueId());
        ensurePdc(entity, rental);
        save();

        messages.send(player, messages.messages().rentSuccess());
        return true;
    }

    public void cancelOnQuit(Player player) {
        if (!config.cancelOnQuitRefundDeposit()) return;
        UUID entityId = entityByPlayer.remove(player.getUniqueId());
        if (entityId == null) return;
        Rental rental = rentalsByEntity.remove(entityId);
        if (rental == null) return;

        Entity e = Bukkit.getEntity(entityId);
        if (e != null) e.remove();

        if (economy.economy().isPresent() && rental.depositAmount() > 0D) {
            economy.deposit(player, rental.depositAmount());
            messages.send(player, messages.messages().depositRefunded(), Map.of("amount", economy.format(rental.depositAmount())));
        }

        save();
    }

    public void tick() {
        if (rentalsByEntity.isEmpty()) return;

        List<UUID> toSettle = new ArrayList<>();
        Map<UUID, String> destinationByEntity = new HashMap<>();

        for (Rental r : rentalsByEntity.values()) {
            Entity e = Bukkit.getEntity(r.entityId());
            if (!(e instanceof LivingEntity le) || le.isDead()) continue;

            Optional<Airport> origin = airports.find(r.originAirportId());
            if (origin.isEmpty() || origin.get().region() == null) continue;

            Location loc = le.getLocation();
            boolean inOrigin = origin.get().region().contains(loc);
            if (!r.hasLeftOrigin()) {
                if (!inOrigin) {
                    r.hasLeftOrigin(true);
                    setHasLeftPdc(le, true);
                }
                continue;
            }

            Optional<Airport> dest = airports.findByLocation(loc);
            if (dest.isPresent() && dest.get().region() != null) {
                toSettle.add(r.entityId());
                destinationByEntity.put(r.entityId(), dest.get().id());
            }
        }

        if (toSettle.isEmpty()) return;

        for (UUID entityId : toSettle) {
            Rental r = rentalsByEntity.get(entityId);
            if (r == null) continue;
            String destId = destinationByEntity.get(entityId);
            if (destId == null) continue;
            settle(entityId, r, destId);
        }
    }

    private void settle(UUID entityId, Rental rental, String destinationAirportId) {
        rentalsByEntity.remove(entityId);
        entityByPlayer.remove(rental.playerId());

        Entity e = Bukkit.getEntity(entityId);
        if (e != null) e.remove();

        double fee = computeFee(rental.originAirportId(), destinationAirportId, rental.startEpochMillis());
        fee = clamp(fee, config.minFee(), config.maxFee());

        if (economy.economy().isPresent()) {
            OfflinePlayer p = Bukkit.getOfflinePlayer(rental.playerId());
            if (rental.depositAmount() > 0D) {
                economy.deposit(p, rental.depositAmount());
                if (p.isOnline()) {
                    messages.send(p.getPlayer(), messages.messages().depositRefunded(), Map.of("amount", economy.format(rental.depositAmount())));
                }
            }
            if (fee > 0D) {
                economy.withdraw(p, fee);
                if (p.isOnline()) {
                    messages.send(p.getPlayer(), messages.messages().feeCharged(), Map.of("amount", economy.format(fee)));
                }
            }
            if (p.isOnline()) {
                messages.send(p.getPlayer(), messages.messages().returnSuccess(), Map.of("from", rental.originAirportId(), "to", destinationAirportId));
            }
        }

        save();
    }

    private double computeFee(String originId, String destId, long startEpochMillis) {
        PricingMode mode = config.pricingMode();
        return switch (mode) {
            case FLAT -> config.flatFee();
            case DISTANCE -> distanceFee(originId, destId);
            case DURATION -> durationFee(startEpochMillis);
        };
    }

    private double distanceFee(String originId, String destId) {
        Optional<Airport> a = airports.find(originId);
        Optional<Airport> b = airports.find(destId);
        if (a.isEmpty() || b.isEmpty()) return config.distanceBaseFee();
        if (a.get().spawn() == null || b.get().spawn() == null) return config.distanceBaseFee();
        if (!a.get().spawn().world().equals(b.get().spawn().world())) return config.distanceBaseFee();
        World w = Bukkit.getWorld(a.get().spawn().world());
        if (w == null) return config.distanceBaseFee();
        Location la = a.get().spawn().toLocation(w);
        Location lb = b.get().spawn().toLocation(w);
        double d = la.distance(lb);
        return config.distanceBaseFee() + d * config.distanceFeePerBlock();
    }

    private double durationFee(long startEpochMillis) {
        if (startEpochMillis <= 0L) return config.durationBaseFee();
        Duration d = Duration.ofMillis(Math.max(0L, System.currentTimeMillis() - startEpochMillis));
        double minutes = d.toMillis() / 60000D;
        if (config.durationCeilMinutes()) minutes = Math.ceil(minutes);
        return config.durationBaseFee() + minutes * config.durationFeePerMinute();
    }

    private void applyHarness(LivingEntity entity) {
        ItemStack item = createHarnessItem();
        if (item == null) return;

        if (entity instanceof Ageable a) {
            a.setAdult();
        }

        EntityEquipment eq = entity.getEquipment();
        if (eq == null) return;

        try {
            eq.setItem(EquipmentSlot.BODY, item);
            ItemStack applied = eq.getItem(EquipmentSlot.BODY);
            if (applied != null && applied.getType() == item.getType()) return;
        } catch (Throwable ignored) {
        }

        if (trySetHarnessReflectively(entity, item)) return;

        eq.setChestplate(item);
    }

    private static boolean trySetHarnessReflectively(LivingEntity entity, ItemStack item) {
        for (Method m : entity.getClass().getMethods()) {
            if (m.getParameterCount() != 1) continue;
            if (!m.getParameterTypes()[0].isAssignableFrom(ItemStack.class)) continue;
            String name = m.getName().toLowerCase(Locale.ROOT);
            if (!name.contains("harness")) continue;
            try {
                m.invoke(entity, item);
                return true;
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return false;
    }

    private ItemStack createHarnessItem() {
        String raw = config.harnessMaterialName();
        Material m = Material.matchMaterial(raw);
        if (m == null && raw != null && raw.equalsIgnoreCase("HARNESS")) {
            m = Material.matchMaterial("WHITE_HARNESS");
        }
        if (m != null) return new ItemStack(m);

        Material leather = Material.matchMaterial("LEATHER_HORSE_ARMOR");
        if (leather == null) return null;
        ItemStack item = new ItemStack(leather);
        applyLeatherColor(item, config.harnessLeatherColorRgb());
        return item;
    }

    private static void applyLeatherColor(ItemStack item, String rgbHex) {
        if (item == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        Color c = parseHexColor(rgbHex);
        if (c == null) return;
        try {
            Method m = meta.getClass().getMethod("setColor", Color.class);
            m.invoke(meta, c);
            item.setItemMeta(meta);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private void applyFlyingSpeed(LivingEntity entity) {
        Attribute attr = resolveAttribute("minecraft:flying_speed");
        if (attr == null) {
            attr = resolveAttribute("minecraft:generic.flying_speed");
        }
        if (attr == null) return;
        AttributeInstance inst = entity.getAttribute(attr);
        if (inst == null) {
            try {
                entity.registerAttribute(attr);
            } catch (Throwable ignored) {
            }
            inst = entity.getAttribute(attr);
        }
        if (inst == null) return;
        inst.setBaseValue(config.flyingSpeed());
    }

    private static Attribute resolveAttribute(String name) {
        if (name == null || name.isBlank()) return null;

        String s = name.trim();
        Attribute fromRegistry = resolveAttributeFromRegistry(s);
        if (fromRegistry != null) return fromRegistry;

        try {
            Method valueOf = Attribute.class.getMethod("valueOf", String.class);
            Object out = valueOf.invoke(null, s);
            return (out instanceof Attribute a) ? a : null;
        } catch (ReflectiveOperationException | IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Attribute resolveAttributeFromRegistry(String raw) {
        NamespacedKey key = toAttributeKey(raw);
        if (key == null) return null;
        try {
            return Registry.ATTRIBUTE.get(key);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static NamespacedKey toAttributeKey(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT);
        if (s.isBlank()) return null;

        if (s.contains(":")) {
            try {
                return NamespacedKey.fromString(s);
            } catch (Throwable ignored) {
                return null;
            }
        }

        if (s.equals("generic_flying_speed")) s = "generic.flying_speed";
        s = s.replace('_', '.');
        return NamespacedKey.minecraft(s);
    }

    private static Color parseHexColor(String hex) {
        if (hex == null) return null;
        String s = hex.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() != 6) return null;
        try {
            int rgb = Integer.parseInt(s, 16);
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            return Color.fromRGB(r, g, b);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean isExpectedEntityType(EntityType actual, String expected) {
        if (expected == null || expected.isBlank()) return true;
        try {
            EntityType t = EntityType.valueOf(expected.trim().toUpperCase(Locale.ROOT));
            return actual == t;
        } catch (IllegalArgumentException ex) {
            return true;
        }
    }

    private EntityType resolveHappyGhastType() {
        EntityType configured = entityTypeOrNull(config.happyGhastEntityType());
        if (configured != null) return configured;
        EntityType happy = entityTypeOrNull("HAPPY_GHAST");
        if (happy != null) return happy;
        EntityType ghast = entityTypeOrNull("GHAST");
        if (ghast != null) return ghast;
        throw new IllegalArgumentException("No supported entity type for happy ghast");
    }

    private static EntityType entityTypeOrNull(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return EntityType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private void ensurePdc(LivingEntity entity, Rental rental) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(keyPlayer, PersistentDataType.STRING, rental.playerId().toString());
        pdc.set(keyOrigin, PersistentDataType.STRING, rental.originAirportId());
        pdc.set(keyStart, PersistentDataType.LONG, rental.startEpochMillis());
        pdc.set(keyDeposit, PersistentDataType.DOUBLE, rental.depositAmount());
        pdc.set(keyHasLeft, PersistentDataType.BYTE, (byte) (rental.hasLeftOrigin() ? 1 : 0));
    }

    private void setHasLeftPdc(LivingEntity entity, boolean hasLeftOrigin) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(keyHasLeft, PersistentDataType.BYTE, (byte) (hasLeftOrigin ? 1 : 0));
    }

    private Rental readFromPdc(LivingEntity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        String player = pdc.get(keyPlayer, PersistentDataType.STRING);
        String origin = pdc.get(keyOrigin, PersistentDataType.STRING);
        Long start = pdc.get(keyStart, PersistentDataType.LONG);
        Double deposit = pdc.get(keyDeposit, PersistentDataType.DOUBLE);
        Byte left = pdc.get(keyHasLeft, PersistentDataType.BYTE);
        if (player == null || origin == null || start == null || deposit == null) return null;
        UUID playerId;
        try {
            playerId = UUID.fromString(player);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
        boolean hasLeft = left != null && left != 0;
        return new Rental(entity.getUniqueId(), playerId, origin, start, deposit, hasLeft);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}

