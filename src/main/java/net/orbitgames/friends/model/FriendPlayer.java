package net.orbitgames.friends.model;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import net.orbitgames.friends.FriendsSpigotPlugin;
import net.orbitgames.friends.factory.GsonFactory;
import lombok.Getter;
import lombok.Setter;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author GrowlyX
 * @since 6/22/2021
 */

@Getter
@Setter
public class FriendPlayer {

    private final UUID uuid;
    private final String name;

    private boolean acceptingRequests = true;

    private FriendController friendController = new FriendController();

    public FriendPlayer(UUID player, String name) {
        this.uuid = player;
        this.name = name;

        this.loadPlayerData();
    }

    public void savePlayerData(boolean remove) {
        CompletableFuture.runAsync(() -> FriendsSpigotPlugin.getInstance().getMongoHandler().getPlayerCollection().replaceOne(Filters.eq("_id", this.uuid), this.getDocument(), new ReplaceOptions().upsert(true)));

        if (remove) {
            FriendsSpigotPlugin.getInstance().getPlayerHandler().remove(this.uuid);
        }
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(this.uuid);
    }

    public Document getDocument() {
        final Document document = new Document("_id", this.uuid);

        document.put("uuid", this.uuid.toString());
        document.put("name", this.name);

        document.put("friends", GsonFactory.getCompactGson().toJson(this.friendController));
        document.put("acceptingRequests", acceptingRequests);

        return document;
    }

    private void loadPlayerData() {
        CompletableFuture.supplyAsync(() -> FriendsSpigotPlugin.getInstance().getMongoHandler().getPlayerCollection().find(Filters.eq("_id", this.uuid)).first())
                .thenAccept(document -> {
                    if (document == null) {
                        FriendsSpigotPlugin.getInstance().getServer().getScheduler()
                                .runTaskLaterAsynchronously(FriendsSpigotPlugin.getInstance(), () -> this.savePlayerData(false), 20L);
                        return;
                    }

                    this.friendController = GsonFactory.getCompactGson().fromJson(document.getString("friends"), FriendController.class);
                    this.acceptingRequests = document.getBoolean("acceptingRequests");
                });
    }
}
