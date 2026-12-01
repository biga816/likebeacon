package dev.biga.likebeacon.service.settings;

import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import dev.biga.likebeacon.database.DatabaseManager;
import dev.biga.likebeacon.database.DatabaseReadExecutor;
import dev.biga.likebeacon.database.DatabaseWriteExecutor;
import dev.biga.likebeacon.database.PlayerSettingsRepository;
import dev.biga.likebeacon.service.support.AsyncFailures;
import dev.biga.likebeacon.util.MessageFactory;

/**
 * Loads, caches, and saves per-player settings. All methods must be called on
 * the server main thread.
 */
public final class PlayerSettingsService {

    private static final Logger log = Logger.getLogger(PlayerSettingsService.class.getName());

    private final PlayerSettingsRepository repository;
    private final DatabaseManager databaseManager;
    private final DatabaseReadExecutor readExecutor;
    private final DatabaseWriteExecutor writeExecutor;
    private final MessageFactory messageFactory;
    private final Plugin plugin;
    private final String serverId;
    private final BroadcastPreferenceCache broadcastPreferences = new BroadcastPreferenceCache();

    public PlayerSettingsService(PlayerSettingsRepository repository, DatabaseManager databaseManager,
            DatabaseReadExecutor readExecutor, DatabaseWriteExecutor writeExecutor,
            MessageFactory messageFactory, Plugin plugin, String serverId) {
        this.repository = repository;
        this.databaseManager = databaseManager;
        this.readExecutor = readExecutor;
        this.writeExecutor = writeExecutor;
        this.messageFactory = messageFactory;
        this.plugin = plugin;
        this.serverId = serverId;
    }

    /** Loads a player's settings into the cache. Until it finishes, defaults apply. */
    public void load(UUID playerUuid) {
        readExecutor.submit(connection -> repository.isBroadcastEnabled(connection, serverId, playerUuid))
                .whenComplete((enabled, failure) -> runOnMainThread(() -> {
                    if (failure != null) {
                        log.log(Level.WARNING, "Failed to load settings for " + playerUuid
                                + "; using defaults", AsyncFailures.unwrap(failure));
                        return;
                    }
                    if (Bukkit.getPlayer(playerUuid) != null)
                        broadcastPreferences.applyLoaded(playerUuid, enabled);
                }));
    }

    public void unload(UUID playerUuid) {
        broadcastPreferences.remove(playerUuid);
    }

    /**
     * Whether the player receives supplementary announcements, such as Like
     * milestones. Direct Like announcements are always delivered.
     */
    public boolean isBroadcastEnabled(UUID playerUuid) {
        return broadcastPreferences.isEnabled(playerUuid);
    }

    /**
     * Changes whether the player receives supplementary announcements. The new
     * value applies immediately and is restored if saving fails.
     */
    public void setBroadcastEnabled(Player player, boolean enabled) {
        UUID playerUuid = player.getUniqueId();
        boolean previous = broadcastPreferences.isEnabled(playerUuid);
        broadcastPreferences.set(playerUuid, enabled);
        player.sendMessage(messageFactory.success(
                enabled ? "likebeacon.notify.enabled" : "likebeacon.notify.disabled"));

        long now = System.currentTimeMillis();
        writeExecutor.submit(() -> databaseManager.executeInTransaction(connection -> repository
                .setBroadcastEnabled(connection, serverId, playerUuid, enabled, now)))
                .whenComplete((ignored, failure) -> {
                    if (failure == null)
                        return;
                    runOnMainThread(() -> {
                        log.log(Level.SEVERE, "Failed to save settings for " + playerUuid,
                                AsyncFailures.unwrap(failure));
                        Player online = Bukkit.getPlayer(playerUuid);
                        if (online == null)
                            return;
                        broadcastPreferences.set(playerUuid, previous);
                        online.sendMessage(messageFactory.error("likebeacon.error.internal"));
                    });
                });
    }

    private void runOnMainThread(Runnable task) {
        plugin.getServer().getScheduler().runTask(plugin, task);
    }
}
