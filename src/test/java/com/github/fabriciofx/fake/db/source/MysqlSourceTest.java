/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.server.ContainerizedMysql;
import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.MysqlUrl;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsNot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for {@link MysqlSource}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
@Timeout(value = 5L, unit = TimeUnit.MINUTES)
final class MysqlSourceTest {

    @Test
    void connectsToDatabaseAtHostAndPort() {
        try (
            MySQLContainer container = new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ).withDatabaseName("wz_stock")
        ) {
            container.start();
            new Assertion<>(
                "MysqlSource cannot connect to the database at the given host and port",
                new Rows(
                    new MysqlSource(
                        container.getHost(),
                        container.getMappedPort(3306),
                        "wz_stock",
                        container.getUsername(),
                        container.getPassword()
                    ),
                    "SELECT DATABASE()"
                ),
                new IsText("wz_stock")
            ).affirm();
        }
    }

    @Test
    void keepsParametersOfGivenUrl() {
        try (
            MySQLContainer container = new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ).withUrlParam("sessionVariables", "wait_timeout=4327")
        ) {
            container.start();
            new Assertion<>(
                "MysqlSource cannot keep the parameters of the given URL",
                new Rows(
                    new MysqlSource(
                        new MysqlUrl(
                            new TextOf(container.getJdbcUrl())
                        ),
                        container.getUsername(),
                        container.getPassword()
                    ),
                    "SELECT @@SESSION.wait_timeout"
                ),
                new IsText("4327")
            ).affirm();
        }
    }

    @Test
    void connectsWithoutSsl() throws Exception {
        try (Server<Source> server = new ContainerizedMysql()) {
            server.start();
            new Assertion<>(
                "MysqlSource encrypted the connection with SSL",
                new Rows(
                    server.resource(),
                    "SHOW SESSION STATUS LIKE 'Ssl_cipher'"
                ),
                new IsText("Ssl_cipher:")
            ).affirm();
        }
    }

    @Test
    void connectsWithSslWhenGivenUrlEnablesIt() {
        try (
            MySQLContainer container = new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ).withUrlParam("useSSL", "true")
        ) {
            container.start();
            new Assertion<>(
                "MysqlSource ignored the SSL enabled by the given URL",
                new Rows(
                    new MysqlSource(
                        new MysqlUrl(
                            new TextOf(container.getJdbcUrl())
                        ),
                        container.getUsername(),
                        container.getPassword()
                    ),
                    "SHOW SESSION STATUS LIKE 'Ssl_cipher'"
                ),
                new IsNot<>(new IsText("Ssl_cipher:"))
            ).affirm();
        }
    }

    @Test
    void refusesUnknownCredentials() throws Exception {
        try (Server<Source> server = new ContainerizedMysql()) {
            server.start();
            final Source source = server.resource();
            new Assertion<>(
                "MysqlSource accepted a connection with unknown credentials",
                () -> source.getConnection("joão", "s3nh@-errada"),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void usesLocalhostAndStandardPortByDefault() {
        new Assertion<>(
            "MysqlSource cannot use localhost and the standard port by default",
            new MysqlSource("xp_library", "caio", "b6Rn").url(),
            new IsText("jdbc:mysql://localhost:3306/xp_library?useSSL=false&serverTimezone=UTC")
        ).affirm();
    }
}
