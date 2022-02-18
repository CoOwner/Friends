package com.solexgames.friends;

import com.solexgames.friends.command.ToggleFriendInvitationsCommand;
import me.bunni.lib.acf.InvalidCommandArgument;
import me.bunni.lib.acf.PaperCommandManager;
import com.solexgames.friends.command.FriendsCommand;
import com.solexgames.friends.handler.MongoHandler;
import com.solexgames.friends.handler.RequestHandler;
import com.solexgames.friends.jedis.FriendsJedisSubscriber;
import com.solexgames.friends.listener.PlayerListener;
import com.solexgames.friends.model.FriendPlayer;
import me.bunni.libs.commons.game.PlayerCache;
import me.bunni.libs.commons.game.impl.BasicPlayerCache;
import me.bunni.libs.commons.model.CommonsPlugin;
import me.bunni.libs.commons.redis.JedisBuilder;
import me.bunni.libs.commons.redis.JedisManager;
import lombok.Getter;
import me.bunni.libs.commons.redis.JedisSettings;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

@Getter
public final class FriendsSpigotPlugin extends CommonsPlugin {

    @Getter
    private static FriendsSpigotPlugin instance;

    private MongoHandler mongoHandler;
    private RequestHandler requestHandler;
    private PlayerCache<FriendPlayer> playerHandler;

    private JedisManager jedisManager;

    @Override
    public void onEnable() {
        instance = this;

        this.mongoHandler = new MongoHandler();

        this.requestHandler = new RequestHandler();
        this.requestHandler.setupTasks();

        this.playerHandler = new BasicPlayerCache<>();

        this.jedisManager = new JedisBuilder()
                .withChannel("friends")
                .withSettings(new JedisSettings(
                        "172.19.0.1",
                        6379, false,
                        ""
                ))
                .withHandler(new FriendsJedisSubscriber())
                .build();
        this.setupCommandManager();
        this.getServer().getPluginManager().registerEvents(new PlayerListener(), this);
    }

    private void setupCommandManager() {
        final PaperCommandManager paperCommandManager = new PaperCommandManager(this);

        paperCommandManager.getCommandContexts().registerContext(FriendPlayer.class, bukkitCommandExecutionContext -> {
            final Player player = Bukkit.getPlayer(bukkitCommandExecutionContext.getFirstArg());

            if (player == null) {
                throw new InvalidCommandArgument(ChatColor.RED + "No player matching " + ChatColor.YELLOW + bukkitCommandExecutionContext.getFirstArg() + ChatColor.RED + " is online.");
            }

            final FriendPlayer friendData = this.playerHandler.getByPlayer(player);

            if (friendData == null) {
                throw new InvalidCommandArgument(ChatColor.RED + "No profile matching " + ChatColor.YELLOW + bukkitCommandExecutionContext.getFirstArg() + ChatColor.RED + " exists.");
            }

            return friendData;
        });

        paperCommandManager.enableUnstableAPI("help");
        paperCommandManager.registerCommand(new FriendsCommand());
        paperCommandManager.registerCommand(new ToggleFriendInvitationsCommand());
    }
}
