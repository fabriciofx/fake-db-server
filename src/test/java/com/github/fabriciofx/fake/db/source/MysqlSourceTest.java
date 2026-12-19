/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.server.ContainerizedMysql;
import com.github.fabriciofx.fake.db.text.Rows;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for {@link MysqlSource}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
@Timeout(value = 5L, unit = TimeUnit.MINUTES)
final class MysqlSourceTest {

    @Test
    void connectsToDatabaseAtHostAndPort() throws Exception {
        try (
            MySQLContainer container = new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ).withDatabaseName("wz_stock")
        ) {
            container.start();
            Assertions.assertEquals(
                "wz_stock",
                new Rows(
                    new MysqlSource(
                        container.getHost(),
                        container.getMappedPort(3306),
                        "wz_stock",
                        container.getUsername(),
                        container.getPassword()
                    ),
                    "SELECT DATABASE()"
                ).asString(),
                "MysqlSource cannot connect to the database at the given host and port"
            );
        }
    }

    @Test
    void connectsWithoutSsl() throws Exception {
        try (Server<DataSource> server = new ContainerizedMysql()) {
            server.start();
            Assertions.assertEquals(
                "Ssl_cipher:",
                new Rows(
                    server.resource(),
                    "SHOW SESSION STATUS LIKE 'Ssl_cipher'"
                ).asString(),
                "MysqlSource encrypted the connection with SSL"
            );
        }
    }

    @Test
    void refusesUnknownCredentials() throws Exception {
        try (Server<DataSource> server = new ContainerizedMysql()) {
            server.start();
            final DataSource source = server.resource();
            Assertions.assertThrows(
                SQLException.class,
                () -> source.getConnection("joão", "s3nh@-errada").close(),
                "MysqlSource accepted a connection with unknown credentials"
            );
        }
    }
}
