/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link MemSqliteUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 */
final class MemSqliteUrlTest {

    @Test
    void buildsInMemoryUrlFromDatabaseName() {
        new Assertion<>(
            "MemSqliteUrl cannot build an in-memory URL from the database name",
            new MemSqliteUrl("lagoa"),
            new IsText("jdbc:sqlite:file:lagoa?mode=memory&cache=shared")
        ).affirm();
    }

    @Test
    void appendsParams() {
        new Assertion<>(
            "MemSqliteUrl cannot append the given parameters",
            new MemSqliteUrl(
                "restinga",
                new SqliteParam<>("foreign_keys", true),
                new SqliteParam<>("busy_timeout", 837)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:sqlite:file:restinga?mode=memory",
                    "cache=shared",
                    "foreign_keys=true",
                    "busy_timeout=837"
                )
            )
        ).affirm();
    }

    @Test
    void appendsIterableOfParams() {
        new Assertion<>(
            "MemSqliteUrl cannot append an iterable of parameters",
            new MemSqliteUrl(
                "caatinga",
                new ListOf<>(new SqliteParam<>("cache_size", 419))
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:sqlite:file:caatinga?mode=memory",
                    "cache=shared",
                    "cache_size=419"
                )
            )
        ).affirm();
    }

    @Test
    void listsGivenParams() {
        new Assertion<>(
            "MemSqliteUrl cannot list the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MemSqliteUrl(
                        "mangue",
                        new SqliteParam<>("recursive_triggers", true),
                        new SqliteParam<>("busy_timeout", 149)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "recursive_triggers=true",
                    "busy_timeout=149"
                )
            )
        ).affirm();
    }

    @Test
    void buildsInMemoryUrlFromDatabaseText() {
        new Assertion<>(
            "MemSqliteUrl cannot build an in-memory URL from the database text",
            new MemSqliteUrl(new TextOf("sertao")),
            new IsText("jdbc:sqlite:file:sertao?mode=memory&cache=shared")
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final MemSqliteUrl url = new MemSqliteUrl(
            new Randomized(14, 'n', 'g', 'c', 'j', 'v')
        );
        new Assertion<>(
            "MemSqliteUrl changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }
}
