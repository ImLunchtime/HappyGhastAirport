package fun.cblf.happyGhastAirport.listener;

import fun.cblf.happyGhastAirport.config.PluginConfig;
import fun.cblf.happyGhastAirport.model.BlockPos;
import fun.cblf.happyGhastAirport.service.MessageService;
import fun.cblf.happyGhastAirport.service.SelectionService;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class WandListener implements Listener {
    private final SelectionService selections;
    private final MessageService messages;
    private PluginConfig config;

    public WandListener(SelectionService selections, MessageService messages, PluginConfig config) {
        this.selections = selections;
        this.messages = messages;
        this.config = config;
    }

    public void reloadConfig(PluginConfig config) {
        this.config = config;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (!p.hasPermission("happyghastairport.admin")) return;

        Action action = e.getAction();
        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = e.getItem();
        if (item == null || item.getType() != config.wandMaterial()) return;

        Block b = e.getClickedBlock();
        if (b == null) return;

        BlockPos pos = BlockPos.from(b.getLocation());
        if (action == Action.LEFT_CLICK_BLOCK) {
            selections.setA(p.getUniqueId(), pos);
            messages.send(p, messages.apply(config.wandMessageSelectA(), Map.of(
                    "world", pos.world(),
                    "x", String.valueOf(pos.x()),
                    "y", String.valueOf(pos.y()),
                    "z", String.valueOf(pos.z())
            )));
        } else {
            selections.setB(p.getUniqueId(), pos);
            messages.send(p, messages.apply(config.wandMessageSelectB(), Map.of(
                    "world", pos.world(),
                    "x", String.valueOf(pos.x()),
                    "y", String.valueOf(pos.y()),
                    "z", String.valueOf(pos.z())
            )));
        }

        e.setCancelled(true);
    }
}

