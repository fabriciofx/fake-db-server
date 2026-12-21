/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import java.nio.file.Path;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link SqliteUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 */
final class SqliteUrlTest {

    @Test
    void buildsFileUrlFromPath(@TempDir final Path dir) {
        new Assertion<>(
            "SqliteUrl cannot build a file URL from a path",
            new SqliteUrl(dir.resolve("açude #3.db")),
            new IsText(
                String.format(
                    "jdbc:sqlite:%s",
                    dir.resolve("açude #3.db").toUri()
                )
            )
        ).affirm();
    }

    @Test
    void buildsAbsoluteUrlFromRelativePath() {
        new Assertion<>(
            "SqliteUrl cannot build an absolute URL from a relative path",
            new SqliteUrl(
                Path.of("várzea.db"),
                new SqliteParam<>("journal_mode", "WAL")
            ),
            new IsText(
                String.format(
                    "jdbc:sqlite:%s?journal_mode=WAL",
                    Path.of("várzea.db").toAbsolutePath().toUri()
                )
            )
        ).affirm();
    }

    @Test
    void keepsGivenUrl() {
        new Assertion<>(
            "SqliteUrl changed the given URL",
            new SqliteUrl(new TextOf("jdbc:sqlite:file:brejo.db?mode=ro")),
            new IsText("jdbc:sqlite:file:brejo.db?mode=ro")
        ).affirm();
    }

    @Test
    void appendsParamsAfterExistingOnes() {
        new Assertion<>(
            "SqliteUrl cannot append parameters after the existing ones",
            new SqliteUrl(
                new TextOf("jdbc:sqlite:file:igarape.db?mode=rw"),
                new SqliteParam<>("foreign_keys", true),
                new SqliteParam<>("busy_timeout", 619)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:sqlite:file:igarape.db?mode=rw",
                    "foreign_keys=true",
                    "busy_timeout=619"
                )
            )
        ).affirm();
    }

    @Test
    void appendsIterableOfParams() {
        new Assertion<>(
            "SqliteUrl cannot append an iterable of parameters",
            new SqliteUrl(
                new TextOf("jdbc:sqlite:duna.db"),
                new ListOf<>(
                    new SqliteParam<>("synchronous", "OFF"),
                    new SqliteParam<>("cache_size", 523)
                )
            ),
            new IsText("jdbc:sqlite:duna.db?synchronous=OFF&cache_size=523")
        ).affirm();
    }

    @Test
    void listsGivenParams() {
        new Assertion<>(
            "SqliteUrl cannot list the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new SqliteUrl(
                        Path.of("chapada.db"),
                        new SqliteParam<>("temp_store", "MEMORY"),
                        new SqliteParam<>("busy_timeout", 271)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "temp_store=MEMORY",
                    "busy_timeout=271"
                )
            )
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final SqliteUrl url = new SqliteUrl(
            new Randomized(12, 'b', 'z', '2', 'p', 'f')
        );
        new Assertion<>(
            "SqliteUrl changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }
}
