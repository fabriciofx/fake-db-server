/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.param.PgsqlParam;
import org.cactoos.list.ListOf;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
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
            new IsText("jdbc:postgresql://vm6:6197/brisa?sslmode=require&loginTimeout=43")
        ).affirm();
    }
}
