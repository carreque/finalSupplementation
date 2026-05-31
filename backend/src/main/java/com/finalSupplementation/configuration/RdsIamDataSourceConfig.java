package com.finalSupplementation.configuration;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.AbstractDataSource;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.rds.RdsUtilities;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

@Configuration
@Profile("prod")
public class RdsIamDataSourceConfig {

    @Value("${DB_HOST}")
    private String dbHost;

    @Value("${DB_PORT:5432}")
    private int dbPort;

    @Value("${DB_NAME}")
    private String dbName;

    @Value("${DB_USERNAME}")
    private String dbUsername;

    @Value("${aws.region:us-east-1}")
    private String region;

    @Bean
    @Primary
    public DataSource dataSource() {
        return new RefreshableIamDataSource();
    }

    private class RefreshableIamDataSource extends AbstractDataSource {

        private volatile HikariDataSource pool = buildPool();
        // Refresh 2 minutes before the 15-minute token expires
        private volatile long expiresAt = System.currentTimeMillis() + 780_000L;

        @Override
        public Connection getConnection() throws SQLException {
            return activePool().getConnection();
        }

        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            return activePool().getConnection();
        }

        private synchronized HikariDataSource activePool() {
            if (System.currentTimeMillis() >= expiresAt) {
                HikariDataSource old = pool;
                pool = buildPool();
                expiresAt = System.currentTimeMillis() + 780_000L;
                old.close();
            }
            return pool;
        }
    }

    private HikariDataSource buildPool() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(String.format("jdbc:postgresql://%s:%d/%s?sslmode=require", dbHost, dbPort, dbName));
        cfg.setUsername(dbUsername);
        cfg.setPassword(generateToken());
        cfg.setMaxLifetime(600_000);
        cfg.setConnectionTimeout(30_000);
        return new HikariDataSource(cfg);
    }

    private String generateToken() {
        RdsUtilities utils = RdsUtilities.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
        return utils.generateAuthenticationToken(b -> b
                .hostname(dbHost)
                .port(dbPort)
                .username(dbUsername));
    }
}
