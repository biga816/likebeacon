package dev.biga.likebeacon.service.notification;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.bukkit.Bukkit;

import dev.biga.likebeacon.service.settings.PlayerSettingsService;
import net.kyori.adventure.audience.Audience;

/**
 * Builds the audience for server-wide announcements: the console and every
 * online player who has not turned announcements off. Must be called on the
 * server main thread.
 */
public final class BroadcastAudience {

    private final PlayerSettingsService settingsService;

    public BroadcastAudience(PlayerSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /** Returns everyone who should see an announcement, except the given players. */
    public Audience except(UUID... excludedUuids) {
        Set<UUID> excluded = Set.copyOf(Arrays.asList(excludedUuids));
        return Audience.audience(
                Stream.concat(
                        Bukkit.getOnlinePlayers().stream()
                                .filter(player -> !excluded.contains(player.getUniqueId()))
                                .filter(player -> settingsService.isBroadcastEnabled(player.getUniqueId())),
                        Stream.of(Bukkit.getConsoleSender()))
                        .toList());
    }
}
