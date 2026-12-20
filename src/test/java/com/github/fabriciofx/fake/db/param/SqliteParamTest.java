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
 * Tests for {@link SqliteParam}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 */
final class SqliteParamTest {

    @Test
    void joinsNameAndValue() {
        new Assertion<>(
            "SqliteParam cannot join its name and value",
            new SqliteParam<>("busy_timeout", 4703),
            new IsText("busy_timeout=4703")
        ).affirm();
    }

    @Test
    void acceptsNameAndChoiceRegardlessOfCase() {
        new Assertion<>(
            "SqliteParam refused a name and a choice in another case",
            new SqliteParam<>("JOURNAL_MODE", "wal"),
            new IsText("JOURNAL_MODE=wal")
        ).affirm();
    }

    @Test
    void refusesUnknownName() {
        new Assertion<>(
            "SqliteParam accepted a name unknown by SQLite",
            () -> new SqliteParam<>("jangada", 7).asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void refusesValueOutOfChoices() {
        new Assertion<>(
            "SqliteParam accepted a value out of the choices",
            () -> new SqliteParam<>("journal_mode", "talvez").asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void refusesValueThatBreaksUrl() {
        new Assertion<>(
            "SqliteParam accepted a value that the driver would cut",
            () -> new SqliteParam<>("password", "pão&café").asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void keepsTypeOfValue() throws Exception {
        new Assertion<>(
            "SqliteParam cannot keep the type of its value",
            new SqliteParam<>("busy_timeout", 3571).value(),
            new IsEqual<>(3571)
        ).affirm();
    }
}
