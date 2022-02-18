package com.solexgames.friends.command;

import me.bunni.lib.acf.BaseCommand;
import me.bunni.lib.acf.ConditionFailedException;
import me.bunni.lib.acf.annotation.CommandAlias;
import me.bunni.lib.acf.annotation.Default;
import com.solexgames.friends.FriendsSpigotPlugin;
import com.solexgames.friends.model.FriendPlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

@CommandAlias("togglefriendinvitations|tfi|tfr|togglefriendinvites|togglefriendrequests|togglefriends")
public class ToggleFriendInvitationsCommand extends BaseCommand {

    @Default
    public void onDefault(Player player) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        final ChatColor chatColor = friendData.isAcceptingRequests() ? ChatColor.RED : ChatColor.GREEN;
        final String identifier = friendData.isAcceptingRequests() ? "disabled" : "enabled";

        friendData.setAcceptingRequests(!friendData.isAcceptingRequests());

        player.sendMessage(chatColor + "You've " + identifier + " friend invitations.");
    }
}
