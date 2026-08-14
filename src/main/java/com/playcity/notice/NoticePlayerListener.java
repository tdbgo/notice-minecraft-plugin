package com.playcity.notice;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class NoticePlayerListener implements Listener {
    private final NoticePlugin plugin;

    public NoticePlayerListener(NoticePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.executeGlobal(plugin::startIfNeeded);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.executeGlobalLater(() -> {
            if (plugin.getServer().getOnlinePlayers().isEmpty()) {
                plugin.stopBroadcastTask();
            }
        }, 1L);
    }
}
