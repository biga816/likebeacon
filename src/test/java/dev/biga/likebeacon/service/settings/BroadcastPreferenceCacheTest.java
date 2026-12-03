package dev.biga.likebeacon.service.settings;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class BroadcastPreferenceCacheTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final BroadcastPreferenceCache cache = new BroadcastPreferenceCache();

    @Test
    void playersAreEnabledUntilLoaded() {
        assertTrue(cache.isEnabled(PLAYER));
    }

    @Test
    void appliesStoredValueWhenNothingChanged() {
        long revision = cache.revision(PLAYER);

        assertTrue(cache.applyStored(PLAYER, revision, false));
        assertFalse(cache.isEnabled(PLAYER));
    }

    @Test
    void storedValueDoesNotOverwriteChangeMadeWhileLoading() {
        long revision = cache.revision(PLAYER);
        cache.set(PLAYER, false);

        assertFalse(cache.applyStored(PLAYER, revision, true));
        assertFalse(cache.isEnabled(PLAYER));
    }

    @Test
    void readStartedBeforeLeavingIsIgnoredInNextSession() {
        long previousSession = cache.revision(PLAYER);
        cache.remove(PLAYER);

        assertFalse(cache.applyStored(PLAYER, previousSession, false));
        assertTrue(cache.isEnabled(PLAYER));
    }

    @Test
    void readAfterRejoinIsApplied() {
        cache.set(PLAYER, false);
        cache.remove(PLAYER);
        assertTrue(cache.isEnabled(PLAYER));

        long revision = cache.revision(PLAYER);
        assertTrue(cache.applyStored(PLAYER, revision, false));
        assertFalse(cache.isEnabled(PLAYER));
    }

    @Test
    void reloadAfterFailedSaveRestoresCommittedValue() {
        // Two "off" commands: the first save fails, the second succeeds. The
        // reload started after the failure reads the committed "off".
        cache.set(PLAYER, false);
        cache.set(PLAYER, false);
        long reloadRevision = cache.revision(PLAYER);

        assertTrue(cache.applyStored(PLAYER, reloadRevision, false));
        assertFalse(cache.isEnabled(PLAYER));
    }
}
