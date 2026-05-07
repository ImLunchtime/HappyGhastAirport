package fun.cblf.happyGhastAirport.service;

import fun.cblf.happyGhastAirport.config.PluginConfig;
import org.bukkit.command.CommandSender;

import java.util.Map;

public final class MessageService {
    private PluginConfig.Messages m;

    public MessageService(PluginConfig.Messages messages) {
        this.m = messages;
    }

    public void reload(PluginConfig.Messages messages) {
        this.m = messages;
    }

    public void send(CommandSender sender, String raw) {
        sender.sendMessage(m.prefix() + raw);
    }

    public void send(CommandSender sender, String raw, Map<String, String> placeholders) {
        send(sender, apply(raw, placeholders));
    }

    public String apply(String raw, Map<String, String> placeholders) {
        String out = raw;
        for (Map.Entry<String, String> e : placeholders.entrySet()) {
            out = out.replace("{" + e.getKey() + "}", e.getValue());
        }
        return out;
    }

    public PluginConfig.Messages messages() {
        return m;
    }
}

