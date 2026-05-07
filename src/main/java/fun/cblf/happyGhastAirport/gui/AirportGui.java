package fun.cblf.happyGhastAirport.gui;

import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.hook.VaultEconomyHook;
import fun.cblf.happyGhastAirport.model.Airport;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class AirportGui {
    public static final int SLOT_RENT = 13;

    private PluginConfig config;
    private VaultEconomyHook economy;

    public AirportGui(PluginConfig config, VaultEconomyHook economy) {
        this.config = config;
        this.economy = economy;
    }

    public void reload(PluginConfig config, VaultEconomyHook economy) {
        this.config = config;
        this.economy = economy;
    }

    public Inventory create(Airport airport) {
        AirportGuiHolder holder = new AirportGuiHolder(airport.id());
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("乐魂机场 - " + airport.id(), NamedTextColor.AQUA));
        holder.inventory(inv);

        inv.setItem(SLOT_RENT, rentItem());
        return inv;
    }

    private ItemStack rentItem() {
        ItemStack item = new ItemStack(Material.CHEST);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("租赁一只乐魂", NamedTextColor.GREEN));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("押金：" + economy.format(config.depositAmount()), NamedTextColor.YELLOW));
        lore.add(Component.text("归还时退还押金并收取租赁费用", NamedTextColor.GRAY));
        lore.add(Component.text("计费模式：" + config.pricingMode().name(), NamedTextColor.GRAY));
        meta.lore(lore);

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }
}

