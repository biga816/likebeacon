package dev.biga.likebeacon.service.notification;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import dev.biga.likebeacon.service.settings.PlayerSettingsService;
import net.kyori.adventure.audience.Audience;

/**
 * Builds audiences for server-wide announcements. Core announcements, such as
 * new direct Likes, reach every online player because they are what others
 * react to. Supplementary announcements, such as milestones, skip players who
 * turned them off with {@code /like notify off}. The console receives both.
 * Must be called on the server main thread.
 */
public final class BroadcastAudience {

    private final PlayerSettingsService settingsService;

    public BroadcastAudience(PlayerSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /** Returns every online player and the console, except the given players. */
    public Audience everyoneExcept(UUID... excludedUuids) {
        return audience(onlinePlayersExcept(excludedUuids));
    }

    /**
     * Returns online players who receive supplementary announcements, and the
     * console, except the given players.
     */
    public Audience optedInExcept(UUID... excludedUuids) {
        return audience(onlinePlayersExcept(excludedUuids)
                .filter(player -> settingsService.isBroadcastEnabled(player.getUniqueId())));
    }

    private static Stream<? extends Player> onlinePlayersExcept(UUID... excludedUuids) {
        Set<UUID> excluded = Set.copyOf(Arrays.asList(excludedUuids));
        return Bukkit.getOnlinePlayers().stream()
                .filter(player -> !excluded.contains(player.getUniqueId()));
    }

    private static Audience audience(Stream<? extends Player> players) {
        return Audience.audience(
                Stream.concat(players, Stream.of(Bukkit.getConsoleSender())).toList());
    }
}
