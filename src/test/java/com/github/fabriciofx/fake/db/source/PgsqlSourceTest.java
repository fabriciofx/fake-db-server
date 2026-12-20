/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.StartsWith;
import org.postgresql.ds.PGSimpleDataSource;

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
}
