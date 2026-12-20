/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link PgsqlParam}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class PgsqlParamTest {

    @Test
    void joinsNameAndValue() {
        new Assertion<>(
            "PgsqlParam cannot join its name and value",
            new PgsqlParam<>("loginTimeout", 47),
            new IsText("loginTimeout=47")
        ).affirm();
    }

    @Test
    void encodesValue() {
        new Assertion<>(
            "PgsqlParam cannot encode its value",
            new PgsqlParam<>("ApplicationName", "café&pão"),
            new IsText("ApplicationName=caf%C3%A9%26p%C3%A3o")
        ).affirm();
    }

    @Test
    void refusesUnknownName() {
        new Assertion<>(
            "PgsqlParam accepted a name unknown by PostgreSQL",
            () -> new PgsqlParam<>("jangada", 7).asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void refusesValueOutOfChoices() {
        new Assertion<>(
            "PgsqlParam accepted a value out of the choices",
            () -> new PgsqlParam<>("sslmode", "talvez").asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void keepsTypeOfValue() throws Exception {
        new Assertion<>(
            "PgsqlParam cannot keep the type of its value",
            new PgsqlParam<>("loginTimeout", 53).value(),
            new IsEqual<>(53)
        ).affirm();
    }
}
