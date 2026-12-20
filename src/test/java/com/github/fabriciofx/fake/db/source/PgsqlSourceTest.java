/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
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
        Assertions.assertTrue(
            new PgsqlSource("dbhost7", 6543, "kq_shop", "ufrq", "p9Wx")
                .unwrap(PGSimpleDataSource.class)
                .getUrl()
                .startsWith("jdbc:postgresql://dbhost7:6543/kq_shop"),
            "PgsqlSource cannot build a PostgreSQL JDBC URL"
        );
    }

    @Test
    void usesLocalhostAndStandardPortByDefault() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://localhost:5432/rz_museum",
            new PgsqlSource("rz_museum", "iara", "n4Tj").url().asString(),
            "PgsqlSource cannot use localhost and the standard port by default"
        );
    }
}
