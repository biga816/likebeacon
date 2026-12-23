package dev.biga.likebeacon.model;

import java.util.UUID;

/** Immutable chat message waiting for its first reaction. */
public record PendingChat(
                String itemId,
                String displayCode,
                UUID authorUuid,
                String authorName,
                String bodyText,
                String world,
                Integer x,
                Integer y,
                Integer z,
                long createdAt) {

    /** Assign the eventual feed item's identity before exposing a clickable heart. */
    public PendingChat(String displayCode, UUID authorUuid, String authorName, String bodyText,
                    String world, Integer x, Integer y, Integer z, long createdAt) {
        this(UUID.randomUUID().toString(), displayCode, authorUuid, authorName, bodyText,
                        world, x, y, z, createdAt);
    }
}
