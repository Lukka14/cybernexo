package me.luka.cyberNexo;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

public class NexoPlaceholder extends PlaceholderExpansion {

    private final CyberNexo plugin;

    private final ResourcePackListener resourcePackListener;

    public NexoPlaceholder(CyberNexo plugin, ResourcePackListener resourcePackListener) {
        this.plugin = plugin;
        this.resourcePackListener = resourcePackListener;
    }

    @Override
    public String getIdentifier() {
        return "cybernexo";
    }

    @Override
    public String getAuthor() {
        return "Lukka14";
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // important: allows the expansion to stay registered on reload
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, String params) {

        if (params.equalsIgnoreCase("pack_loaded")) {
            return String.valueOf(resourcePackListener.hasPlayerAccepted(player));
        }

        // Example: %myplugin_health%
        if (params.equalsIgnoreCase("health")) {
            return player != null ? String.valueOf(player.getHealth()) : "0";
        }

        return null;
    }
}
