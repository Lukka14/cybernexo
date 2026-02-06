package me.luka.cyberNexo;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import java.util.HashSet;
import java.util.Set;

public class ResourcePackListener implements Listener {

    private static final Set<String> playersWhoAccepted = new HashSet<>();
    private final CyberNexo plugin;

    public ResourcePackListener(CyberNexo plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerResourcePackStatusEvent(PlayerResourcePackStatusEvent event) {
        Player player = event.getPlayer();
        PlayerResourcePackStatusEvent.Status status = event.getStatus();

        Component text = Component.text("<!> Resource pack status: " + status.name(), NamedTextColor.GOLD);
        player.sendMessage(text);

        if (status == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
            playersWhoAccepted.add(player.getName());
            plugin.sendMessage(player, "PACK_LOADED");
        } else {
            playersWhoAccepted.remove(player.getName());
            plugin.sendMessage(player, "PACK_UNLOADED");
        }
    }

    public boolean hasPlayerAccepted(Player player) {
//        plugin.getComponentLogger().info("All players who accepted the pack: " + String.join(", ", playersWhoAccepted));
        return playersWhoAccepted.contains(player.getName());
    }

    public void addPlayer(Player player) {
        playersWhoAccepted.add(player.getName());
//        plugin.getComponentLogger().info("Player {} accepted the resource pack.", player.getName());
    }

    public void removePlayer(Player player) {
        playersWhoAccepted.remove(player.getName());
//        plugin.getComponentLogger().info("Player {} declined or unloaded the resource pack.", player.getName());
    }
}
