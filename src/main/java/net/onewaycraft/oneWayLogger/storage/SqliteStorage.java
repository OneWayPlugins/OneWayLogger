package net.onewaycraft.oneWayLogger.storage;

import com.zaxxer.hikari.HikariConfig;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SqliteStorage extends AbstractSqlStorage {

    private final File dbFile;

    public SqliteStorage(File dbFile) {
        this.dbFile = dbFile;
    }

    @Override
    protected HikariConfig createHikariConfig() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setMaximumPoolSize(1);
        config.setPoolName("OneWayLogger-SQLite");
        return config;
    }

    @Override
    protected String getCreateTableSql() {
        return """
                CREATE TABLE IF NOT EXISTS logs (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    log_type    VARCHAR(32)  NOT NULL,
                    timestamp   BIGINT       NOT NULL,
                    player_uuid CHAR(36)     NOT NULL,
                    player_name VARCHAR(16)  NOT NULL,
                    world       VARCHAR(64),
                    x           INTEGER,
                    y           INTEGER,
                    z           INTEGER,
                    extra_data  TEXT
                )""";
    }

    @Override
    public void initialize() throws Exception {
        super.initialize();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA synchronous=NORMAL");
        }
    }
}
