/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.source.PgsqlSource;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link EmptyScript}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class EmptyScriptTest {

    @Test
    void doesNotConnectToDataSource() {
        new Assertion<>(
            "EmptyScript cannot be applied without connecting to the source",
            () -> {
                new EmptyScript().apply(
                    new PgsqlSource(
                        "qx7-nohost.invalid",
                        7,
                        "kd_wp",
                        "zr",
                        "u3"
                    )
                );
                return true;
            },
            new HasValue<>(true)
        ).affirm();
    }

    @Test
    void rendersNoSql() {
        new Assertion<>(
            "EmptyScript rendered some SQL",
            new EmptyScript(),
            new IsText("")
        ).affirm();
    }
}
