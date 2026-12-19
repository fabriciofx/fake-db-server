/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.param.H2Param;
import org.cactoos.list.ListOf;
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

    @Test
    void appendsParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:igarape;MODE=Oracle;LOCK_TIMEOUT=613",
            new H2Url(
                new TextOf("jdbc:h2:mem:igarape"),
                new H2Param("MODE", "Oracle"),
                new H2Param("LOCK_TIMEOUT", "613")
            ).asString(),
            "H2Url cannot append the given parameters"
        );
    }

    @Test
    void appendsIterableOfParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:duna;MODE=DB2;LOCK_TIMEOUT=829",
            new H2Url(
                new TextOf("jdbc:h2:mem:duna"),
                new ListOf<>(
                    new H2Param("MODE", "DB2"),
                    new H2Param("LOCK_TIMEOUT", "829")
                )
            ).asString(),
            "H2Url cannot append an iterable of parameters"
        );
    }

    @Test
    void replacesDefaultCloseDelay() throws Exception {
        Assertions.assertEquals(
            new Joined(
                ";",
                "jdbc:h2:mem:restinga",
                "INIT=CREATE SCHEMA IF NOT EXISTS restinga\\",
                "SET SCHEMA restinga",
                "DB_CLOSE_DELAY=17"
            ).asString(),
            new H2Url("restinga", new H2Param("DB_CLOSE_DELAY", "17")).asString(),
            "H2Url cannot replace the default close delay"
        );
    }

    @Test
    void replacesDefaultInit() throws Exception {
        Assertions.assertEquals(
            new Joined(
                ";",
                "jdbc:h2:mem:caatinga",
                "DB_CLOSE_DELAY=-1",
                "INIT=SET @z=43"
            ).asString(),
            new H2Url("caatinga", new H2Param("INIT", "SET @z=43")).asString(),
            "H2Url cannot replace the default init"
        );
    }

    @Test
    void replacesDefaultRegardlessOfCase() throws Exception {
        Assertions.assertEquals(
            new Joined(
                ";",
                "jdbc:h2:mem:cerrado",
                "INIT=CREATE SCHEMA IF NOT EXISTS cerrado\\",
                "SET SCHEMA cerrado",
                "db_close_delay=23"
            ).asString(),
            new H2Url("cerrado", new H2Param("db_close_delay", "23")).asString(),
            "H2Url kept a default given in lower case"
        );
    }
}
