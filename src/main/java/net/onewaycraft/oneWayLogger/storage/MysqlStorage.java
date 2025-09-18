package net.onewaycraft.oneWayLogger.storage;

import com.zaxxer.hikari.HikariConfig;
import net.onewaycraft.oneWayLogger.config.StorageConfig;

public class MysqlStorage extends AbstractSqlStorage {

    private final StorageConfig config;

    public MysqlStorage(StorageConfig config) {
        this.config = config;
    }

    @Override
    protected HikariConfig createHikariConfig() {
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl("jdbc:mysql://" + config.mysqlHost() + ":" + config.mysqlPort() + "/" + config.mysqlDatabase()
                + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8mb4");
        hc.setUsername(config.mysqlUsername());
        hc.setPassword(config.mysqlPassword());
        hc.setMaximumPoolSize(config.maxPoolSize());
        hc.setMinimumIdle(config.minIdle());
        hc.setConnectionTimeout(config.connectionTimeout());
        hc.setIdleTimeout(config.idleTimeout());
        hc.setMaxLifetime(config.maxLifetime());
        hc.setPoolName("OneWayLogger-MySQL");
        return hc;
    }

    @Override
    protected String getCreateTableSql() {
        return """
                CREATE TABLE IF NOT EXISTS logs (
                    id          BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                    log_type    VARCHAR(32)  NOT NULL,
                    timestamp   BIGINT       NOT NULL,
                    player_uuid CHAR(36)     NOT NULL,
                    player_name VARCHAR(16)  NOT NULL,
                    world       VARCHAR(64),
                    x           INTEGER,
                    y           INTEGER,
                    z           INTEGER,
                    extra_data  TEXT
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4""";
    }
}
