package fun.cblf.happyGhastAirport.hook;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Optional;

public final class VaultEconomyHook {
    private Economy economy;

    public Optional<Economy> economy() {
        return Optional.ofNullable(economy);
    }

    public boolean setup(Plugin plugin) {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        economy = rsp.getProvider();
        return economy != null;
    }

    public boolean has(OfflinePlayer p, double amount) {
        if (economy == null) return false;
        return economy.has(p, amount);
    }

    public EconomyResponse withdraw(OfflinePlayer p, double amount) {
        if (economy == null) throw new IllegalStateException("Economy not available");
        return economy.withdrawPlayer(p, amount);
    }

    public EconomyResponse deposit(OfflinePlayer p, double amount) {
        if (economy == null) throw new IllegalStateException("Economy not available");
        return economy.depositPlayer(p, amount);
    }

    public String format(double amount) {
        if (economy == null) return String.valueOf(amount);
        return economy.format(amount);
    }
}

