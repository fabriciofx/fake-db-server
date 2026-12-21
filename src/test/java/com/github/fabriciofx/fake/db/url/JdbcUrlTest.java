/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.param.PgsqlParam;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Drifting;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link JdbcUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class JdbcUrlTest {

    @Test
    void joinsParamsWithDelimitersGivenAsText() {
        new Assertion<>(
            "JdbcUrl cannot join the parameters with delimiters given as text",
            new JdbcUrl(
                new TextOf("jdbc:postgresql://vm6:6197/brisa"),
                new TextOf("?"),
                new TextOf("&"),
                new ListOf<>(
                    new PgsqlParam<>("sslmode", "require"),
                    new PgsqlParam<>("loginTimeout", 43)
                )
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm6:6197/brisa?sslmode=require",
                    "loginTimeout=43"
                )
            )
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final JdbcUrl url = new JdbcUrl(
            new Randomized(11, 'k', 'q', '7', 'x', 'z'),
            "?",
            "&",
            new ListOf<>(new PgsqlParam<>("ssl", true))
        );
        new Assertion<>(
            "JdbcUrl changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }

    @Test
    void givesSameUrlToConcurrentReaders() {
        new Assertion<>(
            "JdbcUrl gave different URLs to concurrent readers",
            new Distinct(
                new JdbcUrl(
                    new Drifting(40L),
                    "?",
                    "&",
                    new ListOf<>(new PgsqlParam<>("ssl", false))
                ),
                8
            ),
            new HasValue<>(1)
        ).affirm();
    }
}
