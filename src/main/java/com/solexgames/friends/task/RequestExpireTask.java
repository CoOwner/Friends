package com.solexgames.friends.task;

import com.solexgames.friends.FriendsSpigotPlugin;
import com.solexgames.friends.handler.RequestHandler;
import com.solexgames.friends.model.FriendRequest;
import lombok.NoArgsConstructor;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

@NoArgsConstructor
public class RequestExpireTask extends BukkitRunnable {

    @Override
    public void run() {
        final RequestHandler requestHandler = FriendsSpigotPlugin.getInstance().getRequestHandler();
        final Map<FriendRequest, Long> requestMap = new HashMap<>(requestHandler.getRequestMap());

        requestMap.forEach((friendRequest, aLong) -> {
            if (!friendRequest.isExpired()) {
                requestHandler.handleRequestRemovalFor(friendRequest, false);
            }
        });
    }
}
