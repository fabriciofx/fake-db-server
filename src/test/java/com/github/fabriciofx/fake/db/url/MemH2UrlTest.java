/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.H2Param;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Drifting;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.MatchesRegex;

/**
 * Tests for {@link MemH2Url}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class MemH2UrlTest {

    @Test
    void buildsInMemoryUrlFromDatabaseName() {
        new Assertion<>(
            "MemH2Url cannot build an in-memory URL from the database name",
            new MemH2Url("lagoa"),
            new IsText(
                new Joined(
                    ";",
                    "jdbc:h2:mem:lagoa",
                    "DB_CLOSE_DELAY=-1",
                    "INIT=CREATE SCHEMA IF NOT EXISTS lagoa\\",
                    "SET SCHEMA lagoa"
                )
            )
        ).affirm();
    }

    @Test
    void replacesDefaultCloseDelay() {
        new Assertion<>(
            "MemH2Url cannot replace the default close delay",
            new MemH2Url("restinga", new H2Param<>("DB_CLOSE_DELAY", 17)),
            new IsText(
                new Joined(
                    ";",
                    "jdbc:h2:mem:restinga",
                    "INIT=CREATE SCHEMA IF NOT EXISTS restinga\\",
                    "SET SCHEMA restinga",
                    "DB_CLOSE_DELAY=17"
                )
            )
        ).affirm();
    }

    @Test
    void replacesDefaultInit() {
        new Assertion<>(
            "MemH2Url cannot replace the default init",
            new MemH2Url("caatinga", new H2Param<>("INIT", "SET @z=43")),
            new IsText(
                new Joined(
                    ";",
                    "jdbc:h2:mem:caatinga",
                    "DB_CLOSE_DELAY=-1",
                    "INIT=SET @z=43"
                )
            )
        ).affirm();
    }

    @Test
    void replacesDefaultRegardlessOfCase() {
        new Assertion<>(
            "MemH2Url kept a default given in lower case",
            new MemH2Url("cerrado", new H2Param<>("db_close_delay", 23)),
            new IsText(
                new Joined(
                    ";",
                    "jdbc:h2:mem:cerrado",
                    "INIT=CREATE SCHEMA IF NOT EXISTS cerrado\\",
                    "SET SCHEMA cerrado",
                    "db_close_delay=23"
                )
            )
        ).affirm();
    }

    @Test
    void listsDefaultsBeforeGivenParams() {
        new Assertion<>(
            "MemH2Url cannot list the defaults and the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MemH2Url(
                        "mangue",
                        new H2Param<>("MODE", "Oracle")
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "DB_CLOSE_DELAY=-1",
                    String.join(
                        "\\;",
                        "INIT=CREATE SCHEMA IF NOT EXISTS mangue",
                        "SET SCHEMA mangue"
                    ),
                    "MODE=Oracle"
                )
            )
        ).affirm();
    }

    @Test
    void omitsReplacedDefaultFromParams() {
        new Assertion<>(
            "MemH2Url listed a default that was replaced",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MemH2Url(
                        "pampa",
                        new H2Param<>("INIT", "SET @k=71")
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "DB_CLOSE_DELAY=-1",
                    "INIT=SET @k=71"
                )
            )
        ).affirm();
    }

    @Test
    void buildsInMemoryUrlFromDatabaseText() {
        new Assertion<>(
            "MemH2Url cannot build an in-memory URL from the database text",
            new MemH2Url(new TextOf("varzea")),
            new IsText(
                new Joined(
                    ";",
                    "jdbc:h2:mem:varzea",
                    "DB_CLOSE_DELAY=-1",
                    "INIT=CREATE SCHEMA IF NOT EXISTS varzea\\",
                    "SET SCHEMA varzea"
                )
            )
        ).affirm();
    }

    @Test
    void usesSameNameForDatabaseAndSchema() {
        new Assertion<>(
            "MemH2Url named the schema differently from the database",
            new MemH2Url(new Randomized(13, 'j', 'w', 'y', 'b', 'n')),
            new MatchesRegex(
                String.join(
                    ";",
                    "jdbc:h2:mem:(\\w+)",
                    "DB_CLOSE_DELAY=-1",
                    "INIT=CREATE SCHEMA IF NOT EXISTS \\1\\\\",
                    "SET SCHEMA \\1"
                )
            )
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final MemH2Url url = new MemH2Url(
            new Randomized(9, 'd', 'f', 'u', 's', 'l')
        );
        new Assertion<>(
            "MemH2Url changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }

    @Test
    void givesSameUrlToConcurrentReaders() {
        new Assertion<>(
            "MemH2Url gave different URLs to concurrent readers",
            new Distinct(new MemH2Url(new Drifting(40L)), 11),
            new HasValue<>(1)
        ).affirm();
    }
}
