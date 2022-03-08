package net.orbitgames.friends.handler;

import com.cryptomorin.xseries.XSound;
import net.orbitgames.friends.FriendsSpigotPlugin;
import net.orbitgames.friends.FriendsSpigotConstants;
import net.orbitgames.friends.model.Friend;
import net.orbitgames.friends.model.FriendPlayer;
import net.orbitgames.friends.model.FriendRequest;
import net.orbitgames.friends.task.RequestExpireTask;
import net.orbitgames.friends.util.Clickable;
import lombok.Getter;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.util.CC;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

@Getter
public class RequestHandler {

    private final Map<FriendRequest, Long> requestMap = new HashMap<>();

    public void setupTasks() {
        new RequestExpireTask().runTaskTimerAsynchronously(FriendsSpigotPlugin.getInstance(), 20L, 20L);
    }

    public void handleRequestRemovalFor(FriendRequest request, Boolean beenDeclined) {
        Arrays.asList(request.getSender(), request.getTarget()).forEach(uuid -> {
            final Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                if (uuid.equals(request.getSender())) {
                    player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + "Your friend to " + request.getTargetUsername() + CC.SECONDARY + " has " + (beenDeclined ? ChatColor.RED + "been declined" : ChatColor.GOLD + "expired") + ChatColor.YELLOW + ".");
                } else if (uuid.equals(request.getTarget())) {
                    if (beenDeclined) {
                        player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + "You've declined " + request.getSenderUsername() + CC.SECONDARY + "'s friend request.");
                    } else {
                        player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + request.getSenderUsername() + CC.SECONDARY + "'s friend request has expired.");
                    }
                }
            }
        });

        this.getRequestMap().remove(request);
    }

    public void handleRequestAcceptFor(FriendRequest request) {
        Arrays.asList(request.getSender(), request.getTarget()).forEach(uuid -> {
            final Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                if (uuid.equals(request.getSender())) {
                    player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + "Your friend request to " + request.getTargetUsername() + ChatColor.YELLOW + " has been " + ChatColor.GREEN + "accepted" + ChatColor.YELLOW + ".");
                } else if (uuid.equals(request.getTarget())) {
                    player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + "You've accepted " + request.getSenderUsername() + ChatColor.YELLOW + "'s friend request.");
                }
            }
        });

        final FriendPlayer player = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByUuid(request.getSender());

        if (player != null) {
            final Friend friend = new Friend(request.getTarget(), request.getTargetUsername(), new Date());
            player.getFriendController().getFriendMap().put(request.getTargetRawName(), friend);

            player.savePlayerData(false);
        }

        final FriendPlayer otherPlayer = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByUuid(request.getTarget());

        if (player != null) {
            final Friend friend = new Friend(request.getSender(), request.getSenderUsername(), new Date());
            otherPlayer.getFriendController().getFriendMap().put(request.getSenderRawName(), friend);

            otherPlayer.savePlayerData(false);
        }

        this.requestMap.remove(request);
    }

    public void handleRequestSendFor(Player sender, Player target) {
        final FriendRequest request =  new FriendRequest(
                sender.getUniqueId(),
                sender.getDisplayName(),
                sender.getName(),
                target.getUniqueId(),
                target.getDisplayName(),
                target.getName(),
                System.currentTimeMillis()
        );

        Arrays.asList(request.getSender(), request.getTarget()).forEach(uuid -> {
            final Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                if (uuid.equals(request.getSender())) {
                    player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + CC.SECONDARY + "You've sent a friend request to " + CC.PRIMARY + target.getName() + CC.SECONDARY + "!");
                } else if (uuid.equals(request.getTarget())) {
                    final Clickable clickable = new Clickable(FriendsSpigotConstants.FRIEND_PREFIX);

                    clickable.add(
                            ChatColor.GREEN + ChatColor.BOLD.toString() + "[Accept] ",
                            ChatColor.GREEN + "Click to accept " + request.getSenderUsername() + "'s " + ChatColor.GREEN + "friend request.",
                            "/friend accept " + request.getSenderRawName(),
                            ClickEvent.Action.RUN_COMMAND
                    );

                    clickable.add(
                            ChatColor.RED + ChatColor.BOLD.toString() + "[Decline] ",
                            ChatColor.RED + "Click to decline " + request.getSenderUsername() + "'s " + ChatColor.RED + "friend request.",
                            "/friend decline " + request.getSenderRawName(),
                            ClickEvent.Action.RUN_COMMAND
                    );

                    clickable.add(
                            ChatColor.GOLD + ChatColor.BOLD.toString() + "[Ignore] ",
                            ChatColor.GOLD + "Click to ignore " + request.getSenderUsername() + ChatColor.GOLD + ".\n\n" + ChatColor.RED + ChatColor.BOLD.toString() + "WARNING: " + ChatColor.RED + "You will not be able to contact\n" + ChatColor.RED + "this player in any way on our server.",
                            "/ignore " + request.getSenderRawName(),
                            ClickEvent.Action.RUN_COMMAND
                    );

                    player.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + request.getSenderUsername() + CC.SECONDARY + " has sent you a friend request.");
                    player.spigot().sendMessage(clickable.asComponents());

                    player.playSound(player.getLocation(), XSound.BLOCK_NOTE_BLOCK_PLING.parseSound(), 1.0F, 1.0F);
                }
            }
        });

        this.requestMap.put(request, System.currentTimeMillis());
    }

    public void handleFriendRemovalFor(Player sender, String target) {
        final FriendPlayer player = FriendsSpigotPlugin.getInstance().getPlayerHandler().getByUuid(sender.getUniqueId());
        player.getFriendController().getFriendMap().remove(target);
        player.savePlayerData(false);

        sender.sendMessage(FriendsSpigotConstants.FRIEND_PREFIX + "You've removed " + CC.PRIMARY + target + CC.SECONDARY + " from your friends list.");
    }

    public Boolean hasSentARequest(Player requester, Player target) {
        return this.fetchRequest(requester, target) != null;
    }

    public FriendRequest fetchRequest(Player requester, Player target) {
        return this.requestMap.keySet().stream()
                .filter(request -> request.getTarget().toString().equals(target.getUniqueId().toString()) && request.getSender().toString().equals(requester.getUniqueId().toString()))
                .findFirst().orElse(null);
    }
}
