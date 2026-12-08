package com.telco.recharge.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Builds the pooled {@link DataSource} that points to the SQLite file, creating the
 * directory that holds it when the volume or the working folder is empty.
 */
@Configuration(proxyBeanMethods = false)
public class SqliteDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(SqliteDataSourceConfig.class);

    @Bean
    DataSource dataSource(TelcoDatabaseProperties properties) throws IOException {
        Path databaseFile = Path.of(properties.path()).toAbsolutePath().normalize();
        if (databaseFile.getParent() != null) {
            Files.createDirectories(databaseFile.getParent());
        }

        // Error 3 (concurrencia): WAL + busy_timeout reales via SQLiteConfig
        // (el PRAGMA en connectionInitSql no alcanzaba y CI fallaba con SQLITE_BUSY).
        SQLiteConfig sqliteConfig = new SQLiteConfig();
        sqliteConfig.setBusyTimeout(30_000);
        sqliteConfig.setJournalMode(SQLiteConfig.JournalMode.WAL);
        sqliteConfig.enforceForeignKeys(true);

        SQLiteDataSource sqliteDataSource = new SQLiteDataSource(sqliteConfig);
        sqliteDataSource.setUrl("jdbc:sqlite:" + databaseFile);

        HikariConfig config = new HikariConfig();
        config.setPoolName("telco-sqlite-pool");
        config.setDataSource(sqliteDataSource);
        // Error 3 (concurrencia): SQLite no tolera bien varios writers del pool;
        // con pool > 1 CI falla con SQLITE_BUSY. Un solo writer + updates atomicos basta.
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(1);

        log.info("Using SQLite database file {}", databaseFile);
        return new HikariDataSource(config);
    }
}
