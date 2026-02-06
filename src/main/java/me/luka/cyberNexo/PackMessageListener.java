//package me.luka.cyberNexo;
//
//import com.google.common.io.ByteArrayDataInput;
//import com.google.common.io.ByteArrayDataOutput;
//import com.google.common.io.ByteStreams;
//import org.bukkit.entity.Player;
//import org.bukkit.plugin.messaging.PluginMessageListener;
//
//import java.io.*;
//
//public class PackMessageListener implements PluginMessageListener {
//
//    public static final String CHANNEL = "cybernexo:pack"; // inner channel
//
//    private final CyberNexo plugin;
//
//    private final ResourcePackListener resourcePackListener;
//
//    public PackMessageListener(CyberNexo plugin, ResourcePackListener resourcePackListener) {
//        this.plugin = plugin;
//        this.resourcePackListener = resourcePackListener;
//    }
//
//    @Override
//    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
//        if (!channel.equals("BungeeCord")) {
//            return;
//        }
//        ByteArrayDataInput in = ByteStreams.newDataInput(message);
//        String subchannel = in.readUTF();
//        if (subchannel.equals("SecretInternalChannel")) {
//            short len = in.readShort();
//            byte[] msgbytes = new byte[len];
//            in.readFully(msgbytes);
//
//            DataInputStream msgIn = new DataInputStream(new ByteArrayInputStream(msgbytes));
//            try {
//                String messageStr = msgIn.readUTF();
//
//                if (messageStr.equalsIgnoreCase("PACK_LOADED")) {
//                    resourcePackListener.addPlayer(player.getUniqueId());
//                } else if (messageStr.equalsIgnoreCase("PACK_UNLOADED")) {
//                    resourcePackListener.removePlayer(player.getUniqueId());
//                }
//
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        }
//    }
//
//
//    public void sendMessage(Player player, String message) {
//        ByteArrayDataOutput out = ByteStreams.newDataOutput();
//        out.writeUTF("Forward");
//        out.writeUTF("ALL"); // This is the target server. "ALL" will message all servers apart from the one sending the message
//        out.writeUTF("SecretInternalChannel"); // This is the channel.
//
//        ByteArrayOutputStream msgbytes = new ByteArrayOutputStream();
//        DataOutputStream msgout = new DataOutputStream(msgbytes);
//        try {
//            msgout.writeUTF(message); // You can do anything you want with msgout
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
////        msgout.writeShort(42); // Writing a random short
//
//        out.writeShort(msgbytes.toByteArray().length); // This is the length.
//        out.write(msgbytes.toByteArray()); // This is the message.
//
//        player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
//        // The response will be handled in onPluginMessageReceived
//    }
//}
