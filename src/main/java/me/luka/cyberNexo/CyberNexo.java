package me.luka.cyberNexo;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.*;

public final class CyberNexo extends JavaPlugin implements PluginMessageListener, Listener {

//    private PackMessageListener packMessageListener;

    private ResourcePackListener resourcePackListener;

    private PlayerCombatLogoutListener playerCombatLogoutListener;

    public static final String PACK_CHANNEL = "packchannel";

    @Override
    public void onEnable() {
        TextComponent text = Component.text()
                .append(Component.text("CyberNexo has enabled", NamedTextColor.GOLD)
                        .append(Component.text("!")).toBuilder()
                        .asComponent()).build();

        getLogger().info("\u001B[32mCyberNexo is enabled!\u001B[0m");
        getComponentLogger().info(text);

        // Register listeners
        resourcePackListener = new ResourcePackListener(this);
        playerCombatLogoutListener = new PlayerCombatLogoutListener();
        getServer().getPluginManager().registerEvents(resourcePackListener, this);

        // Placeholder registration if you have it
        new NexoPlaceholder(this, resourcePackListener).register();

        // Create listener for plugin messages
//        packMessageListener = new PackMessageListener(this, resourcePackListener);

        // Register plugin messaging channels
//        getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
//        getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", packMessageListener);


        this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        this.getServer().getMessenger().registerIncomingPluginChannel(this, "BungeeCord", this);
        getServer().getPluginManager().registerEvents(this, this);
        this.getServer().getPluginManager().registerEvents(playerCombatLogoutListener, this);

        this.getCommand("gorgila").setExecutor(new GorgilaCommand());
    }

    @Override
    public void onDisable() {
        TextComponent text = Component.text()
                .append(Component.text("CyberNexo is disabled", NamedTextColor.GOLD)
                        .append(Component.text("!")).toBuilder()
                        .asComponent()).build();

        getComponentLogger().info(text);
    }

//    public PackMessageListener getPackMessageListener() {
//        return packMessageListener;
//    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("BungeeCord")) {
            return;
        }
        ByteArrayDataInput in = ByteStreams.newDataInput(message);
        String subchannel = in.readUTF();
        if (subchannel.equals("SecretInternalChannel")) {
            short len = in.readShort();
            byte[] msgbytes = new byte[len];
            in.readFully(msgbytes);

            DataInputStream msgIn = new DataInputStream(new ByteArrayInputStream(msgbytes));
            String secretMessage = null;
            try {
                secretMessage = msgIn.readUTF();
            } catch (IOException e) {

            }

            player.sendMessage("Received secret message: " + secretMessage);
            getLogger().info("Received secret message: " + secretMessage);
        } else if (subchannel.equals(PACK_CHANNEL)) {
            short len = in.readShort();
            byte[] msgbytes = new byte[len];
            in.readFully(msgbytes);

            DataInputStream msgIn = new DataInputStream(new ByteArrayInputStream(msgbytes));
            String messageStr = "";
            try {
                messageStr = msgIn.readUTF();
            } catch (IOException e) {
                e.printStackTrace();
            }

            getLogger().info("Received PACK message: " + messageStr);
            if (messageStr.equalsIgnoreCase("PACK_LOADED")) {
                resourcePackListener.addPlayer(player);
                getLogger().info("Added player " + player.getName() + " to enabled resource pack list.");
            } else if (messageStr.equalsIgnoreCase("PACK_UNLOADED")) {
                resourcePackListener.removePlayer(player);
                getLogger().info("Removed player " + player.getName() + " from enabled resource pack list.");
            }
        }
    }

//    @EventHandler
//    public void playerInteractEvent(PlayerInteractEvent event) {
//        if (!event.getAction().isLeftClick()) {
//            return;
//        }
//
//        Player player = event.getPlayer();
//        sendMessage(player, "Paper is the meaning of life", "SecretInternalChannel");
//        player.sendMessage("Sent secret message to BungeeCord!");
//        getLogger().info("Sent secret message to BungeeCord!");
//        // The response will be handled in onPluginMessageReceived
//    }

    public void sendMessage(Player player, String message, String channel) {
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("Forward");
        out.writeUTF("ALL"); // This is the target server. "ALL" will message all servers apart from the one sending the message
        out.writeUTF(channel); // This is the channel.

        ByteArrayOutputStream msgbytes = new ByteArrayOutputStream();
        DataOutputStream msgout = new DataOutputStream(msgbytes);
        try {
            msgout.writeUTF(message); // You can do anything you want with msgout
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        out.writeShort(msgbytes.toByteArray().length); // This is the length.
        out.write(msgbytes.toByteArray()); // This is the message.

        player.sendPluginMessage(this, "BungeeCord", out.toByteArray());
    }

    public void sendMessage(Player player, String message) {
        sendMessage(player, message, PACK_CHANNEL);
    }

}
