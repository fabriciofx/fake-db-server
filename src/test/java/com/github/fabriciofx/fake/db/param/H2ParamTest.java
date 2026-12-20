/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import org.h2.message.DbException;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link H2Param}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class H2ParamTest {

    @Test
    void joinsNameAndValue() {
        new Assertion<>(
            "H2Param cannot join its name and value",
            new H2Param<>("MODE", "PostgreSQL"),
            new IsText("MODE=PostgreSQL")
        ).affirm();
    }

    @Test
    void escapesSemicolonInValue() {
        new Assertion<>(
            "H2Param cannot escape a semicolon in its value",
            new H2Param<>("INIT", "SET @a=1;SET @b=2"),
            new IsText("INIT=SET @a=1\\;SET @b=2")
        ).affirm();
    }

    @Test
    void acceptsCipher() throws Exception {
        new Assertion<>(
            "H2Param refused the cipher setting",
            new H2Param<>("CIPHER", "AES").name(),
            new IsEqual<>("CIPHER")
        ).affirm();
    }

    @Test
    void refusesUnknownName() {
        new Assertion<>(
            "H2Param accepted a name unknown by H2",
            () -> new H2Param<>("JANGADA", 7).asString(),
            new Throws<>(DbException.class)
        ).affirm();
    }

    @Test
    void keepsTypeOfValue() throws Exception {
        new Assertion<>(
            "H2Param cannot keep the type of its value",
            new H2Param<>("LOCK_TIMEOUT", 739).value(),
            new IsEqual<>(739)
        ).affirm();
    }
}
