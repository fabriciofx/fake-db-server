/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link H2Url}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class H2UrlTest {

    @Test
    void buildsInMemoryUrlFromDatabaseName() throws Exception {
        Assertions.assertEquals(
            new Joined(
                ";",
                "jdbc:h2:mem:lagoa",
                "DB_CLOSE_DELAY=-1",
                "INIT=CREATE SCHEMA IF NOT EXISTS lagoa\\",
                "SET SCHEMA lagoa"
            ).asString(),
            new H2Url("lagoa").asString(),
            "H2Url cannot build an in-memory URL from the database name"
        );
    }

    @Test
    void keepsGivenUrl() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:brejo;MODE=MySQL",
            new H2Url(new TextOf("jdbc:h2:mem:brejo;MODE=MySQL")).asString(),
            "H2Url changed the given URL"
        );
    }
}
