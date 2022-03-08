package net.orbitgames.friends;

import lombok.experimental.UtilityClass;
import org.bukkit.ChatColor;

import java.util.concurrent.TimeUnit;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

@UtilityClass
public class FriendsSpigotConstants {

    public static final Long SIXTY_SECONDS = TimeUnit.MINUTES.toSeconds(1L);

    public static final String FRIEND_PREFIX = ChatColor.GOLD + ChatColor.BOLD.toString() + "Friends " + ChatColor.GRAY + ChatColor.BOLD + "»" + " " + ChatColor.YELLOW;

}
