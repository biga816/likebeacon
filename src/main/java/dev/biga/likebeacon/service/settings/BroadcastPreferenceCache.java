package dev.biga.likebeacon.service.settings;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * In-memory broadcast preferences for online players. Players are opted in
 * unless they appear in the disabled set, so a player whose settings are still
 * loading receives announcements. Must only be used from the server main thread.
 */
final class BroadcastPreferenceCache {

    private final Set<UUID> disabled = new HashSet<>();
    private final Set<UUID> changedSinceJoin = new HashSet<>();

    boolean isEnabled(UUID playerUuid) {
        return !disabled.contains(playerUuid);
    }

    /**
     * Applies a value loaded from the database, unless the player already changed
     * the setting while it was loading.
     */
    void applyLoaded(UUID playerUuid, boolean enabled) {
        if (!changedSinceJoin.contains(playerUuid))
            put(playerUuid, enabled);
    }

    /** Applies a value chosen by the player. */
    void set(UUID playerUuid, boolean enabled) {
        changedSinceJoin.add(playerUuid);
        put(playerUuid, enabled);
    }

    void remove(UUID playerUuid) {
        disabled.remove(playerUuid);
        changedSinceJoin.remove(playerUuid);
    }

    private void put(UUID playerUuid, boolean enabled) {
        if (enabled) {
            disabled.remove(playerUuid);
        } else {
            disabled.add(playerUuid);
        }
    }
}
