package dev.biga.likebeacon.service.settings;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * In-memory broadcast preferences for online players. Players are opted in
 * unless they appear in the disabled set, so a player whose settings are still
 * loading receives announcements.
 *
 * <p>
 * Each player has a revision that advances whenever the player changes the
 * setting or leaves. A database read records the revision when it starts and
 * is applied only if the revision is unchanged, so a stale result never
 * overwrites a newer change or leaks into a later session. Revisions are kept
 * after a player leaves; removing them would restart the count and let a read
 * from an earlier session match again. Must only be used from the server main
 * thread.
 * </p>
 */
final class BroadcastPreferenceCache {

    private final Set<UUID> disabled = new HashSet<>();
    private final Map<UUID, Long> revisions = new HashMap<>();

    boolean isEnabled(UUID playerUuid) {
        return !disabled.contains(playerUuid);
    }

    /** Returns the revision to pass to {@link #applyStored} when a read starts. */
    long revision(UUID playerUuid) {
        return revisions.getOrDefault(playerUuid, 0L);
    }

    /**
     * Applies a value read from the database if nothing changed since the read
     * started.
     *
     * @return whether the value was applied
     */
    boolean applyStored(UUID playerUuid, long expectedRevision, boolean enabled) {
        if (revision(playerUuid) != expectedRevision)
            return false;
        put(playerUuid, enabled);
        return true;
    }

    /** Applies a value chosen by the player. */
    void set(UUID playerUuid, boolean enabled) {
        advance(playerUuid);
        put(playerUuid, enabled);
    }

    /** Forgets the player's value and invalidates reads started before leaving. */
    void remove(UUID playerUuid) {
        advance(playerUuid);
        disabled.remove(playerUuid);
    }

    private void advance(UUID playerUuid) {
        revisions.merge(playerUuid, 1L, Long::sum);
    }

    private void put(UUID playerUuid, boolean enabled) {
        if (enabled) {
            disabled.remove(playerUuid);
        } else {
            disabled.add(playerUuid);
        }
    }
}
