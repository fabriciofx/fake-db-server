/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.PgsqlUrl;
import java.util.concurrent.TimeUnit;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.StartsWith;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Tests for {@link PgsqlSource}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class PgsqlSourceTest {

    @Test
    void buildsPostgresqlUrlFromHostPortAndDatabase() throws Exception {
        new Assertion<>(
            "PgsqlSource cannot build a PostgreSQL JDBC URL",
            new TextOf(
                new PgsqlSource("dbhost7", 6543, "kq_shop", "ufrq", "p9Wx")
                    .unwrap(PGSimpleDataSource.class)
                    .getUrl()
            ),
            new StartsWith("jdbc:postgresql://dbhost7:6543/kq_shop")
        ).affirm();
    }

    @Test
    void usesLocalhostAndStandardPortByDefault() {
        new Assertion<>(
            "PgsqlSource cannot use localhost and the standard port by default",
            new PgsqlSource("rz_museum", "iara", "n4Tj").url(),
            new IsText("jdbc:postgresql://localhost:5432/rz_museum")
        ).affirm();
    }

    @Test
    void usesDatabaseGivenAsText() {
        new Assertion<>(
            "PgsqlSource cannot use a database given as text",
            new PgsqlSource(new TextOf("vh_quarry"), "otto", "k3Ds").url(),
            new IsText("jdbc:postgresql://localhost:5432/vh_quarry")
        ).affirm();
    }

    @Test
    @Timeout(value = 5L, unit = TimeUnit.MINUTES)
    void connectsWithCredentialsGivenAsText() {
        try (
            PostgreSQLContainer container = new PostgreSQLContainer("postgres:latest")
                .withDatabaseName("gx_atelier")
        ) {
            container.start();
            new Assertion<>(
                "PgsqlSource cannot connect with credentials given as text",
                new Rows(
                    new PgsqlSource(
                        new PgsqlUrl(new TextOf(container.getJdbcUrl())),
                        new TextOf(container.getUsername()),
                        new TextOf(container.getPassword())
                    ),
                    "SELECT current_database()"
                ),
                new IsText("gx_atelier")
            ).affirm();
        }
    }

    @Test
    void usesLocalhostAndStandardPortForArgumentsGivenAsText() {
        new Assertion<>(
            "PgsqlSource cannot use localhost and the standard port for arguments given as text",
            new PgsqlSource(
                new TextOf("pk_orchard"),
                new TextOf("davi"),
                new TextOf("h5Gm")
            ).url(),
            new IsText("jdbc:postgresql://localhost:5432/pk_orchard")
        ).affirm();
    }

    @Test
    void usesStandardPortForHostGivenAsText() {
        new Assertion<>(
            "PgsqlSource cannot use the standard port for a host given as text",
            new PgsqlSource(
                new TextOf("vm4"),
                new TextOf("lw_bakery"),
                new TextOf("ines"),
                new TextOf("r7Qc")
            ).url(),
            new IsText("jdbc:postgresql://vm4:5432/lw_bakery")
        ).affirm();
    }

    @Test
    void buildsUrlFromHostAndPortGivenWithText() {
        new Assertion<>(
            "PgsqlSource cannot build a URL from a host given as text and a port",
            new PgsqlSource(
                new TextOf("vm2"),
                5179,
                new TextOf("ce_forge"),
                new TextOf("theo"),
                new TextOf("m1Vz")
            ).url(),
            new IsText("jdbc:postgresql://vm2:5179/ce_forge")
        ).affirm();
    }
}
