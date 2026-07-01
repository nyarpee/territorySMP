package com.nyarpee.chat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class LocalChatListener implements Listener {

    private static final double LOCAL_CHAT_RADIUS = 50.0;
    

    @EventHandler
    public void onAsyncChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();

        event.setCancelled(true);

        String message = PlainTextComponentSerializer
                .plainText()
                .serialize(event.message());

        for (Player receiver : Bukkit.getOnlinePlayers()) {
            if (canHear(sender, receiver)) {
                receiver.sendMessage("§7[Local] §f" + sender.getName() + "§7: §f" + message);
            }
        }
    }

    private boolean canHear(Player sender, Player receiver) {
        if (!sender.getWorld().equals(receiver.getWorld())) {
            return false;
        }

        Location senderLocation = sender.getLocation();
        Location receiverLocation = receiver.getLocation();

        return senderLocation.distance(receiverLocation) <= LOCAL_CHAT_RADIUS;
    }
}