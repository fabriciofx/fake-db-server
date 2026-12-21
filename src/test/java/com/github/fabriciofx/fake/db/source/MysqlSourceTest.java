/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.server.containerized.MysqlServer;
import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.MysqlUrl;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;
import org.cactoos.text.Joined;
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
                "MysqlSource cannot reach the database at the host and port",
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
        try (Server<Source> server = new MysqlServer()) {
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
        try (Server<Source> server = new MysqlServer()) {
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
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://localhost:3306/xp_library?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void usesDatabaseGivenAsText() {
        new Assertion<>(
            "MysqlSource cannot use a database given as text",
            new MysqlSource(new TextOf("jq_harbor"), "nara", "w8Lp").url(),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://localhost:3306/jq_harbor?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void buildsUrlFromHostPortAndDatabaseText() {
        new Assertion<>(
            "MysqlSource cannot build a URL from host, port and database text",
            new MysqlSource(
                "vm5",
                4417,
                new TextOf("ox_depot"),
                "rui",
                "t2Hc"
            ).url(),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm5:4417/ox_depot?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void connectsWithCredentialsGivenAsText() {
        try (
            MySQLContainer container = new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ).withDatabaseName("tf_market")
        ) {
            container.start();
            new Assertion<>(
                "MysqlSource cannot connect with credentials given as text",
                new Rows(
                    new MysqlSource(
                        new MysqlUrl(new TextOf(container.getJdbcUrl())),
                        new TextOf(container.getUsername()),
                        new TextOf(container.getPassword())
                    ),
                    "SELECT DATABASE()"
                ),
                new IsText("tf_market")
            ).affirm();
        }
    }

    @Test
    void usesLocalhostAndStandardPortForArgumentsGivenAsText() {
        new Assertion<>(
            "MysqlSource cannot default host and port for text arguments",
            new MysqlSource(
                new TextOf("pk_orchard"),
                new TextOf("davi"),
                new TextOf("h5Gm")
            ).url(),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://localhost:3306/pk_orchard?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void usesStandardPortForHostGivenAsText() {
        new Assertion<>(
            "MysqlSource cannot use the standard port for a host given as text",
            new MysqlSource(
                new TextOf("vm4"),
                new TextOf("lw_bakery"),
                new TextOf("ines"),
                new TextOf("r7Qc")
            ).url(),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm4:3306/lw_bakery?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void buildsUrlFromHostAndPortGivenWithText() {
        new Assertion<>(
            "MysqlSource cannot build a URL from a host text and a port",
            new MysqlSource(
                new TextOf("vm2"),
                5179,
                new TextOf("ce_forge"),
                new TextOf("theo"),
                new TextOf("m1Vz")
            ).url(),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm2:5179/ce_forge?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }
}
