package net.orbitgames.friends.jedis;

import net.orbitgames.friends.FriendsSpigotPlugin;
import net.orbitgames.friends.FriendsSpigotConstants;
import me.bunni.libs.commons.redis.annotation.Subscription;
import me.bunni.libs.commons.redis.handler.JedisHandler;
import me.bunni.libs.commons.redis.json.JsonAppender;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.util.CC;

import java.util.function.Consumer;

/**
 * @author GrowlyX
 * @since 6/22/2021
 */

public class FriendsJedisSubscriber implements JedisHandler {

    @Subscription(action = "friend_net_connect")
    public void onFriendConnect(JsonAppender jsonAppender) {
        final String username = jsonAppender.getParam("username");

        this.consumeFriendsOf(username, player -> {
            player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + CC.PRIMARY+ username + CC.SECONDARY + " joined.");
        });
    }

    @Subscription(action = "friend_net_leave")
    public void onFriendLeave(JsonAppender jsonAppender) {
        final String username = jsonAppender.getParam("username");

        this.consumeFriendsOf(username, player -> {
            player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + CC.PRIMARY + username + CC.SECONDARY + " left.");
        });
    }

    public void consumeFriendsOf(String username, Consumer<? super Player> consumer) {
        FriendsSpigotPlugin.getInstance().getPlayerHandler().getPlayerTypeMap().values().stream()
                .filter(friendPlayer -> friendPlayer.getFriendController().getFriendMap().containsKey(username))
                .forEach(friendPlayer -> {
                    final Player player = Bukkit.getPlayer(friendPlayer.getUuid());

                    if (player != null && !player.getName().equalsIgnoreCase(username)) {
                        consumer.accept(player);
                    }
                });
    }
}
