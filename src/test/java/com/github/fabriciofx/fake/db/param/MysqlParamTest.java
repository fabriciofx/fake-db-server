/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.mysql.cj.exceptions.CJException;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link MysqlParam}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class MysqlParamTest {

    @Test
    void joinsNameAndValue() {
        new Assertion<>(
            "MysqlParam cannot join its name and value",
            new MysqlParam<>("connectTimeout", 4831),
            new IsText("connectTimeout=4831")
        ).affirm();
    }

    @Test
    void encodesValue() {
        new Assertion<>(
            "MysqlParam cannot encode its value",
            new MysqlParam<>("sessionVariables", "a=1&b"),
            new IsText("sessionVariables=a%3D1%26b")
        ).affirm();
    }

    @Test
    void refusesUnknownName() {
        new Assertion<>(
            "MysqlParam accepted a name unknown by MySQL",
            () -> new MysqlParam<>("jangada", 7).asString(),
            new Throws<>(IllegalArgumentException.class)
        ).affirm();
    }

    @Test
    void refusesInvalidValue() {
        new Assertion<>(
            "MysqlParam accepted a value invalid for its name",
            () -> new MysqlParam<>("sslMode", "talvez").asString(),
            new Throws<>(CJException.class)
        ).affirm();
    }

    @Test
    void keepsTypeOfValue() throws Exception {
        new Assertion<>(
            "MysqlParam cannot keep the type of its value",
            new MysqlParam<>("connectTimeout", 2917).value(),
            new IsEqual<>(2917)
        ).affirm();
    }
}
