package dev.biga.likebeacon.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Repository for the {@code player_settings} table. Players without a row use
 * the defaults.
 */
public class PlayerSettingsRepository {

    /**
     * Returns whether the player receives server-wide announcements.
     *
     * @param conn the read connection
     * @return the stored value, or {@code true} when the player has no row
     * @throws SQLException if a database error occurs
     */
    public boolean isBroadcastEnabled(Connection conn, String serverId, UUID playerUuid) throws SQLException {
        String sql = """
                SELECT broadcast_enabled FROM player_settings
                WHERE server_id = ? AND player_uuid = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serverId);
            ps.setString(2, playerUuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return !rs.next() || rs.getBoolean(1);
            }
        }
    }

    /**
     * Stores whether the player receives server-wide announcements.
     *
     * @param conn the connection in the active write transaction
     * @throws SQLException if a database error occurs
     */
    public void setBroadcastEnabled(Connection conn, String serverId, UUID playerUuid, boolean enabled,
            long updatedAt) throws SQLException {
        String sql = """
                INSERT INTO player_settings (server_id, player_uuid, broadcast_enabled, updated_at)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(server_id, player_uuid) DO UPDATE SET
                    broadcast_enabled = excluded.broadcast_enabled,
                    updated_at        = excluded.updated_at
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serverId);
            ps.setString(2, playerUuid.toString());
            ps.setBoolean(3, enabled);
            ps.setLong(4, updatedAt);
            ps.executeUpdate();
        }
    }
}
