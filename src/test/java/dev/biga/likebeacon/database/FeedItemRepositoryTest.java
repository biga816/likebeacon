package dev.biga.likebeacon.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.biga.likebeacon.model.FeedItem;

class FeedItemRepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private FeedItemRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        databaseManager = new DatabaseManager(tempDir.toFile());
        databaseManager.initialize();
        repository = new FeedItemRepository(databaseManager);
    }

    @AfterEach
    void tearDown() {
        databaseManager.close();
    }

    @Test
    void queriesRecentItemsByRecipientOrInitiator() throws Exception {
        UUID recipient = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID otherRecipient = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID initiator = UUID.fromString("00000000-0000-0000-0000-000000000003");
        databaseManager.executeInTransaction(connection -> {
            repository.save(connection, FeedItem.direct(
                    "direct-new", "test", "AAAA", 3L, recipient, initiator,
                    "new", null, null, null, null));
            repository.save(connection, FeedItem.chat(
                    "chat", "test", "BBBB", 2L, recipient,
                    "chat", null, null, null, null));
            repository.save(connection, FeedItem.direct(
                    "direct-old", "test", "CCCC", 1L, otherRecipient, initiator,
                    "old", null, null, null, null));
            repository.save(connection, FeedItem.chat(
                    "other-server", "other", "DDDD", 4L, recipient,
                    "other", null, null, null, null));
        });

        List<String> received = repository.getRecentItemsReceivedBy("test", recipient, 10).stream()
                .map(FeedItem::itemId)
                .toList();
        List<String> initiated = repository.getRecentItemsInitiatedBy("test", initiator, 10).stream()
                .map(FeedItem::itemId)
                .toList();

        assertEquals(List.of("direct-new", "chat"), received);
        assertEquals(List.of("direct-new", "direct-old"), initiated);
    }

    @Test
    void manualCodesExpireAfterOneHundredItemsButExactIdentityStillResolves() throws Exception {
        UUID author = UUID.randomUUID();
        databaseManager.executeInTransaction(connection -> {
            repository.save(connection, FeedItem.chat("old", "test", "OLD1", 1L,
                    author, "old", null, null, null, null));
            for (int i = 0; i < FeedItemRepository.DISPLAY_CODE_WINDOW - 1; i++) {
                repository.save(connection, FeedItem.chat("new-" + i, "test", "N" + i, i + 2L,
                        author, "new", null, null, null, null));
            }
            // A different server's activity must not age out this server's codes.
            repository.save(connection, FeedItem.chat("other", "other", "OLD1", 999L,
                    author, "other", null, null, null, null));
        });
        assertEquals("old", repository.findLatestByDisplayCode("test", "OLD1").orElseThrow().itemId());

        databaseManager.executeInTransaction(connection -> repository.save(connection,
                FeedItem.chat("one-more", "test", "LAST", 1000L,
                        author, "last", null, null, null, null)));

        assertTrue(repository.findLatestByDisplayCode("test", "OLD1").isEmpty());
        assertEquals("old", repository.findById("test", "old").orElseThrow().itemId());
        assertTrue(repository.findById("other", "old").isEmpty());
        assertTrue(repository.findById("test", "missing").isEmpty());
    }

    @Test
    void reusedCodeCannotRedirectAnIdentityBoundHeart() throws Exception {
        UUID author = UUID.randomUUID();
        databaseManager.executeInTransaction(connection -> {
            repository.save(connection, FeedItem.chat("original", "test", "SAME", 1L,
                    author, "original", null, null, null, null));
            repository.save(connection, FeedItem.chat("replacement", "test", "SAME", 2L,
                    author, "replacement", null, null, null, null));
        });

        assertEquals("replacement", repository.findLatestByDisplayCode("test", "SAME").orElseThrow().itemId());
        assertEquals("original", repository.findById("test", "original").orElseThrow().itemId());
    }

    @Test
    void allocationAndLookupUseTheSameWindowWhenTimestampsTie() throws Exception {
        UUID author = UUID.randomUUID();
        databaseManager.executeInTransaction(connection -> {
            for (int i = 0; i <= FeedItemRepository.DISPLAY_CODE_WINDOW; i++) {
                repository.save(connection, FeedItem.chat(String.format("item-%03d", i), "test", "C" + i, 1L,
                        author, "tie", null, null, null, null));
            }
            assertTrue(!repository.existsInRecentByDisplayCode(
                    connection, "test", "C0", FeedItemRepository.DISPLAY_CODE_WINDOW));
            assertTrue(repository.existsInRecentByDisplayCode(
                    connection, "test", "C1", FeedItemRepository.DISPLAY_CODE_WINDOW));
        });
        assertTrue(repository.findLatestByDisplayCode("test", "C0").isEmpty());
        assertEquals("item-001", repository.findLatestByDisplayCode("test", "C1").orElseThrow().itemId());
    }
}
