package me.luka.cyberNexo;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.commands.WarpNotFoundException;
import me.chancesd.pvpmanager.event.PlayerCombatLogEvent;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerCombatLogoutListener implements Listener {

    public List<UUID> combatLoggedPlayers = new ArrayList<>();

    @EventHandler(priority = EventPriority.MONITOR)
    void onLSCPlayerByPlayerDeathEvent(PlayerCombatLogEvent event) {
        Player player = event.getPlayer();
        player.setRespawnLocation(player.getWorld().getSpawnLocation());

        combatLoggedPlayers.add(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    void onPlayerJoinEvent(org.bukkit.event.player.PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Server server = Bukkit.getServer();
        Essentials essentials = (Essentials) server.getPluginManager().getPlugin("Essentials");

        if (!combatLoggedPlayers.contains(player.getUniqueId())) {
            return;
        }

        combatLoggedPlayers.remove(player.getUniqueId());
        try {
            player.teleport(essentials.getWarps().getWarp("spawn"));
        } catch (WarpNotFoundException e) {
            server.getLogger().warning("Warp spawn not found: " + e.getMessage());
        }

    }

}
