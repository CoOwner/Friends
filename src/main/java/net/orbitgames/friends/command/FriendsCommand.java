package net.orbitgames.friends.command;

import net.orbitgames.friends.FriendsSpigotPlugin;
import net.orbitgames.friends.builder.PaginatedClickableViewer;
import net.orbitgames.friends.handler.RequestHandler;
import net.orbitgames.friends.model.Friend;
import net.orbitgames.friends.model.FriendPlayer;
import net.orbitgames.friends.model.FriendRequest;
import net.orbitgames.friends.util.Clickable;
import me.bunni.lib.acf.BaseCommand;
import me.bunni.lib.acf.CommandHelp;
import me.bunni.lib.acf.ConditionFailedException;
import me.bunni.lib.acf.annotation.*;
import net.md_5.bungee.api.chat.ClickEvent;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.util.CC;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * @author GrowlyX
 * @since 6/22/2021
 */

@CommandAlias("friends|friend|f|fr")
public class FriendsCommand extends BaseCommand {

    private static final SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    @Default
    @HelpCommand
    @Syntax("[page]")
    public void doHelp(Player player, CommandHelp help) {
        help.showHelp();
    }

    @Subcommand("add")
    @Syntax("<player>")
    @Description("Send a friend request to a player.")
    public void addPlayer(Player player, FriendPlayer targetData) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        if (friendData == targetData) {
            throw new ConditionFailedException("You cannot send friend requests to yourself.");
        }

        if (!targetData.isAcceptingRequests()) {
            throw new ConditionFailedException(ChatColor.YELLOW + targetData.getName() + ChatColor.RED + " has their friend requests disabled.");
        }

        if (friendData.getFriendController().getFriendMap().get(targetData.getName()) != null) {
            throw new ConditionFailedException("You already have that player as a friend.");
        }

        if (targetData.getFriendController().getFriendMap().get(friendData.getName()) != null) {
            throw new ConditionFailedException("That player already has you as a friend.");
        }

        final RequestHandler requestHandler = FriendsSpigotPlugin.getInstance().getRequestHandler();
        final Player bukkitPlayer = Bukkit.getPlayer(targetData.getUuid());

        if (requestHandler.hasSentARequest(bukkitPlayer, player)) {
            throw new ConditionFailedException("You've already sent a friend request to " + ChatColor.YELLOW + targetData.getName() + ChatColor.RED + ", please wait.");
        }

        FriendsSpigotPlugin.getInstance().getRequestHandler().handleRequestSendFor(player, bukkitPlayer);
    }

    @Subcommand("accept")
    @Syntax("<player>")
    @Description("Accept a player's friend request.")
    public void acceptPlayer(Player player, FriendPlayer target) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        final FriendRequest request = FriendsSpigotPlugin.getInstance().getRequestHandler().fetchRequest(target.getPlayer(), player);

        if (request == null) {
            throw new ConditionFailedException("You don't have a friend request from " + ChatColor.YELLOW + target.getPlayer().getName() + ChatColor.RED + ".");
        }

        FriendsSpigotPlugin.getInstance().getRequestHandler().handleRequestAcceptFor(request);
    }

    @Subcommand("decline")
    @Syntax("<player>")
    @Description("Decline a player's friend request.")
    public void declinePlayer(Player player, @Name("player") FriendPlayer target) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        final FriendRequest request = FriendsSpigotPlugin.getInstance().getRequestHandler().fetchRequest(player, target.getPlayer());

        if (request == null) {
            throw new ConditionFailedException("You don't have a friend request from " + ChatColor.YELLOW + target.getPlayer().getName() + ChatColor.RED + ".");
        }

        FriendsSpigotPlugin.getInstance().getRequestHandler().handleRequestRemovalFor(request, true);
    }

    @Syntax("<player>")
    @Subcommand("remove")
    @Description("Remove a player from your friends list.")
    public void removePlayer(Player player, @Name("player") String playerName) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        if (!friendData.getFriendController().getFriendMap().containsKey(playerName)) {
            throw new ConditionFailedException("You don't have that player as a friend.");
        }

        FriendsSpigotPlugin.getInstance().getRequestHandler().handleFriendRemovalFor(player, playerName);
    }

    @Subcommand("list|l")
    @Description("List your current friends.")
    public void listPlayers(Player player, @Optional @Name("page") Integer page) {
        final FriendPlayer friendData = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByPlayer(player);

        if (friendData == null) {
            throw new ConditionFailedException("Something went wrong, your data doesn't exist.");
        }

        if (friendData.getFriendController().getFriendMap().isEmpty()) {
            throw new ConditionFailedException("This friends list is empty.");
        }

        final Collection<Friend> friendList = friendData.getFriendController().getFriendMap().values();
        final PaginatedClickableViewer clickableViewer = new PaginatedClickableViewer(10, "Friends");
        final List<Clickable> clickableList = new ArrayList<>();

        friendList.forEach(friend -> {
            final Clickable clickable = new Clickable("");
            final Date additionDate = friend.getAdditionDate();
            final String hoverMessage = StringUtils.join(new String[]{
                    CC.SECONDARY + ChatColor.STRIKETHROUGH.toString() + "---------------------------------",
                    CC.SECONDARY + "Added on: " + ChatColor.WHITE + FriendsCommand.SIMPLE_DATE_FORMAT.format(additionDate),
                    CC.SECONDARY + "Status: " + (friend.isOnline(player) ? ChatColor.GREEN + "Online" : ChatColor.RED + "Offline"),
                    CC.SECONDARY + " ",
                    ChatColor.GRAY + "Click to connect to their server.",
                    CC.SECONDARY + ChatColor.STRIKETHROUGH.toString() + "---------------------------------"
            }, "\n");

            clickable.add(
                    (friend.isOnline(player) ? ChatColor.GREEN.toString() : ChatColor.GRAY.toString()) + " • " + friend.getUsername() + ChatColor.GRAY + ChatColor.ITALIC.toString() + " (Hover for information)",
                    hoverMessage,
                    friend.isOnline(player) ? "/joinqueue " + friend.getServer(player) : null,
                    ClickEvent.Action.RUN_COMMAND
            );

            clickableList.add(clickable);
        });

        clickableViewer.display(player, page == null ? 1 : page, clickableList);
    }
}
