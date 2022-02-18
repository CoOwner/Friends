package com.solexgames.friends.listener;

import com.solexgames.friends.FriendsSpigotPlugin;
import com.solexgames.friends.model.FriendPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

public class PlayerListener implements Listener {

    @EventHandler
    public void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {
        FriendsSpigotPlugin.getInstance().getPlayerHandler().insert(
                event.getUniqueId(), new FriendPlayer(event.getUniqueId(), event.getName())
        );
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        final FriendPlayer challengePlayer = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(event.getPlayer());

        if (challengePlayer != null) {
            challengePlayer.savePlayerData(true);
        }
    }
}
