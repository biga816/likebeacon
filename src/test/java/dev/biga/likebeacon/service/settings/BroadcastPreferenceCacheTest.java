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
    void appliesLoadedValue() {
        cache.applyLoaded(PLAYER, false);

        assertFalse(cache.isEnabled(PLAYER));
    }

    @Test
    void loadedValueDoesNotOverwriteChangeMadeWhileLoading() {
        cache.set(PLAYER, false);
        cache.applyLoaded(PLAYER, true);

        assertFalse(cache.isEnabled(PLAYER));
    }

    @Test
    void removeRestoresDefaultAndAllowsNextLoad() {
        cache.set(PLAYER, false);
        cache.remove(PLAYER);

        assertTrue(cache.isEnabled(PLAYER));
        cache.applyLoaded(PLAYER, false);
        assertFalse(cache.isEnabled(PLAYER));
    }
}
