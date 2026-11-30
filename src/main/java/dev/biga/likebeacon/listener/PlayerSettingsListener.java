package dev.biga.likebeacon.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import dev.biga.likebeacon.service.settings.PlayerSettingsService;

/** Keeps per-player settings cached only while the player is online. */
public final class PlayerSettingsListener implements Listener {

    private final PlayerSettingsService settingsService;

    public PlayerSettingsListener(PlayerSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        settingsService.load(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        settingsService.unload(event.getPlayer().getUniqueId());
    }
}
