/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.H2Param;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MemH2Url}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class MemH2UrlTest {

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
            new MemH2Url("lagoa").asString(),
            "MemH2Url cannot build an in-memory URL from the database name"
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
            new MemH2Url("restinga", new H2Param("DB_CLOSE_DELAY", "17")).asString(),
            "MemH2Url cannot replace the default close delay"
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
            new MemH2Url("caatinga", new H2Param("INIT", "SET @z=43")).asString(),
            "MemH2Url cannot replace the default init"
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
            new MemH2Url("cerrado", new H2Param("db_close_delay", "23")).asString(),
            "MemH2Url kept a default given in lower case"
        );
    }

    @Test
    void listsDefaultsBeforeGivenParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "DB_CLOSE_DELAY=-1",
                "INIT=CREATE SCHEMA IF NOT EXISTS mangue\\;SET SCHEMA mangue",
                "MODE=Oracle"
            ),
            new Mapped<>(
                Param::asString,
                new MemH2Url("mangue", new H2Param("MODE", "Oracle")).params()
            ),
            "MemH2Url cannot list the defaults and the given parameters"
        );
    }

    @Test
    void omitsReplacedDefaultFromParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "DB_CLOSE_DELAY=-1",
                "INIT=SET @k=71"
            ),
            new Mapped<>(
                Param::asString,
                new MemH2Url("pampa", new H2Param("INIT", "SET @k=71")).params()
            ),
            "MemH2Url listed a default that was replaced"
        );
    }
}
