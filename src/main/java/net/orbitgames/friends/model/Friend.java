package net.orbitgames.friends.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import net.orbitgames.pivot.player.PlayerData;
import net.orbitgames.pivot.util.CC;

import java.util.Date;
import java.util.UUID;

/**
 * @author Emily
 * @since 6/22/2021
 */

@Getter
@RequiredArgsConstructor
public class Friend {

    private final UUID uuid;
    private final String username;

    private final Date additionDate;


    public boolean isOnline(Player player) {
        return player.isOnline();
    }

    public String getServer(Player player) {
        PlayerData data = PlayerData.getByName(player.getName());
        return !this.isOnline(player) ? null : data.getPlayer().getServer().getServerName();
    }


    public String getName() {
        return ChatColor.stripColor(CC.translate(this.username));
    }
}
