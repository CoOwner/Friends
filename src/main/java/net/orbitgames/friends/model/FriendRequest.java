package net.orbitgames.friends.model;

import net.orbitgames.friends.FriendsSpigotConstants;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

@Getter
@RequiredArgsConstructor
public class FriendRequest {

    private final UUID sender;
    private final String senderUsername;
    private final String senderRawName;

    private final UUID target;
    private final String targetUsername;
    private final String targetRawName;

    private final long additionDate;

    public boolean isExpired() {
        return this.additionDate + FriendsSpigotConstants.SIXTY_SECONDS <= System.currentTimeMillis();
    }
}
