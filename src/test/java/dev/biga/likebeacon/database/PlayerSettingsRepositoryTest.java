package dev.biga.likebeacon.database;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayerSettingsRepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private final PlayerSettingsRepository repository = new PlayerSettingsRepository();

    @BeforeEach
    void setUp() throws Exception {
        databaseManager = new DatabaseManager(tempDir.toFile());
        databaseManager.initialize();
    }

    @AfterEach
    void tearDown() {
        databaseManager.close();
    }

    @Test
    void broadcastIsEnabledForPlayerWithoutRow() throws Exception {
        assertTrue(repository.isBroadcastEnabled(databaseManager.getReadConnection(), "test", UUID.randomUUID()));
    }

    @Test
    void storesAndOverwritesBroadcastSetting() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        set("test", playerUuid, false, 1L);
        assertFalse(repository.isBroadcastEnabled(databaseManager.getReadConnection(), "test", playerUuid));

        set("test", playerUuid, true, 2L);
        assertTrue(repository.isBroadcastEnabled(databaseManager.getReadConnection(), "test", playerUuid));
    }

    @Test
    void settingsAreScopedByServer() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        set("other", playerUuid, false, 1L);

        assertTrue(repository.isBroadcastEnabled(databaseManager.getReadConnection(), "test", playerUuid));
    }

    private void set(String serverId, UUID playerUuid, boolean enabled, long updatedAt) throws Exception {
        databaseManager.executeInTransaction(connection -> repository.setBroadcastEnabled(
                connection, serverId, playerUuid, enabled, updatedAt));
    }
}
