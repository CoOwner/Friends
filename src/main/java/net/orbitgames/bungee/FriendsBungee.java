package net.orbitgames.bungee;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.orbitgames.pivotcord.Bungee;
import net.orbitgames.pivotcord.backend.redisshit.JedisBuilder;
import net.orbitgames.pivotcord.backend.redisshit.JedisManager;
import net.orbitgames.pivotcord.backend.redisshit.JedisSettings;
import net.orbitgames.pivotcord.backend.redisshit.json.JsonAppender;
import net.orbitgames.pivotcord.backend.redisshit.packet.JedisAction;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.event.ServerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author GrowlyX
 * @since 6/23/2021
 */

public class FriendsBungee extends Plugin implements Listener {

    private JedisManager jedisManager;

    @Override
    public void onEnable() {
        this.jedisManager = new JedisBuilder()
                .withChannel("friends")
                .withSettings(new JedisSettings(
                        "172.19.0.1",   "6379", false, ""
                ))
                .build();

        this.getProxy().getPluginManager().registerListener(this, this);
    }

    @EventHandler(priority = 1)
    public void onServerConnect(ServerConnectEvent event) {
        if (event.getReason().equals(ServerConnectEvent.Reason.JOIN_PROXY)) {
            this.jedisManager.publish(new JsonAppender("friend_net_connect")
                    .put("username", event.getPlayer().getName())
                    .getAsJson()
            );
        }
    }

    @EventHandler
    public void onServerConnect(ServerDisconnectEvent event) {
        ProxyServer.getInstance().getScheduler().schedule(this, () -> CompletableFuture.runAsync(() -> {
            if (ProxyServer.getInstance().getPlayer(event.getPlayer().getName()) == null) {
                this.jedisManager.publish(new JsonAppender("friend_net_leave")
                        .put("username", event.getPlayer().getName())
                        .getAsJson()
                );
            }
        }), 1L, TimeUnit.SECONDS);
    }
}
