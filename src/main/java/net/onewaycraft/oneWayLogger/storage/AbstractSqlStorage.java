package net.onewaycraft.oneWayLogger.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class AbstractSqlStorage implements LogStorage {

    private static final Logger LOGGER = Logger.getLogger("OneWayLogger");

    protected HikariDataSource dataSource;

    protected abstract HikariConfig createHikariConfig();

    protected abstract String getCreateTableSql();

    @Override
    public void initialize() throws Exception {
        HikariConfig config = createHikariConfig();
        dataSource = new HikariDataSource(config);

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(getCreateTableSql());
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_logs_type_player_time ON logs (log_type, player_uuid, timestamp)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_logs_type_time ON logs (log_type, timestamp)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_logs_player_time ON logs (player_uuid, timestamp)");
        }
    }

    @Override
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    @Override
    public void insertBatch(List<LogEntry> entries) {
        if (entries.isEmpty()) return;

        String sql = "INSERT INTO logs (log_type, timestamp, player_uuid, player_name, world, x, y, z, extra_data) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (LogEntry entry : entries) {
                ps.setString(1, entry.logType().getKey());
                ps.setLong(2, entry.timestamp());
                ps.setString(3, entry.playerUuid());
                ps.setString(4, entry.playerName());
                ps.setString(5, entry.world());
                setNullableInt(ps, 6, entry.x());
                setNullableInt(ps, 7, entry.y());
                setNullableInt(ps, 8, entry.z());
                ps.setString(9, entry.extraData());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to insert log batch", e);
        }
    }

    @Override
    public CompletableFuture<List<LogEntry>> search(LogType type, String playerUuid,
                                                    Long fromTimestamp, Long toTimestamp,
                                                    int page, int pageSize) {
        return CompletableFuture.supplyAsync(() -> {
            StringBuilder sql = new StringBuilder("SELECT * FROM logs WHERE 1=1");
            List<Object> params = new ArrayList<>();

            appendFilters(sql, params, type, playerUuid, fromTimestamp, toTimestamp);
            sql.append(" ORDER BY timestamp DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((page - 1) * pageSize);

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                setParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    return mapResults(rs);
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Failed to search logs", e);
                return List.of();
            }
        });
    }

    @Override
    public CompletableFuture<Integer> searchCount(LogType type, String playerUuid,
                                                  Long fromTimestamp, Long toTimestamp) {
        return CompletableFuture.supplyAsync(() -> {
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM logs WHERE 1=1");
            List<Object> params = new ArrayList<>();

            appendFilters(sql, params, type, playerUuid, fromTimestamp, toTimestamp);

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                setParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Failed to count logs", e);
                return 0;
            }
        });
    }

    @Override
    public CompletableFuture<Map<LogType, Long>> getStats(String playerUuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = playerUuid != null
                    ? "SELECT log_type, COUNT(*) as cnt FROM logs WHERE player_uuid = ? GROUP BY log_type"
                    : "SELECT log_type, COUNT(*) as cnt FROM logs GROUP BY log_type";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                if (playerUuid != null) {
                    ps.setString(1, playerUuid);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    Map<LogType, Long> stats = new LinkedHashMap<>();
                    while (rs.next()) {
                        LogType logType = LogType.fromKey(rs.getString("log_type"));
                        if (logType != null) {
                            stats.put(logType, rs.getLong("cnt"));
                        }
                    }
                    return stats;
                }
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Failed to get stats", e);
                return Map.of();
            }
        });
    }

    @Override
    public CompletableFuture<Integer> purge(LogType type, long olderThanTimestamp) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "DELETE FROM logs WHERE log_type = ? AND timestamp < ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, type.getKey());
                ps.setLong(2, olderThanTimestamp);
                return ps.executeUpdate();
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Failed to purge logs", e);
                return 0;
            }
        });
    }

    private void appendFilters(StringBuilder sql, List<Object> params,
                               LogType type, String playerUuid,
                               Long fromTimestamp, Long toTimestamp) {
        if (type != null) {
            sql.append(" AND log_type = ?");
            params.add(type.getKey());
        }
        if (playerUuid != null) {
            sql.append(" AND player_uuid = ?");
            params.add(playerUuid);
        }
        if (fromTimestamp != null) {
            sql.append(" AND timestamp >= ?");
            params.add(fromTimestamp);
        }
        if (toTimestamp != null) {
            sql.append(" AND timestamp <= ?");
            params.add(toTimestamp);
        }
    }

    private void setParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            if (param instanceof String s) {
                ps.setString(i + 1, s);
            } else if (param instanceof Long l) {
                ps.setLong(i + 1, l);
            } else if (param instanceof Integer n) {
                ps.setInt(i + 1, n);
            }
        }
    }

    private List<LogEntry> mapResults(ResultSet rs) throws SQLException {
        List<LogEntry> results = new ArrayList<>();
        while (rs.next()) {
            LogType logType = LogType.fromKey(rs.getString("log_type"));
            if (logType == null) continue;

            Integer x = rs.getObject("x") != null ? rs.getInt("x") : null;
            Integer y = rs.getObject("y") != null ? rs.getInt("y") : null;
            Integer z = rs.getObject("z") != null ? rs.getInt("z") : null;

            results.add(new LogEntry(
                    rs.getLong("id"),
                    logType,
                    rs.getLong("timestamp"),
                    rs.getString("player_uuid"),
                    rs.getString("player_name"),
                    rs.getString("world"),
                    x, y, z,
                    rs.getString("extra_data")
            ));
        }
        return results;
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value != null) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }
}
